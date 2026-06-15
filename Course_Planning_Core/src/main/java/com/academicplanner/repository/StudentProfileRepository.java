package com.academicplanner.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academicplanner.model.StudentProfile;
public interface StudentProfileRepository extends JpaRepository<StudentProfile,Long>{
 Optional<StudentProfile> findByUserEmailIgnoreCase(String email); boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
}
