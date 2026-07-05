package com.elearning.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamQuestionRequest {

    @NotBlank
    private String questionText;

    @NotBlank
    private String referenceAnswer;

    @NotNull
    @Min(1)
    private Integer maxScore;
}
