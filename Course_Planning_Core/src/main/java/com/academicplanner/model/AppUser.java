package com.academicplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="users", uniqueConstraints=@UniqueConstraint(name="uk_user_email", columnNames="email"))
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=120) private String fullName;
    @NotBlank @Email @Size(max=180) @Column(nullable=false) private String email;
    @JsonIgnore @NotBlank @Size(min=8) @Column(nullable=false) private String password;
    @Column(nullable=false, length=20) private String role = "STUDENT";
    @Column(nullable=false) private boolean active = true;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
