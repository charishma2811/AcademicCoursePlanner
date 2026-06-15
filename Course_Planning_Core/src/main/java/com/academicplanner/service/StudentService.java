package com.academicplanner.service;
import java.util.*; import org.springframework.security.core.Authentication; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import com.academicplanner.dto.CompletedCourseRequest; import com.academicplanner.model.*; import com.academicplanner.repository.*;
@Service
public class StudentService {
 private final StudentProfileRepository students; private final CompletedCourseRepository completed; private final CourseRepository courses; private final CurrentUserService current;
 public StudentService(StudentProfileRepository s,CompletedCourseRepository cc,CourseRepository c,CurrentUserService cu){students=s;completed=cc;courses=c;current=cu;}
 public List<StudentProfile> all(){return students.findAll();} public StudentProfile me(Authentication a){return current.student(a);}
 public List<CompletedCourse> completed(Authentication a,Long studentId){StudentProfile s=resolveStudent(a,studentId);return completed.findByStudentIdOrderByCompletedOnDesc(s.getId());}
 @Transactional public CompletedCourse addCompleted(Authentication a,Long studentId,CompletedCourseRequest r){StudentProfile s=resolveStudent(a,studentId);if(completed.existsByStudentIdAndCourseId(s.getId(),r.courseId()))throw new IllegalStateException("Course is already marked as completed");Course c=courses.findById(r.courseId()).orElseThrow(()->new IllegalArgumentException("Course not found"));CompletedCourse cc=new CompletedCourse();cc.setStudent(s);cc.setCourse(c);cc.setGrade(r.grade().toUpperCase());if(r.completedOn()!=null)cc.setCompletedOn(r.completedOn());return completed.save(cc);}
 @Transactional public void removeCompleted(Authentication a,Long id){CompletedCourse cc=completed.findById(id).orElseThrow(()->new IllegalArgumentException("Completed course record not found"));if(!current.isStaff(a)&&!cc.getStudent().getUser().getEmail().equalsIgnoreCase(a.getName()))throw new org.springframework.security.access.AccessDeniedException("Denied");completed.delete(cc);}
 private StudentProfile resolveStudent(Authentication a,Long id){if(id==null)return current.student(a);StudentProfile s=students.findById(id).orElseThrow(()->new IllegalArgumentException("Student not found"));if(!current.isStaff(a)&&!s.getUser().getEmail().equalsIgnoreCase(a.getName()))throw new org.springframework.security.access.AccessDeniedException("Denied");return s;}
}
