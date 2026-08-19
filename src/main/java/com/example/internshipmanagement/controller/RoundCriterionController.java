package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.RoundCriterionRequest;
import com.example.internshipmanagement.dto.request.UpdateWeightRequest;
import com.example.internshipmanagement.dto.response.RoundCriterionResponse;
import com.example.internshipmanagement.service.RoundCriterionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/round_criteria")
public class RoundCriterionController {

    private final RoundCriterionService roundCriterionService;

    public RoundCriterionController(RoundCriterionService roundCriterionService) {
        this.roundCriterionService = roundCriterionService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<RoundCriterionResponse>> getByRound(@RequestParam Long roundId) {
        return ApiResponse.success(200, "Lấy danh sách tiêu chí trong đợt đánh giá thành công",
                roundCriterionService.getByRound(roundId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{roundCriterionId}")
    public ApiResponse<RoundCriterionResponse> getById(@PathVariable Long roundCriterionId) {
        return ApiResponse.success(200, "Lấy chi tiết tiêu chí trong đợt đánh giá thành công",
                roundCriterionService.getById(roundCriterionId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<RoundCriterionResponse>> create(
            @Valid @RequestBody RoundCriterionRequest request) {
        ApiResponse<RoundCriterionResponse> response = ApiResponse.success(201,
                "Thêm tiêu chí vào đợt đánh giá thành công", roundCriterionService.create(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{roundCriterionId}")
    public ApiResponse<RoundCriterionResponse> updateWeight(@PathVariable Long roundCriterionId,
                                                            @Valid @RequestBody UpdateWeightRequest request) {
        return ApiResponse.success(200, "Cập nhật trọng số thành công",
                roundCriterionService.updateWeight(roundCriterionId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{roundCriterionId}")
    public ApiResponse<Void> delete(@PathVariable Long roundCriterionId) {
        roundCriterionService.delete(roundCriterionId);
        return ApiResponse.success(200, "Xóa tiêu chí khỏi đợt đánh giá thành công", null);
    }
}