package com.campuslms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnnouncementForm {

    @NotBlank(message = "Title is required")
    @Size(max = 180)
    private String title;

    @NotBlank(message = "Message is required")
    private String message;
}
