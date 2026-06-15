package com.academicplanner.controller;
import java.util.Map; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import com.academicplanner.service.DashboardService;
@RestController @RequestMapping("/api/dashboard") public class DashboardController {private final DashboardService service;public DashboardController(DashboardService s){service=s;}@GetMapping public Map<String,Object> dashboard(Authentication a){return Map.of("code",200,"data",service.dashboard(a));}}
