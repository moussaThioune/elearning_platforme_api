package com.elearning.controller;

import com.elearning.dto.request.ExamCreateRequest;
import com.elearning.dto.response.ApiResponse;
import com.elearning.dto.response.ExamResponse;
import com.elearning.dto.response.ExamSubmissionDetailResponse;
import com.elearning.service.ExamReportService;
import com.elearning.service.ExamScanSubmissionService;
import com.elearning.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/teacher/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final ExamReportService reportService;
    private final ExamScanSubmissionService scanSubmissionService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ExamResponse>> createExam(
            @RequestPart("exam") @Valid ExamCreateRequest request,
            @RequestPart("studentList") MultipartFile studentListFile,
            @RequestPart(value = "examFile", required = false) MultipartFile examFile,
            @RequestPart(value = "correctionFile", required = false) MultipartFile correctionFile,
            @AuthenticationPrincipal UserDetails user) throws IOException {
        ExamResponse exam = examService.createExam(request, studentListFile, examFile, correctionFile, user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Examen créé avec succès", exam));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamResponse>>> getMyExams(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(examService.getExamsByProfessor(user.getUsername())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamResponse>> getExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(examService.getExamById(id, user.getUsername())));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<ExamResponse>> publishExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        ExamResponse exam = examService.publishExam(id, user.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Examen publié et invitations envoyées", exam));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<ApiResponse<ExamResponse>> closeExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        ExamResponse exam = examService.closeExam(id, user.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Examen clôturé", exam));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        examService.deleteExam(id, user.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Examen supprimé", null));
    }

    @PostMapping(value = "/{id}/students/{studentId}/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ExamSubmissionDetailResponse>> uploadScannedCopy(
            @PathVariable Long id,
            @PathVariable Long studentId,
            @RequestParam("files") List<MultipartFile> files,
            @AuthenticationPrincipal UserDetails user) throws IOException {
        ExamSubmissionDetailResponse detail = scanSubmissionService.uploadAndGradeScan(id, studentId, files, user.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Copie scannée analysée et corrigée", detail));
    }

    @GetMapping("/{id}/students/{studentId}/submission")
    public ResponseEntity<ApiResponse<ExamSubmissionDetailResponse>> getSubmissionDetail(
            @PathVariable Long id,
            @PathVariable Long studentId,
            @AuthenticationPrincipal UserDetails user) {
        ExamSubmissionDetailResponse detail = scanSubmissionService.getSubmissionDetail(id, studentId, user.getUsername());
        return ResponseEntity.ok(ApiResponse.success(detail));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id) throws IOException {
        byte[] report = reportService.generateExcelReport(id);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"exam-report-" + id + ".xlsx\"")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(report);
    }
}
