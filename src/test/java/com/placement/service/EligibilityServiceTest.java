package com.placement.service;

import static org.junit.jupiter.api.Assertions.*;

import com.placement.model.Branch;
import com.placement.model.JobDrive;
import com.placement.model.StudentProfile;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class EligibilityServiceTest {

    private final EligibilityService service = new EligibilityService();
    private final LocalDate today = LocalDate.of(2026, 12, 17);

    private StudentProfile student(String cgpa, int backlogs, Branch branch) {
        StudentProfile s = new StudentProfile();
        s.setCgpa(new BigDecimal(cgpa));
        s.setBacklogs(backlogs);
        s.setBranch(branch);
        return s;
    }

    private JobDrive drive(String minCgpa, int maxBacklogs, LocalDate lastDate, Branch... branches) {
        JobDrive d = new JobDrive();
        d.setMinCgpa(new BigDecimal(minCgpa));
        d.setMaxBacklogs(maxBacklogs);
        d.setLastDate(lastDate);
        d.setAllowedBranches(new HashSet<>(Arrays.asList(branches)));
        d.setActive(true);
        return d;
    }

    @Test
    void eligibleWhenAllRulesMet() {
        EligibilityResult r = service.check(student("8.0", 0, Branch.CSE),
                drive("7.0", 1, today.plusDays(5), Branch.CSE, Branch.ISE), false, today);
        assertTrue(r.isEligible());
        assertTrue(r.getReasons().isEmpty());
    }

    @Test
    void rejectsLowCgpaWithReason() {
        EligibilityResult r = service.check(student("6.8", 0, Branch.CSE),
                drive("7.0", 1, today.plusDays(5)), false, today);
        assertFalse(r.isEligible());
        assertTrue(r.getReasons().get(0).contains("below the required"));
    }

    @Test
    void acceptsCgpaExactlyEqualToMinimum() {
        assertTrue(service.check(student("7.0", 0, Branch.CSE),
                drive("7.0", 0, today.plusDays(5)), false, today).isEligible());
    }

    @Test
    void rejectsTooManyBacklogs() {
        assertFalse(service.check(student("8.0", 2, Branch.CSE),
                drive("7.0", 1, today.plusDays(5)), false, today).isEligible());
    }

    @Test
    void acceptsBacklogsExactlyAtLimit() {
        assertTrue(service.check(student("8.0", 1, Branch.CSE),
                drive("7.0", 1, today.plusDays(5)), false, today).isEligible());
    }

    @Test
    void rejectsBranchNotAllowed() {
        assertFalse(service.check(student("8.0", 0, Branch.MECH),
                drive("7.0", 1, today.plusDays(5), Branch.CSE), false, today).isEligible());
    }

    @Test
    void emptyBranchListMeansAllBranchesAllowed() {
        assertTrue(service.check(student("8.0", 0, Branch.CIVIL),
                drive("7.0", 1, today.plusDays(5)), false, today).isEligible());
    }

    @Test
    void lastDateTodayIsStillAllowed() {
        assertTrue(service.check(student("8.0", 0, Branch.CSE),
                drive("7.0", 1, today), false, today).isEligible());
    }

    @Test
    void rejectsAfterLastDate() {
        assertFalse(service.check(student("8.0", 0, Branch.CSE),
                drive("7.0", 1, today.minusDays(1)), false, today).isEligible());
    }

    @Test
    void rejectsInactiveDrive() {
        JobDrive d = drive("7.0", 1, today.plusDays(5));
        d.setActive(false);
        assertFalse(service.check(student("8.0", 0, Branch.CSE), d, false, today).isEligible());
    }

    @Test
    void rejectsDuplicateApplication() {
        assertFalse(service.check(student("8.0", 0, Branch.CSE),
                drive("7.0", 1, today.plusDays(5)), true, today).isEligible());
    }

    @Test
    void listsAllFailureReasonsTogether() {
        EligibilityResult r = service.check(student("5.0", 5, Branch.MECH),
                drive("7.0", 1, today.plusDays(5), Branch.CSE), false, today);
        assertEquals(3, r.getReasons().size());
    }
}
