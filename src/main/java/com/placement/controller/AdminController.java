package com.placement.controller;

import com.placement.dto.DriveForm;
import com.placement.model.*;
import com.placement.repository.*;
import jakarta.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CompanyRepository companies;
    private final JobDriveRepository drives;
    private final JobApplicationRepository applications;
    private final StudentProfileRepository students;

    public AdminController(CompanyRepository companies, JobDriveRepository drives,
                           JobApplicationRepository applications, StudentProfileRepository students) {
        this.companies = companies; this.drives = drives;
        this.applications = applications; this.students = students;
    }

    // ---------------- Dashboard ----------------
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<StudentProfile> allStudents = students.findAll();
        Set<Long> placedIds = applications.findByStatus(AppStatus.SELECTED).stream()
                .map(a -> a.getStudent().getId()).collect(Collectors.toSet());
        double pct = allStudents.isEmpty() ? 0 : placedIds.size() * 100.0 / allStudents.size();

        Map<Branch, long[]> branchStats = new LinkedHashMap<>();
        for (Branch b : Branch.values()) branchStats.put(b, new long[]{0, 0});
        for (StudentProfile s : allStudents) {
            long[] row = branchStats.get(s.getBranch());
            row[0]++;
            if (placedIds.contains(s.getId())) row[1]++;
        }
        model.addAttribute("totalStudents", allStudents.size());
        model.addAttribute("totalDrives", drives.count());
        model.addAttribute("totalApplications", applications.count());
        model.addAttribute("placedCount", placedIds.size());
        model.addAttribute("placementPct", String.format("%.1f", pct));
        model.addAttribute("branchStats", branchStats);
        model.addAttribute("upcoming", drives.findByActiveTrueOrderByLastDateAsc().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ---------------- Companies ----------------
    @GetMapping("/companies")
    public String companyList(Model model) {
        model.addAttribute("companies", companies.findAll());
        model.addAttribute("company", new Company());
        return "admin/companies";
    }

    @GetMapping("/companies/{id}/edit")
    public String companyEdit(@PathVariable Long id, Model model) {
        model.addAttribute("companies", companies.findAll());
        model.addAttribute("company", companies.findById(id).orElseThrow());
        return "admin/companies";
    }

    @PostMapping("/companies")
    public String companySave(@Valid @ModelAttribute("company") Company company, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("companies", companies.findAll());
            return "admin/companies";
        }
        companies.save(company);
        ra.addFlashAttribute("success", "Company saved.");
        return "redirect:/admin/companies";
    }

    @PostMapping("/companies/{id}/delete")
    public String companyDelete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            companies.deleteById(id);
            ra.addFlashAttribute("success", "Company deleted.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "Cannot delete a company that has job drives.");
        }
        return "redirect:/admin/companies";
    }

    // ---------------- Drives ----------------
    @GetMapping("/drives")
    public String driveList(Model model) {
        model.addAttribute("drives", drives.findAll());
        return "admin/drives";
    }

    @GetMapping("/drives/new")
    public String driveNew(Model model) {
        model.addAttribute("form", new DriveForm());
        addDriveFormData(model);
        return "admin/drive-form";
    }

    @GetMapping("/drives/{id}/edit")
    public String driveEdit(@PathVariable Long id, Model model) {
        JobDrive d = drives.findById(id).orElseThrow();
        DriveForm f = new DriveForm();
        f.setId(d.getId());
        f.setCompanyId(d.getCompany().getId());
        f.setRoleTitle(d.getRoleTitle());
        f.setPackageLpa(d.getPackageLpa());
        f.setDescription(d.getDescription());
        f.setMinCgpa(d.getMinCgpa());
        f.setMaxBacklogs(d.getMaxBacklogs());
        f.setAllowedBranches(new HashSet<>(d.getAllowedBranches()));
        f.setLastDate(d.getLastDate());
        f.setDriveDate(d.getDriveDate());
        f.setActive(d.isActive());
        model.addAttribute("form", f);
        addDriveFormData(model);
        return "admin/drive-form";
    }

    @PostMapping("/drives/save")
    public String driveSave(@Valid @ModelAttribute("form") DriveForm f, BindingResult br,
                            Model model, RedirectAttributes ra) {
        if (f.getLastDate() != null && f.getDriveDate() != null && f.getLastDate().isAfter(f.getDriveDate())) {
            br.rejectValue("lastDate", "order", "Last date to apply must be on or before the drive date.");
        }
        if (br.hasErrors()) {
            addDriveFormData(model);
            return "admin/drive-form";
        }
        JobDrive d = f.getId() == null ? new JobDrive() : drives.findById(f.getId()).orElseThrow();
        d.setCompany(companies.findById(f.getCompanyId()).orElseThrow());
        d.setRoleTitle(f.getRoleTitle());
        d.setPackageLpa(f.getPackageLpa());
        d.setDescription(f.getDescription());
        d.setMinCgpa(f.getMinCgpa());
        d.setMaxBacklogs(f.getMaxBacklogs());
        d.setAllowedBranches(new HashSet<>(f.getAllowedBranches()));
        d.setLastDate(f.getLastDate());
        d.setDriveDate(f.getDriveDate());
        d.setActive(f.isActive());
        drives.save(d);
        ra.addFlashAttribute("success", "Drive saved.");
        return "redirect:/admin/drives";
    }

    @PostMapping("/drives/{id}/toggle")
    public String driveToggle(@PathVariable Long id, RedirectAttributes ra) {
        JobDrive d = drives.findById(id).orElseThrow();
        d.setActive(!d.isActive());
        drives.save(d);
        ra.addFlashAttribute("success", "Drive " + (d.isActive() ? "activated." : "deactivated."));
        return "redirect:/admin/drives";
    }

    private void addDriveFormData(Model model) {
        model.addAttribute("companies", companies.findAll());
        model.addAttribute("branches", Branch.values());
    }

    // ---------------- Applicants ----------------
    @GetMapping("/drives/{id}/applicants")
    public String applicants(@PathVariable Long id,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) String q, Model model) {
        JobDrive drive = drives.findById(id).orElseThrow();
        String query = q == null ? "" : q.trim().toLowerCase();
        List<JobApplication> list = applications.findByDriveId(id).stream()
                .filter(a -> status == null || status.isBlank() || a.getStatus().name().equals(status))
                .filter(a -> query.isEmpty()
                        || a.getStudent().getUser().getName().toLowerCase().contains(query)
                        || a.getStudent().getUsn().toLowerCase().contains(query))
                .toList();
        model.addAttribute("drive", drive);
        model.addAttribute("apps", list);
        model.addAttribute("statuses", AppStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("q", q);
        return "admin/applicants";
    }

    @PostMapping("/applications/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam AppStatus status,
                               @RequestParam(required = false) String remarks, RedirectAttributes ra) {
        JobApplication a = applications.findById(id).orElseThrow();
        a.setStatus(status);
        a.setRemarks(remarks);
        applications.save(a);
        ra.addFlashAttribute("success", "Status updated.");
        return "redirect:/admin/drives/" + a.getDrive().getId() + "/applicants";
    }

    @GetMapping("/drives/{id}/export")
    public ResponseEntity<String> export(@PathVariable Long id) {
        StringBuilder sb = new StringBuilder("Name,USN,Email,Branch,CGPA,Backlogs,Status,Remarks\n");
        for (JobApplication a : applications.findByDriveId(id)) {
            StudentProfile s = a.getStudent();
            sb.append(csv(s.getUser().getName())).append(',')
              .append(csv(s.getUsn())).append(',')
              .append(csv(s.getUser().getEmail())).append(',')
              .append(csv(String.valueOf(s.getBranch()))).append(',')
              .append(csv(String.valueOf(s.getCgpa()))).append(',')
              .append(s.getBacklogs()).append(',')
              .append(csv(a.getStatus().name())).append(',')
              .append(csv(a.getRemarks())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=applicants-" + id + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString());
    }

    /** Quotes a CSV value and neutralises spreadsheet formulas. */
    private static String csv(String v) {
        if (v == null) return "";
        String safe = v;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
