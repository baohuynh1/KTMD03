package com.example.internshipmanagement.controller;

import com.example.internshipmanagement.common.ApiResponse;
import com.example.internshipmanagement.dto.request.*;
import com.example.internshipmanagement.dto.response.UserResponse;
import com.example.internshipmanagement.security.AuthenticatedUser;
import com.example.internshipmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ApiResponse<List<UserResponse>> getAllUsers() {
        return ApiResponse.success(200, "Lấy danh sách người dùng thành công",
                userService.getAllUsers());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ApiResponse<UserResponse> getUserById(@PathVariable Long userId) {
        return ApiResponse.success(200, "Lấy thông tin người dùng thành công",
                userService.getUserById(userId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        ApiResponse<UserResponse> response = ApiResponse.success(201, "Tạo người dùng thành công",
                userService.createUser(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}")
    public ApiResponse<UserResponse> updateUser(@PathVariable Long userId,
                                                @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.success(200, "Cập nhật người dùng thành công",
                userService.updateUser(userId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/status")
    public ApiResponse<UserResponse> updateStatus(@PathVariable Long userId,
                                                  @Valid @RequestBody UpdateStatusRequest request) {
        return ApiResponse.success(200, "Cập nhật trạng thái thành công",
                userService.updateStatus(userId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/role")
    public ApiResponse<UserResponse> updateRole(@PathVariable Long userId,
                                                @Valid @RequestBody UpdateRoleRequest request,
                                                @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ApiResponse.success(200, "Cập nhật vai trò thành công",
                userService.updateRole(userId, request, currentUser));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ApiResponse<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ApiResponse.success(200, "Xóa người dùng thành công", null);
    }
}