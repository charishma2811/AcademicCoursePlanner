package com.academicplanner.model;

import jakarta.persistence.*;

@Entity
@Table(name="prerequisites", uniqueConstraints=@UniqueConstraint(name="uk_course_prerequisite", columnNames={"course_id","prerequisite_course_id"}))
public class Prerequisite {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="course_id", nullable=false) private Course course;
    @ManyToOne(optional=false) @JoinColumn(name="prerequisite_course_id", nullable=false) private Course prerequisiteCourse;
    @Column(nullable=false, length=5) private String minimumGrade="C";
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
    public Course getPrerequisiteCourse(){return prerequisiteCourse;} public void setPrerequisiteCourse(Course v){prerequisiteCourse=v;}
    public String getMinimumGrade(){return minimumGrade;} public void setMinimumGrade(String v){minimumGrade=v;}
}
