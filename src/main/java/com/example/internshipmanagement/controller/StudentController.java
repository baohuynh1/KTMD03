package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.CreateStudentRequest;
import com.example.internshipmanagement.dto.request.UpdateStudentRequest;
import com.example.internshipmanagement.dto.response.StudentResponse;
import com.example.internshipmanagement.security.AuthenticatedUser;
import com.example.internshipmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR')")
    @GetMapping
    public ApiResponse<List<StudentResponse>> getAllStudents(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy danh sách sinh viên thành công",
                studentService.getAllStudents(currentUser));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR', 'STUDENT')")
    @GetMapping("/{studentId}")
    public ApiResponse<StudentResponse> getStudentById(@PathVariable Long studentId,
                                                       @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy thông tin sinh viên thành công",
                studentService.getStudentById(studentId, currentUser));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<StudentResponse>> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        ApiResponse<StudentResponse> response = ApiResponse.success(201, "Tạo sinh viên thành công",
                studentService.createStudent(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @PutMapping("/{studentId}")
    public ApiResponse<StudentResponse> updateStudent(@PathVariable Long studentId,
                                                      @Valid @RequestBody UpdateStudentRequest request,
                                                      @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Cập nhật sinh viên thành công",
                studentService.updateStudent(studentId, request, currentUser));
    }
}