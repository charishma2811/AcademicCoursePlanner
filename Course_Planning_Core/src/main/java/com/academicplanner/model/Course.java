package com.academicplanner.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="courses", uniqueConstraints=@UniqueConstraint(name="uk_course_code", columnNames="code"))
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=30) @Column(nullable=false, length=30) private String code;
    @NotBlank @Size(max=180) @Column(nullable=false) private String title;
    @Column(columnDefinition="TEXT") private String description;
    @Min(1) @Max(8) @Column(nullable=false) private int credits;
    @Column(nullable=false, length=80) private String category="CORE";
    @Min(100) @Max(900) @Column(nullable=false) private int level=100;
    @Column(nullable=false, length=40) private String offeredSemesters="BOTH";
    @Column(nullable=false, length=120) private String department="Computer Science";
    @Column(nullable=false) private boolean active=true;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public int getCredits(){return credits;} public void setCredits(int v){credits=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public int getLevel(){return level;} public void setLevel(int v){level=v;}
    public String getOfferedSemesters(){return offeredSemesters;} public void setOfferedSemesters(String v){offeredSemesters=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
