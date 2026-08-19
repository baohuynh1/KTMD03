package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.LoginRequest;
import com.example.internshipmanagement.dto.response.LoginResponse;
import com.example.internshipmanagement.entity.User;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.UserRepository;
import com.example.internshipmanagement.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ApiException(401, "BAD_CREDENTIALS",
                        "Sai tên đăng nhập hoặc mật khẩu"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException(401, "BAD_CREDENTIALS",
                    "Sai tên đăng nhập hoặc mật khẩu");
        }

        if (!user.getIsActive()) {
            throw new ApiException(403, "ACCESS_DENIED",
                    "Tài khoản đã bị vô hiệu hóa");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(),
                user.getRole().name());

        return new LoginResponse(token, "Bearer", user.getUserId(),
                user.getUsername(), user.getFullName(), user.getRole().name());
    }
}
