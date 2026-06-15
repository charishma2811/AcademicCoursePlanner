package com.academicplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name="students", uniqueConstraints=@UniqueConstraint(name="uk_registration_number", columnNames="registration_number"))
public class StudentProfile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="user_id", nullable=false, unique=true) @JsonIgnore private AppUser user;
    @NotBlank @Column(name="registration_number", nullable=false, length=40) private String registrationNumber;
    @NotBlank @Column(nullable=false, length=120) private String program;
    @Min(1) @Max(12) @Column(nullable=false) private int currentSemester=1;
    @Min(12) @Max(30) @Column(nullable=false) private int maxCreditsPerSemester=24;
    @Min(0) @Column(nullable=false) private int minimumCreditsPerSemester=12;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public AppUser getUser(){return user;} public void setUser(AppUser v){user=v;}
    public String getRegistrationNumber(){return registrationNumber;} public void setRegistrationNumber(String v){registrationNumber=v;}
    public String getProgram(){return program;} public void setProgram(String v){program=v;}
    public int getCurrentSemester(){return currentSemester;} public void setCurrentSemester(int v){currentSemester=v;}
    public int getMaxCreditsPerSemester(){return maxCreditsPerSemester;} public void setMaxCreditsPerSemester(int v){maxCreditsPerSemester=v;}
    public int getMinimumCreditsPerSemester(){return minimumCreditsPerSemester;} public void setMinimumCreditsPerSemester(int v){minimumCreditsPerSemester=v;}
    @Transient public String getStudentName(){return user==null?null:user.getFullName();}
    @Transient public String getEmail(){return user==null?null:user.getEmail();}
}
