package com.placement.dto;

import com.placement.model.Branch;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProfileForm {
    @NotBlank(message = "USN is required")
    private String usn;
    @NotNull(message = "Select your branch")
    private Branch branch;
    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot be more than 10")
    private BigDecimal cgpa;
    @NotNull(message = "Backlogs is required")
    @Min(value = 0, message = "Backlogs cannot be negative")
    private Integer backlogs;
    private String skills;
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
    private String phone;
    private String resumeLink;

    public String getUsn() { return usn; }
    public void setUsn(String usn) { this.usn = usn; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }
    public Integer getBacklogs() { return backlogs; }
    public void setBacklogs(Integer backlogs) { this.backlogs = backlogs; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getResumeLink() { return resumeLink; }
    public void setResumeLink(String resumeLink) { this.resumeLink = resumeLink; }
}
