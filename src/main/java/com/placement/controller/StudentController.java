package com.placement.controller;

import com.placement.dto.DriveView;
import com.placement.dto.ProfileForm;
import com.placement.model.*;
import com.placement.repository.*;
import com.placement.service.EligibilityResult;
import com.placement.service.EligibilityService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentProfileRepository profiles;
    private final UserRepository users;
    private final JobDriveRepository drives;
    private final JobApplicationRepository applications;
    private final EligibilityService eligibility;

    public StudentController(StudentProfileRepository profiles, UserRepository users, JobDriveRepository drives,
                             JobApplicationRepository applications, EligibilityService eligibility) {
        this.profiles = profiles; this.users = users; this.drives = drives;
        this.applications = applications; this.eligibility = eligibility;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        Optional<StudentProfile> prof = profiles.findByUserEmail(principal.getName());
        model.addAttribute("name", users.findByEmail(principal.getName()).map(User::getName).orElse(""));
        model.addAttribute("profile", prof.orElse(null));
        if (prof.isPresent()) {
            StudentProfile s = prof.get();
            LocalDate today = LocalDate.now();
            List<JobApplication> apps = applications.findByStudentOrderByAppliedAtDesc(s);
            List<JobDrive> active = drives.findByActiveTrueOrderByLastDateAsc();
            long eligibleCount = active.stream()
                    .filter(d -> eligibility.check(s, d, applications.existsByStudentAndDrive(s, d)).isEligible())
                    .count();
            List<JobDrive> closing = active.stream()
                    .filter(d -> !d.getLastDate().isBefore(today) && !d.getLastDate().isAfter(today.plusDays(7)))
                    .toList();
            model.addAttribute("appCount", apps.size());
            model.addAttribute("eligibleCount", eligibleCount);
            model.addAttribute("closing", closing);
            model.addAttribute("recent", apps.stream().limit(5).toList());
        }
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        ProfileForm form = new ProfileForm();
        profiles.findByUserEmail(principal.getName()).ifPresent(s -> {
            form.setUsn(s.getUsn()); form.setBranch(s.getBranch()); form.setCgpa(s.getCgpa());
            form.setBacklogs(s.getBacklogs()); form.setSkills(s.getSkills());
            form.setPhone(s.getPhone()); form.setResumeLink(s.getResumeLink());
        });
        model.addAttribute("form", form);
        model.addAttribute("branches", Branch.values());
        return "student/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(Principal principal, @Valid @ModelAttribute("form") ProfileForm form,
                              BindingResult br, Model model, RedirectAttributes ra) {
        StudentProfile s = profiles.findByUserEmail(principal.getName()).orElseGet(() -> {
            StudentProfile n = new StudentProfile();
            n.setUser(users.findByEmail(principal.getName()).orElseThrow());
            return n;
        });
        if (form.getUsn() != null) form.setUsn(form.getUsn().trim().toUpperCase());
        if (!br.hasErrors()) {
            Optional<StudentProfile> other = profiles.findByUsn(form.getUsn());
            if (other.isPresent() && !other.get().getId().equals(s.getId())) {
                br.rejectValue("usn", "duplicate", "This USN is already registered by another student.");
            }
        }
        if (br.hasErrors()) {
            model.addAttribute("branches", Branch.values());
            return "student/profile";
        }
        s.setUsn(form.getUsn());
        s.setBranch(form.getBranch());
        s.setCgpa(form.getCgpa());
        s.setBacklogs(form.getBacklogs());
        s.setSkills(form.getSkills());
        s.setPhone(form.getPhone());
        s.setResumeLink(form.getResumeLink());
        profiles.save(s);
        ra.addFlashAttribute("success", "Profile saved.");
        return "redirect:/student/dashboard";
    }

    @GetMapping("/drives")
    public String drives(Principal principal, Model model) {
        Optional<StudentProfile> prof = profiles.findByUserEmail(principal.getName());
        List<DriveView> views = new ArrayList<>();
        if (prof.isPresent()) {
            StudentProfile s = prof.get();
            for (JobDrive d : drives.findByActiveTrueOrderByLastDateAsc()) {
                views.add(new DriveView(d, eligibility.check(s, d, applications.existsByStudentAndDrive(s, d))));
            }
        }
        model.addAttribute("hasProfile", prof.isPresent());
        model.addAttribute("views", views);
        return "student/drives";
    }

    @PostMapping("/apply/{id}")
    public String apply(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        Optional<StudentProfile> prof = profiles.findByUserEmail(principal.getName());
        if (prof.isEmpty()) {
            ra.addFlashAttribute("error", "Complete your profile before applying.");
            return "redirect:/student/profile";
        }
        StudentProfile s = prof.get();
        JobDrive d = drives.findById(id).orElseThrow();
        EligibilityResult r = eligibility.check(s, d, applications.existsByStudentAndDrive(s, d));
        if (r.isEligible()) {
            applications.save(new JobApplication(s, d));
            ra.addFlashAttribute("success", "Applied to " + d.getCompany().getName() + " successfully.");
        } else {
            ra.addFlashAttribute("error", String.join(" ", r.getReasons()));
        }
        return "redirect:/student/drives";
    }

    @GetMapping("/applications")
    public String myApplications(Principal principal, Model model) {
        Optional<StudentProfile> prof = profiles.findByUserEmail(principal.getName());
        model.addAttribute("apps", prof.map(applications::findByStudentOrderByAppliedAtDesc).orElse(List.of()));
        return "student/applications";
    }
}
