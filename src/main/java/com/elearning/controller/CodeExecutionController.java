package com.elearning.controller;

import com.elearning.dto.request.CodeExecutionRequest;
import com.elearning.dto.response.ApiResponse;
import com.elearning.service.CodeExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ide")
@RequiredArgsConstructor
public class CodeExecutionController {

    private final CodeExecutionService codeExecutionService;

    @PostMapping("/execute")
    public ResponseEntity<ApiResponse<Map<String, Object>>> execute(
            @Valid @RequestBody CodeExecutionRequest request) {
        return ResponseEntity.ok(codeExecutionService.executeCode(request));
    }
}
