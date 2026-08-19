package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.*;
import com.example.internshipmanagement.dto.response.UserResponse;
import com.example.internshipmanagement.entity.Role;
import com.example.internshipmanagement.entity.User;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.UserRepository;
import com.example.internshipmanagement.security.AuthenticatedUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public UserResponse getUserById(Long userId) {
        User user = findUserOrThrow(userId);
        return mapToResponse(user);
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE", "Tên đăng nhập đã tồn tại");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(request.getRole());
        user.setIsActive(true);

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = findUserOrThrow(userId);
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    public UserResponse updateStatus(Long userId, UpdateStatusRequest request) {
        User user = findUserOrThrow(userId);
        user.setIsActive(request.getIsActive());

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    public UserResponse updateRole(Long userId, UpdateRoleRequest request, AuthenticatedUser currentUser) {
        User user = findUserOrThrow(userId);

        if (user.getRole() == Role.ADMIN && !user.getUserId().equals(currentUser.userId())) {
            throw new ApiException(403, "ACCESS_DENIED",
                    "Không được phép sửa quyền của Admin khác");
        }

        user.setRole(request.getRole());
        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    public void deleteUser(Long userId) {
        User user = findUserOrThrow(userId);
        userRepository.delete(user);
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy người dùng với ID: " + userId));
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getUserId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getPhoneNumber(), user.getRole().name(),
                user.getIsActive(), user.getCreatedAt(), user.getUpdatedAt()
        );
    }
}