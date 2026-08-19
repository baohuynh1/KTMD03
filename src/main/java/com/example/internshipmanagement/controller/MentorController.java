package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.CreateMentorRequest;
import com.example.internshipmanagement.dto.request.UpdateMentorRequest;
import com.example.internshipmanagement.dto.response.MentorResponse;
import com.example.internshipmanagement.security.AuthenticatedUser;
import com.example.internshipmanagement.service.MentorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/mentors")
public class MentorController {

    private final MentorService mentorService;

    public MentorController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @GetMapping
    public ApiResponse<List<MentorResponse>> getAllMentors() {
        return ApiResponse.success(200, "Lấy danh sách giáo viên thành công",
                mentorService.getAllMentors());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{mentorId}")
    public ApiResponse<MentorResponse> getMentorById(@PathVariable Long mentorId,
                                                     @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy thông tin giáo viên thành công",
                mentorService.getMentorById(mentorId, currentUser));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<MentorResponse>> createMentor(@Valid @RequestBody CreateMentorRequest request) {
        ApiResponse<MentorResponse> response = ApiResponse.success(201, "Tạo giáo viên thành công",
                mentorService.createMentor(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR')")
    @PutMapping("/{mentorId}")
    public ApiResponse<MentorResponse> updateMentor(@PathVariable Long mentorId,
                                                    @Valid @RequestBody UpdateMentorRequest request,
                                                    @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Cập nhật giáo viên thành công",
                mentorService.updateMentor(mentorId, request, currentUser));
    }
}