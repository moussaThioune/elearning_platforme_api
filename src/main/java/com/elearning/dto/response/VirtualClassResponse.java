package com.elearning.dto.response;

import com.elearning.entity.VirtualClass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VirtualClassResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private String roomName;
    private String recordingUrl;
    private String status;
    private String teacherName;
    private String courseTitle;
    private LocalDateTime createdAt;

    public static VirtualClassResponse fromEntity(VirtualClass vc) {
        return VirtualClassResponse.builder()
            .id(vc.getId())
            .title(vc.getTitle())
            .description(vc.getDescription())
            .scheduledAt(vc.getScheduledAt())
            .durationMinutes(vc.getDurationMinutes())
            .roomName(vc.getRoomName())
            .recordingUrl(vc.getRecordingUrl())
            .status(vc.getStatus())
            .teacherName(vc.getTeacher() != null ? vc.getTeacher().getFirstName() + " " + vc.getTeacher().getLastName() : null)
            .courseTitle(vc.getCourse() != null ? vc.getCourse().getTitle() : null)
            .createdAt(vc.getCreatedAt())
            .build();
    }
}
