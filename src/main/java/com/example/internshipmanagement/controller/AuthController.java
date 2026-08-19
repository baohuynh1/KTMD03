package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.security.AuthenticatedUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.LoginRequest;
import com.example.internshipmanagement.dto.response.LoginResponse;
import com.example.internshipmanagement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse result = authService.login(request);
        return ApiResponse.success(200, "Đăng nhập thành công", result);
    }
    @GetMapping("/me")
    public ApiResponse<AuthenticatedUser> me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Lấy thông tin thành công", currentUser);
    }
}