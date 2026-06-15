package com.academicplanner.controller;
import java.util.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import com.academicplanner.model.Course; import com.academicplanner.service.CourseService;
@RestController @RequestMapping("/api/courses")
public class CourseController {private final CourseService service;public CourseController(CourseService s){service=s;}
 @GetMapping public Map<String,Object> all(@RequestParam(required=false)Boolean active){return ok(service.all(active));}
 @GetMapping("/{id}") public Map<String,Object> one(@PathVariable Long id){return ok(service.one(id));}
 @GetMapping("/search") public Map<String,Object> search(@RequestParam(defaultValue="")String q){return ok(service.search(q));}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> create(@Valid @RequestBody Course c){return created(service.create(c),"Course created");}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> update(@PathVariable Long id,@Valid @RequestBody Course c){return created(service.update(id,c),"Course updated");}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> delete(@PathVariable Long id){service.delete(id);return Map.of("code",200,"message","Course archived");}
 private Map<String,Object> ok(Object d){return Map.of("code",200,"data",d);} private Map<String,Object> created(Object d,String m){return Map.of("code",200,"message",m,"data",d);}
}
