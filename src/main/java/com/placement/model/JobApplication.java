package com.placement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "drive_id"}))
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentProfile student;
    @ManyToOne
    @JoinColumn(name = "drive_id")
    private JobDrive drive;
    private LocalDateTime appliedAt;
    @Enumerated(EnumType.STRING)
    private AppStatus status;
    private String remarks;

    public JobApplication() {}
    public JobApplication(StudentProfile student, JobDrive drive) {
        this.student = student; this.drive = drive;
        this.appliedAt = LocalDateTime.now(); this.status = AppStatus.APPLIED;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public StudentProfile getStudent() { return student; }
    public void setStudent(StudentProfile student) { this.student = student; }
    public JobDrive getDrive() { return drive; }
    public void setDrive(JobDrive drive) { this.drive = drive; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public AppStatus getStatus() { return status; }
    public void setStatus(AppStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
