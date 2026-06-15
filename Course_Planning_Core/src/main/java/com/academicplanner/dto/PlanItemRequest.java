package com.academicplanner.dto;
import jakarta.validation.constraints.*;
public record PlanItemRequest(@NotNull Long courseId,@Min(1) @Max(12) int semesterNumber) {}
