package com.academicplanner.dto;
import jakarta.validation.constraints.NotNull;
public record PrerequisiteRequest(@NotNull Long courseId,@NotNull Long prerequisiteCourseId,String minimumGrade) {}
