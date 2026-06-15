package com.academicplanner.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.academicplanner.model.PlanItem;
public interface PlanItemRepository extends JpaRepository<PlanItem,Long>{
 boolean existsByPlanIdAndCourseId(Long planId,Long courseId);
}
