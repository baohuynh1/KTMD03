package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.CreateResultRequest;
import com.example.internshipmanagement.dto.request.UpdateResultRequest;
import com.example.internshipmanagement.dto.response.ResultResponse;
import com.example.internshipmanagement.security.AuthenticatedUser;
import com.example.internshipmanagement.service.ResultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assessment_results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<ResultResponse>> getAllResults(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy danh sách kết quả đánh giá thành công",
                resultService.getAllResults(currentUser));
    }

    @PreAuthorize("hasRole('MENTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<ResultResponse>> createResult(
            @Valid @RequestBody CreateResultRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        ApiResponse<ResultResponse> response = ApiResponse.success(201,
                "Tạo kết quả đánh giá thành công", resultService.createResult(request, currentUser));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('MENTOR')")
    @PutMapping("/{resultId}")
    public ApiResponse<ResultResponse> updateResult(
            @PathVariable Long resultId,
            @Valid @RequestBody UpdateResultRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Cập nhật kết quả đánh giá thành công",
                resultService.updateResult(resultId, request, currentUser));
    }
}
