package com.placement.service;

import com.placement.model.JobDrive;
import com.placement.model.StudentProfile;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Core business rule of the portal: decides whether a student can apply to a drive
 * and explains every reason when they cannot.
 */
@Service
public class EligibilityService {

    public EligibilityResult check(StudentProfile s, JobDrive d, boolean alreadyApplied, LocalDate today) {
        List<String> reasons = new ArrayList<>();

        if (!d.isActive()) {
            reasons.add("This drive is closed.");
        }
        if (today.isAfter(d.getLastDate())) {
            reasons.add("The last date to apply (" + d.getLastDate() + ") has passed.");
        }
        if (s.getCgpa().compareTo(d.getMinCgpa()) < 0) {
            reasons.add("Your CGPA " + s.getCgpa() + " is below the required " + d.getMinCgpa() + ".");
        }
        if (s.getBacklogs() > d.getMaxBacklogs()) {
            reasons.add("You have " + s.getBacklogs() + " backlogs; the maximum allowed is "
                    + d.getMaxBacklogs() + ".");
        }
        // An empty branch list means every branch is allowed
        if (!d.getAllowedBranches().isEmpty() && !d.getAllowedBranches().contains(s.getBranch())) {
            reasons.add("Your branch (" + s.getBranch() + ") is not eligible for this drive.");
        }
        if (alreadyApplied) {
            reasons.add("You have already applied to this drive.");
        }
        return new EligibilityResult(reasons);
    }

    public EligibilityResult check(StudentProfile s, JobDrive d, boolean alreadyApplied) {
        return check(s, d, alreadyApplied, LocalDate.now());
    }
}
