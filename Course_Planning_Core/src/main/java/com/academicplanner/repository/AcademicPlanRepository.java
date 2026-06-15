package com.academicplanner.repository;
import java.util.List; import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph; import org.springframework.data.jpa.repository.JpaRepository;
import com.academicplanner.model.AcademicPlan;
public interface AcademicPlanRepository extends JpaRepository<AcademicPlan,Long>{
 @EntityGraph(attributePaths={"student","student.user","items","items.course"}) List<AcademicPlan> findByStudentIdOrderByUpdatedAtDesc(Long studentId);
 @EntityGraph(attributePaths={"student","student.user","items","items.course"}) List<AcademicPlan> findAllByOrderByUpdatedAtDesc();
 @Override @EntityGraph(attributePaths={"student","student.user","items","items.course"}) Optional<AcademicPlan> findById(Long id);
}
