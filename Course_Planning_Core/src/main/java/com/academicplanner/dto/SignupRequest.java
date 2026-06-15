package com.academicplanner.dto;
import jakarta.validation.constraints.*;
public record SignupRequest(@NotBlank String fullName,@NotBlank @Email String email,@NotBlank @Size(min=8) String password,
 @NotBlank String registrationNumber,@NotBlank String program,@Min(1) @Max(12) int currentSemester) {}
