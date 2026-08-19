package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.CreateAssignmentRequest;
import com.example.internshipmanagement.dto.request.UpdateAssignmentStatusRequest;
import com.example.internshipmanagement.dto.response.AssignmentResponse;
import com.example.internshipmanagement.security.AuthenticatedUser;
import com.example.internshipmanagement.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/internship_assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<AssignmentResponse>> getAllAssignments(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy danh sách phân công thực tập thành công",
                assignmentService.getAllAssignments(currentUser));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{assignmentId}")
    public ApiResponse<AssignmentResponse> getAssignmentById(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy chi tiết phân công thực tập thành công",
                assignmentService.getAssignmentById(assignmentId, currentUser));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<AssignmentResponse>> createAssignment(
            @Valid @RequestBody CreateAssignmentRequest request) {
        ApiResponse<AssignmentResponse> response = ApiResponse.success(201,
                "Phân công thực tập thành công", assignmentService.createAssignment(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{assignmentId}/status")
    public ApiResponse<AssignmentResponse> updateStatus(
            @PathVariable Long assignmentId,
            @Valid @RequestBody UpdateAssignmentStatusRequest request) {
        return ApiResponse.success(200, "Cập nhật trạng thái phân công thành công",
                assignmentService.updateStatus(assignmentId, request));
    }
}