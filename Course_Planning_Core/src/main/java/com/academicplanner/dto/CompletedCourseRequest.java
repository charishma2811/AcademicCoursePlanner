package com.academicplanner.dto;
import java.time.LocalDate; import jakarta.validation.constraints.*;
public record CompletedCourseRequest(@NotNull Long courseId,@NotBlank String grade,LocalDate completedOn) {}
