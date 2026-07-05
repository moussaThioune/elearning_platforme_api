package com.elearning.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExamQuestionResponse {
    private Long id;
    private String questionText;
    private Integer maxScore;
    private Integer orderIndex;
}
