package com.campuslms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonForm {

    @NotBlank(message = "Lesson title is required")
    @Size(max = 180)
    private String title;

    @NotBlank(message = "Lesson content is required")
    private String content;

    @Size(max = 500)
    private String videoUrl;

    @Min(value = 1, message = "Order must be at least 1")
    private int orderIndex = 1;

    private boolean published = true;
}
