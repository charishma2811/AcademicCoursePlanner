package com.academicplanner.controller;
import java.util.Map; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import com.academicplanner.dto.PrerequisiteRequest; import com.academicplanner.service.PrerequisiteService;
@RestController @RequestMapping("/api/prerequisites")
public class PrerequisiteController {private final PrerequisiteService service;public PrerequisiteController(PrerequisiteService s){service=s;}
 @GetMapping public Map<String,Object> all(@RequestParam(required=false)Long courseId){return Map.of("code",200,"data",courseId==null?service.all():service.forCourse(courseId));}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> create(@Valid @RequestBody PrerequisiteRequest r){return Map.of("code",200,"message","Prerequisite added","data",service.create(r));}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> delete(@PathVariable Long id){service.delete(id);return Map.of("code",200,"message","Prerequisite removed");}
}
