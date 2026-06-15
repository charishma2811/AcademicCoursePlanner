package com.academicplanner.service;
import java.util.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import com.academicplanner.model.Course; import com.academicplanner.repository.CourseRepository;
@Service
public class CourseService {
 private final CourseRepository courses; public CourseService(CourseRepository c){courses=c;}
 public List<Course> all(Boolean active){return Boolean.TRUE.equals(active)?courses.findByActiveTrueOrderByCodeAsc():courses.findAll();}
 public Course one(Long id){return courses.findById(id).orElseThrow(()->new IllegalArgumentException("Course not found"));}
 public List<Course> search(String q){return q==null||q.isBlank()?courses.findByActiveTrueOrderByCodeAsc():courses.search(q.trim());}
 @Transactional public Course create(Course c){normalize(c);if(courses.existsByCodeIgnoreCase(c.getCode()))throw new IllegalStateException("Course code already exists");return courses.save(c);}
 @Transactional public Course update(Long id,Course input){Course c=one(id);if(!c.getCode().equalsIgnoreCase(input.getCode())&&courses.existsByCodeIgnoreCase(input.getCode()))throw new IllegalStateException("Course code already exists");
  c.setCode(input.getCode());c.setTitle(input.getTitle());c.setDescription(input.getDescription());c.setCredits(input.getCredits());c.setCategory(input.getCategory());c.setLevel(input.getLevel());c.setOfferedSemesters(input.getOfferedSemesters());c.setDepartment(input.getDepartment());c.setActive(input.isActive());normalize(c);return courses.save(c);}
 @Transactional public void delete(Long id){Course c=one(id);c.setActive(false);courses.save(c);}
 private void normalize(Course c){c.setCode(c.getCode().trim().toUpperCase());c.setTitle(c.getTitle().trim());c.setCategory(c.getCategory()==null?"CORE":c.getCategory().trim().toUpperCase());c.setOfferedSemesters(c.getOfferedSemesters()==null?"BOTH":c.getOfferedSemesters().trim().toUpperCase());c.setDepartment(c.getDepartment()==null?"General":c.getDepartment().trim());}
}
