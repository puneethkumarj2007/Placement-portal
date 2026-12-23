package com.placement.repository;

import com.placement.model.StudentProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUserEmail(String email);
    Optional<StudentProfile> findByUsn(String usn);
}
