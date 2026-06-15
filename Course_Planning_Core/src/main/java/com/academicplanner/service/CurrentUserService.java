package com.academicplanner.service;
import org.springframework.security.core.Authentication; import org.springframework.stereotype.Service;
import com.academicplanner.model.*; import com.academicplanner.repository.*;
@Service
public class CurrentUserService {
 private final AppUserRepository users; private final StudentProfileRepository students;
 public CurrentUserService(AppUserRepository u,StudentProfileRepository s){users=u;students=s;}
 public AppUser user(Authentication auth){if(auth==null)throw new IllegalStateException("Authentication required");return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(()->new IllegalStateException("Authenticated user not found"));}
 public StudentProfile student(Authentication auth){return students.findByUserEmailIgnoreCase(user(auth).getEmail()).orElseThrow(()->new IllegalStateException("Student profile not found"));}
 public boolean isStaff(Authentication auth){String r=user(auth).getRole();return "ADMIN".equals(r)||"ADVISOR".equals(r);}
}
