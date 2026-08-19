package com.example.internshipmanagement.security;

import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> body = Map.of(
                "success", false,
                "status_code", 401,
                "error_code", "INVALID_JWT_TOKEN",
                "message", "Chưa đăng nhập hoặc token không hợp lệ",
                "timestamp", Instant.now().toString()
        );

        new ObjectMapper().writeValue(response.getOutputStream(), body);
    }
}
