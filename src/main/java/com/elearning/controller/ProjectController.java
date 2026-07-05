package com.elearning.controller;

import com.elearning.dto.request.ProjectRequest;
import com.elearning.dto.response.ApiResponse;
import com.elearning.dto.response.ProjectResponse;
import com.elearning.entity.*;
import com.elearning.repository.*;
import com.elearning.service.SpringProjectGeneratorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Projets pratiques (cas pratiques Spring Boot) proposés par les professeurs/admin aux étudiants. */
@RestController
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final ProjectCompletionRepository completionRepository;
    private final UserRepository userRepository;
    private final SpringProjectGeneratorService generatorService;

    /** Visible par tout utilisateur connecté (le frontend filtre déjà par filière côté étudiant). */
    @GetMapping("/api/projects")
    public ResponseEntity<List<ProjectResponse>> listAll(@AuthenticationPrincipal UserDetails ud) {
        User user = userRepository.findByEmail(ud.getUsername()).orElseThrow();
        return ResponseEntity.ok(projectRepository.findAllByOrderByIdDesc().stream()
            .map(p -> toResponse(p, user)).collect(Collectors.toList()));
    }

    @GetMapping("/api/teacher/projects")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<List<ProjectResponse>> listMine(@AuthenticationPrincipal UserDetails ud) {
        User teacher = userRepository.findByEmail(ud.getUsername()).orElseThrow();
        return ResponseEntity.ok(projectRepository.findByCreatedByOrderByIdDesc(teacher).stream()
            .map(p -> toResponse(p, teacher)).collect(Collectors.toList()));
    }

    @PostMapping("/api/teacher/projects")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<ProjectResponse> create(
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal UserDetails ud) {
        User teacher = userRepository.findByEmail(ud.getUsername()).orElseThrow();
        Project project = Project.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .groupId(request.getGroupId())
            .artifactId(request.getArtifactId())
            .packageName(request.getPackageName())
            .specialization(request.getSpecialization())
            .createdBy(teacher)
            .build();
        return ResponseEntity.ok(toResponse(projectRepository.save(project), teacher));
    }

    @PutMapping("/api/teacher/projects/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<ProjectResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal UserDetails ud) {
        User teacher = userRepository.findByEmail(ud.getUsername()).orElseThrow();
        Project project = projectRepository.findById(id).orElseThrow();
        checkOwnership(project, teacher);

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setGroupId(request.getGroupId());
        project.setArtifactId(request.getArtifactId());
        project.setPackageName(request.getPackageName());
        project.setSpecialization(request.getSpecialization());
        return ResponseEntity.ok(toResponse(projectRepository.save(project), teacher));
    }

    @DeleteMapping("/api/teacher/projects/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<ApiResponse<String>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails ud) {
        User teacher = userRepository.findByEmail(ud.getUsername()).orElseThrow();
        Project project = projectRepository.findById(id).orElseThrow();
        checkOwnership(project, teacher);
        completionRepository.deleteByProjectId(id);
        projectRepository.delete(project);
        return ResponseEntity.ok(ApiResponse.success("Projet supprimé", null));
    }

    @PostMapping("/api/projects/{id}/complete")
    public ResponseEntity<ApiResponse<String>> markComplete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails ud) {
        User user = userRepository.findByEmail(ud.getUsername()).orElseThrow();
        Project project = projectRepository.findById(id).orElseThrow();
        ProjectCompletion completion = completionRepository.findByUserAndProject(user, project)
            .orElse(ProjectCompletion.builder().user(user).project(project).build());
        completion.setCompleted(true);
        completionRepository.save(completion);
        return ResponseEntity.ok(ApiResponse.success("Projet marqué comme terminé", null));
    }

    @GetMapping("/api/projects/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) throws IOException {
        Project project = projectRepository.findById(id).orElseThrow();
        byte[] zip = generatorService.generateZip(project);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment()
            .filename(project.getArtifactId() + ".zip").build());
        return ResponseEntity.ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(zip);
    }

    private void checkOwnership(Project project, User teacher) {
        boolean isOwner = project.getCreatedBy() != null && project.getCreatedBy().getId().equals(teacher.getId());
        if (teacher.getRole() != Role.ROLE_ADMIN && !isOwner) {
            throw new RuntimeException("Accès refusé : vous n'êtes pas l'auteur de ce projet");
        }
    }

    private ProjectResponse toResponse(Project project, User user) {
        boolean completed = completionRepository.findByUserAndProject(user, project)
            .map(ProjectCompletion::isCompleted).orElse(false);
        return ProjectResponse.builder()
            .id(project.getId())
            .title(project.getTitle())
            .description(project.getDescription())
            .groupId(project.getGroupId())
            .artifactId(project.getArtifactId())
            .packageName(project.getPackageName())
            .specialization(project.getSpecialization())
            .createdByName(project.getCreatedBy() != null ? project.getCreatedBy().getFirstName() + ' ' + project.getCreatedBy().getLastName() : null)
            .completed(completed)
            .createdAt(project.getCreatedAt())
            .build();
    }
}
