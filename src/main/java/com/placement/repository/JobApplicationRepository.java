package com.placement.repository;

import com.placement.model.AppStatus;
import com.placement.model.JobApplication;
import com.placement.model.JobDrive;
import com.placement.model.StudentProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStudentOrderByAppliedAtDesc(StudentProfile student);
    boolean existsByStudentAndDrive(StudentProfile student, JobDrive drive);
    List<JobApplication> findByDriveId(Long driveId);
    List<JobApplication> findByStatus(AppStatus status);
}
