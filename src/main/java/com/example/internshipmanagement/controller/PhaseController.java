package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.PhaseRequest;
import com.example.internshipmanagement.dto.response.PhaseResponse;
import com.example.internshipmanagement.service.PhaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/internship_phases")
public class PhaseController {

    private final PhaseService phaseService;

    public PhaseController(PhaseService phaseService) {
        this.phaseService = phaseService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<PhaseResponse>> getAllPhases() {
        return ApiResponse.success(200, "Lấy danh sách giai đoạn thực tập thành công",
                phaseService.getAllPhases());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{phaseId}")
    public ApiResponse<PhaseResponse> getPhaseById(@PathVariable Long phaseId) {
        return ApiResponse.success(200, "Lấy thông tin giai đoạn thực tập thành công",
                phaseService.getPhaseById(phaseId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<PhaseResponse>> createPhase(@Valid @RequestBody PhaseRequest request) {
        ApiResponse<PhaseResponse> response = ApiResponse.success(201,
                "Tạo giai đoạn thực tập thành công", phaseService.createPhase(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{phaseId}")
    public ApiResponse<PhaseResponse> updatePhase(@PathVariable Long phaseId,
                                                  @Valid @RequestBody PhaseRequest request) {
        return ApiResponse.success(200, "Cập nhật giai đoạn thực tập thành công",
                phaseService.updatePhase(phaseId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{phaseId}")
    public ApiResponse<Void> deletePhase(@PathVariable Long phaseId) {
        phaseService.deletePhase(phaseId);
        return ApiResponse.success(200, "Xóa giai đoạn thực tập thành công", null);
    }
}
