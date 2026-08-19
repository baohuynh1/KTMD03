package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.CriteriaRequest;
import com.example.internshipmanagement.dto.response.CriteriaResponse;
import com.example.internshipmanagement.service.CriteriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/evaluation_criteria")
public class CriteriaController {

    private final CriteriaService criteriaService;

    public CriteriaController(CriteriaService criteriaService) {
        this.criteriaService = criteriaService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<CriteriaResponse>> getAllCriteria() {
        return ApiResponse.success(200, "Lấy danh sách tiêu chí đánh giá thành công",
                criteriaService.getAllCriteria());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{criterionId}")
    public ApiResponse<CriteriaResponse> getCriteriaById(@PathVariable Long criterionId) {
        return ApiResponse.success(200, "Lấy thông tin tiêu chí đánh giá thành công",
                criteriaService.getCriteriaById(criterionId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<CriteriaResponse>> createCriteria(@Valid @RequestBody CriteriaRequest request) {
        ApiResponse<CriteriaResponse> response = ApiResponse.success(201,
                "Tạo tiêu chí đánh giá thành công", criteriaService.createCriteria(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{criterionId}")
    public ApiResponse<CriteriaResponse> updateCriteria(@PathVariable Long criterionId,
                                                        @Valid @RequestBody CriteriaRequest request) {
        return ApiResponse.success(200, "Cập nhật tiêu chí đánh giá thành công",
                criteriaService.updateCriteria(criterionId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{criterionId}")
    public ApiResponse<Void> deleteCriteria(@PathVariable Long criterionId) {
        criteriaService.deleteCriteria(criterionId);
        return ApiResponse.success(200, "Xóa tiêu chí đánh giá thành công", null);
    }
}
