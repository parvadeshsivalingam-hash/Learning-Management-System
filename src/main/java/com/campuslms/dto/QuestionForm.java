package com.campuslms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestionForm {

    @NotBlank(message = "Question text is required")
    private String questionText;

    @NotBlank(message = "Option A is required")
    @Size(max = 500)
    private String optionA;

    @NotBlank(message = "Option B is required")
    @Size(max = 500)
    private String optionB;

    @NotBlank(message = "Option C is required")
    @Size(max = 500)
    private String optionC;

    @NotBlank(message = "Option D is required")
    @Size(max = 500)
    private String optionD;

    @Pattern(regexp = "[A-D]", message = "Correct option must be A, B, C or D")
    private String correctOption = "A";

    @Min(value = 1, message = "Marks must be at least 1")
    @Max(value = 100, message = "Marks cannot exceed 100")
    private int marks = 1;
}
