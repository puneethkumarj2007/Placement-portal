package com.placement.dto;

import com.placement.model.Branch;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;

public class DriveForm {
    private Long id;
    @NotNull(message = "Select a company")
    private Long companyId;
    @NotBlank(message = "Role title is required")
    private String roleTitle;
    @NotNull(message = "Package is required")
    @DecimalMin(value = "0.1", message = "Package must be positive")
    private BigDecimal packageLpa;
    private String description;
    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin(value = "0.0", message = "Minimum 0")
    @DecimalMax(value = "10.0", message = "Maximum 10")
    private BigDecimal minCgpa;
    @NotNull(message = "Max backlogs is required")
    @Min(value = 0, message = "Cannot be negative")
    private Integer maxBacklogs;
    private Set<Branch> allowedBranches = new HashSet<>();
    @NotNull(message = "Last date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastDate;
    @NotNull(message = "Drive date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate driveDate;
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public BigDecimal getPackageLpa() { return packageLpa; }
    public void setPackageLpa(BigDecimal packageLpa) { this.packageLpa = packageLpa; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }
    public Integer getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(Integer maxBacklogs) { this.maxBacklogs = maxBacklogs; }
    public Set<Branch> getAllowedBranches() { return allowedBranches; }
    public void setAllowedBranches(Set<Branch> allowedBranches) { this.allowedBranches = allowedBranches; }
    public LocalDate getLastDate() { return lastDate; }
    public void setLastDate(LocalDate lastDate) { this.lastDate = lastDate; }
    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
