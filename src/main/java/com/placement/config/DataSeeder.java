package com.placement.config;

import com.placement.model.*;
import com.placement.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the default admin and some sample data the first time the app runs. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final StudentProfileRepository profiles;
    private final CompanyRepository companies;
    private final JobDriveRepository drives;
    private final JobApplicationRepository applications;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, StudentProfileRepository profiles, CompanyRepository companies,
                      JobDriveRepository drives, JobApplicationRepository applications, PasswordEncoder encoder) {
        this.users = users; this.profiles = profiles; this.companies = companies;
        this.drives = drives; this.applications = applications; this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;

        users.save(new User("Placement Officer", "admin@college.edu", encoder.encode("admin123"), Role.ADMIN));

        Company infosys = companies.save(new Company("Infosys", "IT services and consulting",
                "https://www.infosys.com", "Bengaluru"));
        Company tcs = companies.save(new Company("TCS", "Global IT services company",
                "https://www.tcs.com", "Mysuru"));
        Company bosch = companies.save(new Company("Bosch", "Engineering and technology",
                "https://www.bosch.in", "Bengaluru"));

        JobDrive d1 = drive(infosys, "Systems Engineer", "3.6", "6.0", 1, Branch.CSE, Branch.ISE, Branch.AIML, Branch.ECE);
        drive(tcs, "Ninja Developer", "3.4", "6.5", 2);
        drive(bosch, "Software Engineer", "7.5", "7.5", 0, Branch.CSE, Branch.AIML, Branch.ISE);

        StudentProfile s1 = student("Ananya R", "student1@college.edu", "4PM23AI001", Branch.AIML, "8.9", 0);
        student("Rahul K", "student2@college.edu", "4PM23CS014", Branch.CSE, "7.2", 0);
        student("Meghana S", "student3@college.edu", "4PM23EC022", Branch.ECE, "6.2", 1);
        student("Kiran M", "student4@college.edu", "4PM23ME030", Branch.MECH, "6.8", 3);

        JobApplication a = new JobApplication(s1, d1);
        applications.save(a);
    }

    private JobDrive drive(Company c, String role, String pkg, String minCgpa, int backlogs, Branch... branches) {
        JobDrive d = new JobDrive();
        d.setCompany(c);
        d.setRoleTitle(role);
        d.setPackageLpa(new BigDecimal(pkg));
        d.setDescription("Campus recruitment drive for the role of " + role + ".");
        d.setMinCgpa(new BigDecimal(minCgpa));
        d.setMaxBacklogs(backlogs);
        d.setAllowedBranches(new java.util.HashSet<>(java.util.Arrays.asList(branches)));
        d.setLastDate(LocalDate.now().plusDays(10));
        d.setDriveDate(LocalDate.now().plusDays(15));
        d.setActive(true);
        return drives.save(d);
    }

    private StudentProfile student(String name, String email, String usn, Branch b, String cgpa, int backlogs) {
        User u = users.save(new User(name, email, encoder.encode("student123"), Role.STUDENT));
        StudentProfile p = new StudentProfile();
        p.setUser(u);
        p.setUsn(usn);
        p.setBranch(b);
        p.setCgpa(new BigDecimal(cgpa));
        p.setBacklogs(backlogs);
        p.setSkills("Java, SQL, Python");
        p.setPhone("9876543210");
        return profiles.save(p);
    }
}
