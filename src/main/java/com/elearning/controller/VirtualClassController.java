package com.elearning.controller;

import com.elearning.dto.response.VirtualClassResponse;
import com.elearning.entity.Course;
import com.elearning.entity.VirtualClass;
import com.elearning.entity.User;
import com.elearning.repository.CourseRepository;
import com.elearning.repository.VirtualClassRepository;
import com.elearning.repository.UserRepository;
import com.elearning.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class VirtualClassController {

    private final VirtualClassRepository virtualClassRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final FileStorageService fileStorageService;

    @GetMapping("/api/virtual-classes")
    @Transactional(readOnly = true)
    public ResponseEntity<List<VirtualClassResponse>> getAll() {
        return ResponseEntity.ok(virtualClassRepository.findAll().stream()
            .map(VirtualClassResponse::fromEntity).toList());
    }

    @GetMapping("/api/virtual-classes/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<VirtualClassResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(VirtualClassResponse.fromEntity(virtualClassRepository.findById(id).orElseThrow()));
    }

    @PostMapping("/api/teacher/virtual-classes")
    @Transactional
    public ResponseEntity<VirtualClassResponse> create(
            @RequestBody VirtualClass data,
            @AuthenticationPrincipal UserDetails userDetails) {
        User teacher = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        data.setTeacher(teacher);
        data.setStatus("SCHEDULED");
        data.setRoomName("elearning-" + UUID.randomUUID());
        data.setRecordingUrl(null);
        if (data.getCourse() != null && data.getCourse().getId() != null) {
            Course course = courseRepository.findById(data.getCourse().getId()).orElse(null);
            data.setCourse(course);
        } else {
            data.setCourse(null);
        }
        VirtualClass saved = virtualClassRepository.save(data);
        return ResponseEntity.ok(VirtualClassResponse.fromEntity(saved));
    }

    @PutMapping("/api/teacher/virtual-classes/{id}/status")
    @Transactional
    public ResponseEntity<VirtualClassResponse> updateStatus(
            @PathVariable Long id, @RequestParam String status) {
        VirtualClass vc = virtualClassRepository.findById(id).orElseThrow();
        vc.setStatus(status);
        return ResponseEntity.ok(VirtualClassResponse.fromEntity(virtualClassRepository.save(vc)));
    }

    @PostMapping("/api/teacher/virtual-classes/{id}/recording")
    @Transactional
    public ResponseEntity<VirtualClassResponse> uploadRecording(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) throws IOException {
        VirtualClass vc = virtualClassRepository.findById(id).orElseThrow();
        String url = fileStorageService.store(file, "recordings");
        vc.setRecordingUrl(url);
        vc.setStatus("COMPLETED");
        return ResponseEntity.ok(VirtualClassResponse.fromEntity(virtualClassRepository.save(vc)));
    }
}
