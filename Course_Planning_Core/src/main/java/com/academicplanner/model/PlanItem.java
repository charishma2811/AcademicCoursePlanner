package com.academicplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name="semester_plan_items", uniqueConstraints=@UniqueConstraint(name="uk_plan_course", columnNames={"plan_id","course_id"}))
public class PlanItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="plan_id", nullable=false) @JsonIgnore private AcademicPlan plan;
    @ManyToOne(optional=false) @JoinColumn(name="course_id", nullable=false) private Course course;
    @Column(nullable=false) private int semesterNumber;
    @Column(nullable=false, length=30) private String status="PLANNED";
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public AcademicPlan getPlan(){return plan;} public void setPlan(AcademicPlan v){plan=v;}
    public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
    public int getSemesterNumber(){return semesterNumber;} public void setSemesterNumber(int v){semesterNumber=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
