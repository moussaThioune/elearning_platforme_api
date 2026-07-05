package com.elearning.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AiChatRequest {

    @NotEmpty
    private List<AiChatMessage> messages;

    @Data
    public static class AiChatMessage {
        private String role;
        private String content;
    }
}
