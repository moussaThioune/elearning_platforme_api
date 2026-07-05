package com.elearning.controller;

import com.elearning.dto.request.AiChatRequest;
import com.elearning.dto.response.AiChatResponse;
import com.elearning.dto.response.ApiResponse;
import com.elearning.service.AiAssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai-assistant")
@RequiredArgsConstructor
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(@Valid @RequestBody AiChatRequest request) {
        String reply = aiAssistantService.chat(request);
        return ResponseEntity.ok(ApiResponse.success(AiChatResponse.builder().reply(reply).build()));
    }
}
