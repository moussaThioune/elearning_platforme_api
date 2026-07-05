package com.elearning.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class ProjectResponse {
    private Long id;
    private String title;
    private String description;
    private String groupId;
    private String artifactId;
    private String packageName;
    private String specialization;
    private String createdByName;
    private boolean completed;
    private LocalDateTime createdAt;
}
