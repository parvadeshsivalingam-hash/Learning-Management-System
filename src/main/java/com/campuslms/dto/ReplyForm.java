package com.campuslms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReplyForm {

    @NotBlank(message = "Reply cannot be empty")
    @Size(min = 2, max = 5000, message = "Reply must be between 2 and 5000 characters")
    private String body;
}
