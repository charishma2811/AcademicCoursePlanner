package com.academicplanner.model;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name="advisor_reviews")
public class AdvisorReview {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name="plan_id", nullable=false)
    private AcademicPlan plan;

    @ManyToOne(optional=false)
    @JoinColumn(name="advisor_id", nullable=false)
    private AppUser advisor;

    @Column(nullable=false, length=30)
    private String decision;

    @Column(columnDefinition="TEXT")
    private String remarks;

    @Column(nullable=false, updatable=false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public AcademicPlan getPlan() { return plan; }
    public void setPlan(AcademicPlan plan) { this.plan = plan; }

    public AppUser getAdvisor() { return advisor; }
    public void setAdvisor(AppUser advisor) { this.advisor = advisor; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
