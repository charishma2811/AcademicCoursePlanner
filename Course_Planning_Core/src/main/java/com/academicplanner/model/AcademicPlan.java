package com.academicplanner.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name="academic_plans")
public class AcademicPlan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id", nullable=false) private StudentProfile student;
    @Column(nullable=false, length=160) private String title;
    @Column(nullable=false, length=30) private String status="DRAFT";
    @Column(columnDefinition="TEXT") private String advisorComments;
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    @Column(nullable=false) private Instant updatedAt=Instant.now();
    @OneToMany(mappedBy="plan", cascade=CascadeType.ALL, orphanRemoval=true) @OrderBy("semesterNumber ASC, id ASC")
    private List<PlanItem> items=new ArrayList<>();
    @PreUpdate void touch(){updatedAt=Instant.now();}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public StudentProfile getStudent(){return student;} public void setStudent(StudentProfile v){student=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getAdvisorComments(){return advisorComments;} public void setAdvisorComments(String v){advisorComments=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
    public List<PlanItem> getItems(){return items;} public void setItems(List<PlanItem> v){items=v;}
}
