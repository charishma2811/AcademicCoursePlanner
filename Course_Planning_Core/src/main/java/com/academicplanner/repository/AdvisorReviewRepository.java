package com.academicplanner.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.academicplanner.model.AdvisorReview;

@Repository
public interface AdvisorReviewRepository extends JpaRepository<AdvisorReview, Long> {
    List<AdvisorReview> findByPlanIdOrderByCreatedAtDesc(Long planId);
}
