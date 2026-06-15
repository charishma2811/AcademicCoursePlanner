package com.academicplanner.controller;
import java.util.Map; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import com.academicplanner.dto.*; import com.academicplanner.service.AuthService;
@RestController @RequestMapping("/api/auth")
public class AuthController {private final AuthService service;public AuthController(AuthService s){service=s;}
 @PostMapping({"/signup", "/register"}) public Map<String,Object> signup(@Valid @RequestBody SignupRequest r){return service.signup(r);}
 @PostMapping({"/signin", "/login"}) public Map<String,Object> signin(@Valid @RequestBody SigninRequest r){return service.signin(r);}
 @GetMapping("/me") public Map<String,Object> me(Authentication a){return service.me(a);}
}
