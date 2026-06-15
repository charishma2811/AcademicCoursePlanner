package com.academicplanner.model;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name="enrollments", uniqueConstraints=@UniqueConstraint(name="uk_completed_student_course", columnNames={"student_id","course_id"}))
public class CompletedCourse {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id", nullable=false) @JsonIgnore private StudentProfile student;
    @ManyToOne(optional=false) @JoinColumn(name="course_id", nullable=false) private Course course;
    @Column(nullable=false, length=5) private String grade;
    @Column(nullable=false) private LocalDate completedOn=LocalDate.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public StudentProfile getStudent(){return student;} public void setStudent(StudentProfile v){student=v;}
    public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
    public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
    public LocalDate getCompletedOn(){return completedOn;} public void setCompletedOn(LocalDate v){completedOn=v;}
}
