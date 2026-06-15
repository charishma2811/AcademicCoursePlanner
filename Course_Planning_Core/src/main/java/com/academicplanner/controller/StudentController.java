package com.academicplanner.controller;
import java.util.Map; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import com.academicplanner.dto.CompletedCourseRequest; import com.academicplanner.service.StudentService;
@RestController @RequestMapping("/api/students")
public class StudentController {private final StudentService service;public StudentController(StudentService s){service=s;}
 @GetMapping @PreAuthorize("hasAnyRole('ADMIN','ADVISOR')") public Map<String,Object> all(){return Map.of("code",200,"data",service.all());}
 @GetMapping("/me") public Map<String,Object> me(Authentication a){return Map.of("code",200,"data",service.me(a));}
 @GetMapping("/completed") public Map<String,Object> completed(Authentication a,@RequestParam(required=false)Long studentId){return Map.of("code",200,"data",service.completed(a,studentId));}
 @PostMapping("/completed") public Map<String,Object> add(Authentication a,@RequestParam(required=false)Long studentId,@Valid @RequestBody CompletedCourseRequest r){return Map.of("code",200,"message","Completed course recorded","data",service.addCompleted(a,studentId,r));}
 @DeleteMapping("/completed/{id}") public Map<String,Object> remove(Authentication a,@PathVariable Long id){service.removeCompleted(a,id);return Map.of("code",200,"message","Completed course removed");}
}
