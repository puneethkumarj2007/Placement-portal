package com.placement.repository;

import com.placement.model.JobDrive;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobDriveRepository extends JpaRepository<JobDrive, Long> {
    List<JobDrive> findByActiveTrueOrderByLastDateAsc();
}
