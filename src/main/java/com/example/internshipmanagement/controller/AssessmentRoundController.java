package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.RoundRequest;
import com.example.internshipmanagement.dto.response.RoundResponse;
import com.example.internshipmanagement.service.AssessmentRoundService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assessment_rounds")
public class AssessmentRoundController {

    private final AssessmentRoundService roundService;

    public AssessmentRoundController(AssessmentRoundService roundService) {
        this.roundService = roundService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<RoundResponse>> getAllRounds(
            @RequestParam(required = false) Long phaseId) {
        return ApiResponse.success(200, "Lấy danh sách đợt đánh giá thành công",
                roundService.getAllRounds(phaseId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{roundId}")
    public ApiResponse<RoundResponse> getRoundById(@PathVariable Long roundId) {
        return ApiResponse.success(200, "Lấy thông tin đợt đánh giá thành công",
                roundService.getRoundById(roundId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<RoundResponse>> createRound(@Valid @RequestBody RoundRequest request) {
        ApiResponse<RoundResponse> response = ApiResponse.success(201,
                "Tạo đợt đánh giá thành công", roundService.createRound(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{roundId}")
    public ApiResponse<RoundResponse> updateRound(@PathVariable Long roundId,
                                                  @Valid @RequestBody RoundRequest request) {
        return ApiResponse.success(200, "Cập nhật đợt đánh giá thành công",
                roundService.updateRound(roundId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{roundId}")
    public ApiResponse<Void> deleteRound(@PathVariable Long roundId) {
        roundService.deleteRound(roundId);
        return ApiResponse.success(200, "Xóa đợt đánh giá thành công", null);
    }
}