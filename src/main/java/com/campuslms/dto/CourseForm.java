package com.campuslms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseForm {

    @NotBlank(message = "Course title is required")
    @Size(min = 5, max = 160, message = "Title must be between 5 and 160 characters")
    private String title;

    @NotBlank(message = "Course description is required")
    @Size(min = 20, max = 6000, message = "Description must be between 20 and 6000 characters")
    private String description;

    @NotBlank(message = "Category is required")
    @Size(max = 80)
    private String category;

    @NotBlank(message = "Level is required")
    private String level = "Beginner";

    @Size(max = 500)
    private String thumbnailUrl;

    @Min(value = 1, message = "Duration must be at least 1 hour")
    @Max(value = 500, message = "Duration cannot exceed 500 hours")
    private int durationHours = 10;
}
