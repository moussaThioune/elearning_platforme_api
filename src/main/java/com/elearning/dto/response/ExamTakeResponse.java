package com.elearning.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ExamTakeResponse {
    private Long examId;
    private String examTitle;
    private String examDescription;
    private String studentName;
    private String studentEmail;
    private String status;
    private List<ExamQuestionResponse> questions;
    private long gradingDelayMinutes;
}
