package com.academicplanner.service;
import java.util.*; import org.springframework.security.core.Authentication; import org.springframework.stereotype.Service;
import com.academicplanner.repository.*;
@Service
public class DashboardService {
 private final CourseRepository courses;private final AcademicPlanRepository plans;private final StudentProfileRepository students;private final CompletedCourseRepository completed;private final CurrentUserService current;
 public DashboardService(CourseRepository c,AcademicPlanRepository p,StudentProfileRepository s,CompletedCourseRepository cc,CurrentUserService cu){courses=c;plans=p;students=s;completed=cc;current=cu;}
 public Map<String,Object> dashboard(Authentication a){Map<String,Object>m=new LinkedHashMap<>();m.put("activeCourses",courses.findByActiveTrueOrderByCodeAsc().size());if(current.isStaff(a)){var all=plans.findAllByOrderByUpdatedAtDesc();m.put("students",students.count());m.put("plans",all.size());m.put("submittedPlans",all.stream().filter(p->"SUBMITTED".equals(p.getStatus())).count());m.put("approvedPlans",all.stream().filter(p->"APPROVED".equals(p.getStatus())).count());m.put("recentPlans",all.stream().limit(5).toList());}else{var s=current.student(a);var mine=plans.findByStudentIdOrderByUpdatedAtDesc(s.getId());m.put("completedCourses",completed.findByStudentIdOrderByCompletedOnDesc(s.getId()).size());m.put("plans",mine.size());m.put("approvedPlans",mine.stream().filter(p->"APPROVED".equals(p.getStatus())).count());m.put("profile",s);m.put("recentPlans",mine.stream().limit(5).toList());}return m;}
}
