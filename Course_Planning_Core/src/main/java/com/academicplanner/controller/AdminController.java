package com.academicplanner.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.academicplanner.model.*;
import com.academicplanner.repository.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AppUserRepository users;
    private final StudentProfileRepository students;
    private final CourseRepository courses;
    private final AcademicPlanRepository plans;
    private final PasswordEncoder encoder;

    public AdminController(AppUserRepository u, StudentProfileRepository s, CourseRepository c, AcademicPlanRepository p, PasswordEncoder e) {
        users = u;
        students = s;
        courses = c;
        plans = p;
        encoder = e;
    }

    @GetMapping("/users")
    public Map<String, Object> listUsers() {
        return Map.of("code", 200, "data", users.findAll());
    }

    @PostMapping("/users")
    public Map<String, Object> createUser(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        if (users.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException("User with this email already exists");
        }
        AppUser u = new AppUser();
        u.setFullName(req.get("fullName"));
        u.setEmail(email);
        u.setPassword(encoder.encode(req.get("password")));
        u.setRole(req.get("role").toUpperCase());
        u.setActive(Boolean.parseBoolean(req.getOrDefault("active", "true")));
        AppUser saved = users.save(u);

        if ("STUDENT".equals(saved.getRole())) {
            StudentProfile profile = new StudentProfile();
            profile.setUser(saved);
            profile.setRegistrationNumber(req.getOrDefault("registrationNumber", "REG-" + System.currentTimeMillis()));
            profile.setProgram(req.getOrDefault("program", "B.Tech CSE"));
            profile.setCurrentSemester(Integer.parseInt(req.getOrDefault("currentSemester", "1")));
            students.save(profile);
        }

        return Map.of("code", 201, "message", "User created successfully", "data", saved);
    }

    @PutMapping("/users/{id}")
    public Map<String, Object> updateUser(@PathVariable Long id, @RequestBody Map<String, String> req) {
        AppUser u = users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.containsKey("fullName")) u.setFullName(req.get("fullName"));
        if (req.containsKey("role")) u.setRole(req.get("role").toUpperCase());
        if (req.containsKey("active")) u.setActive(Boolean.parseBoolean(req.get("active")));
        if (req.containsKey("password") && req.get("password") != null && !req.get("password").isBlank()) {
            u.setPassword(encoder.encode(req.get("password")));
        }
        AppUser saved = users.save(u);
        return Map.of("code", 200, "message", "User updated successfully", "data", saved);
    }

    @GetMapping("/analytics")
    public Map<String, Object> getAnalytics() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalCourses", courses.count());
        data.put("totalStudents", students.count());
        data.put("totalAdmins", users.findAll().stream().filter(u -> "ADMIN".equals(u.getRole())).count());
        data.put("totalAdvisors", users.findAll().stream().filter(u -> "ADVISOR".equals(u.getRole())).count());
        
        List<AcademicPlan> allPlans = plans.findAll();
        data.put("totalPlans", allPlans.size());
        data.put("submittedPlans", allPlans.stream().filter(p -> "SUBMITTED".equals(p.getStatus())).count());
        data.put("approvedPlans", allPlans.stream().filter(p -> "APPROVED".equals(p.getStatus())).count());
        data.put("rejectedPlans", allPlans.stream().filter(p -> "REJECTED".equals(p.getStatus())).count());
        
        return Map.of("code", 200, "data", data);
    }
}
