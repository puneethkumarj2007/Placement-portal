package com.placement.dto;

import com.placement.model.JobDrive;
import com.placement.service.EligibilityResult;

/** A drive together with the eligibility result of the logged-in student. */
public class DriveView {
    private final JobDrive drive;
    private final EligibilityResult result;

    public DriveView(JobDrive drive, EligibilityResult result) {
        this.drive = drive; this.result = result;
    }
    public JobDrive getDrive() { return drive; }
    public EligibilityResult getResult() { return result; }
}
