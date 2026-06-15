package com.academicplanner.controller;
import java.util.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import com.academicplanner.dto.PlanItemRequest; import com.academicplanner.service.PlanService;
@RestController @RequestMapping("/api/plans")
public class PlanController {private final PlanService service;public PlanController(PlanService s){service=s;}
 @GetMapping public Map<String,Object> list(Authentication a){return ok(service.list(a));}
 @GetMapping("/{id}") public Map<String,Object> get(Authentication a,@PathVariable Long id){return ok(service.get(a,id));}
 @PostMapping public Map<String,Object> create(Authentication a,@RequestBody(required=false)Map<String,String>b){return result(service.create(a,b==null?null:b.get("title")),"Plan created");}
 @PatchMapping("/{id}") public Map<String,Object> rename(Authentication a,@PathVariable Long id,@RequestBody Map<String,String>b){return result(service.rename(a,id,b.get("title")),"Plan renamed");}
 @PostMapping("/{id}/items") public Map<String,Object> add(Authentication a,@PathVariable Long id,@Valid @RequestBody PlanItemRequest r){return result(service.addItem(a,id,r),"Course added to plan");}
 @PatchMapping("/{id}/items/{itemId}") public Map<String,Object> move(Authentication a,@PathVariable Long id,@PathVariable Long itemId,@RequestBody Map<String,Integer>b){return result(service.moveItem(a,id,itemId,b.getOrDefault("semesterNumber",1)),"Course moved");}
 @DeleteMapping("/{id}/items/{itemId}") public Map<String,Object> remove(Authentication a,@PathVariable Long id,@PathVariable Long itemId){return result(service.removeItem(a,id,itemId),"Course removed");}
 @GetMapping("/{id}/validate") public Map<String,Object> validate(Authentication a,@PathVariable Long id){return ok(service.validate(a,id));}
 @GetMapping("/{id}/summary") public Map<String,Object> summary(Authentication a,@PathVariable Long id){return ok(service.summary(a,id));}
 @PostMapping("/{id}/submit") public Map<String,Object> submit(Authentication a,@PathVariable Long id){return result(service.submit(a,id),"Plan submitted for advisor review");}
 @PostMapping("/{id}/review") public Map<String,Object> review(Authentication a,@PathVariable Long id,@RequestBody Map<String,String>b){return result(service.review(a,id,b.getOrDefault("decision","APPROVED"),b.get("comments")),"Plan review saved");}
 @DeleteMapping("/{id}") public Map<String,Object> delete(Authentication a,@PathVariable Long id){service.delete(a,id);return Map.of("code",200,"message","Plan deleted");}
 private Map<String,Object> ok(Object d){return Map.of("code",200,"data",d);}private Map<String,Object> result(Object d,String m){return Map.of("code",200,"message",m,"data",d);}
}
