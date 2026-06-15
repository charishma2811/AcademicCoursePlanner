package com.academicplanner.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academicplanner.model.Prerequisite;
public interface PrerequisiteRepository extends JpaRepository<Prerequisite,Long>{
 List<Prerequisite> findByCourseId(Long courseId); boolean existsByCourseIdAndPrerequisiteCourseId(Long courseId,Long prerequisiteId);
}
