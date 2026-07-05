package com.elearning.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectRequest {
    @NotBlank private String title;
    private String description;
    @NotBlank private String groupId;
    @NotBlank private String artifactId;
    @NotBlank private String packageName;
    private String specialization;
}
