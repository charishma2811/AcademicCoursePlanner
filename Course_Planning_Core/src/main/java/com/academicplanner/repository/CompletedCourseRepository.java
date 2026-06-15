package com.academicplanner.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academicplanner.model.CompletedCourse;
public interface CompletedCourseRepository extends JpaRepository<CompletedCourse,Long>{
 List<CompletedCourse> findByStudentIdOrderByCompletedOnDesc(Long studentId);
 boolean existsByStudentIdAndCourseId(Long studentId,Long courseId);
}
