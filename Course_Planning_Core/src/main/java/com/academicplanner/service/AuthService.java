package com.academicplanner.service;

import java.util.LinkedHashMap; import java.util.Map;
import org.springframework.security.core.Authentication; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import com.academicplanner.dto.*; import com.academicplanner.model.*; import com.academicplanner.repository.*;
@Service
public class AuthService {
 private final AppUserRepository users; private final StudentProfileRepository students; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthService(AppUserRepository u,StudentProfileRepository s,PasswordEncoder e,JwtService j){users=u;students=s;encoder=e;jwt=j;}
 @Transactional public Map<String,Object> signup(SignupRequest req){
  String email=req.email().trim().toLowerCase(); if(users.existsByEmailIgnoreCase(email))return message(409,"Email is already registered");
  if(students.existsByRegistrationNumberIgnoreCase(req.registrationNumber()))return message(409,"Registration number is already registered");
  AppUser user=new AppUser();user.setFullName(req.fullName().trim());user.setEmail(email);user.setPassword(encoder.encode(req.password()));user.setRole("STUDENT");user.setActive(true);users.save(user);
  StudentProfile p=new StudentProfile();p.setUser(user);p.setRegistrationNumber(req.registrationNumber().trim().toUpperCase());p.setProgram(req.program().trim());p.setCurrentSemester(req.currentSemester());students.save(p);
  return authResponse(user,p,"Account created successfully");
 }
 public Map<String,Object> signin(SigninRequest req){AppUser user=users.findByEmailIgnoreCase(req.email().trim()).orElse(null);
  if(user==null||!encoder.matches(req.password(),user.getPassword()))return message(401,"Invalid email or password");
  if(!user.isActive())return message(403,"Account is disabled");
  StudentProfile profile=students.findByUserEmailIgnoreCase(user.getEmail()).orElse(null);return authResponse(user,profile,"Signed in successfully");}
 public Map<String,Object> me(Authentication auth){AppUser user=users.findByEmailIgnoreCase(auth.getName()).orElseThrow();StudentProfile p=students.findByUserEmailIgnoreCase(user.getEmail()).orElse(null);return data(Map.of("user",user,"profile",p==null?Map.of():p));}
 private Map<String,Object> authResponse(AppUser u,StudentProfile p,String msg){Map<String,Object>d=new LinkedHashMap<>();d.put("token",jwt.generate(u));d.put("user",u);d.put("profile",p==null?Map.of():p);Map<String,Object>r=data(d);r.put("message",msg);return r;}
 private Map<String,Object> message(int c,String m){Map<String,Object>r=new LinkedHashMap<>();r.put("code",c);r.put("message",m);return r;}
 private Map<String,Object> data(Object d){Map<String,Object>r=new LinkedHashMap<>();r.put("code",200);r.put("data",d);return r;}
}
