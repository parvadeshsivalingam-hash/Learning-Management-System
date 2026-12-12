package com.campuslms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuizForm {

    @NotBlank(message = "Quiz title is required")
    @Size(max = 180)
    private String title;

    @Size(max = 2000)
    private String description;

    @Min(value = 1, message = "Duration must be at least 1 minute")
    @Max(value = 300, message = "Duration cannot exceed 300 minutes")
    private int durationMinutes = 15;

    private boolean published = false;
}
