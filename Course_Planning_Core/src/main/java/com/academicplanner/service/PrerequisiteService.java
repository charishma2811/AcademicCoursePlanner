package com.academicplanner.service;
import java.util.List; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import com.academicplanner.dto.PrerequisiteRequest; import com.academicplanner.model.*; import com.academicplanner.repository.*;
@Service
public class PrerequisiteService {
 private final PrerequisiteRepository prerequisites; private final CourseRepository courses;
 public PrerequisiteService(PrerequisiteRepository p,CourseRepository c){prerequisites=p;courses=c;}
 public List<Prerequisite> all(){return prerequisites.findAll();} public List<Prerequisite> forCourse(Long id){return prerequisites.findByCourseId(id);}
 @Transactional public Prerequisite create(PrerequisiteRequest r){if(r.courseId().equals(r.prerequisiteCourseId()))throw new IllegalArgumentException("A course cannot be its own prerequisite");if(prerequisites.existsByCourseIdAndPrerequisiteCourseId(r.courseId(),r.prerequisiteCourseId()))throw new IllegalStateException("Prerequisite already exists");
  Course c=courses.findById(r.courseId()).orElseThrow(()->new IllegalArgumentException("Course not found"));Course pre=courses.findById(r.prerequisiteCourseId()).orElseThrow(()->new IllegalArgumentException("Prerequisite course not found"));Prerequisite p=new Prerequisite();p.setCourse(c);p.setPrerequisiteCourse(pre);p.setMinimumGrade(r.minimumGrade()==null||r.minimumGrade().isBlank()?"C":r.minimumGrade().toUpperCase());return prerequisites.save(p);}
 @Transactional public void delete(Long id){if(!prerequisites.existsById(id))throw new IllegalArgumentException("Prerequisite not found");prerequisites.deleteById(id);}
}
