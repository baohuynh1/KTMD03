package com.example.internshipmanagement.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<?> handleApiException(ApiException ex) {
        Map<String, Object> body = Map.of(
                "success", false,
                "status_code", ex.getStatusCode(),
                "error_code", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(err -> Map.of("field", err.getField(), "message", err.getDefaultMessage()))
                .toList();

        Map<String, Object> body = Map.of(
                "success", false,
                "status_code", 400,
                "error_code", "INVALID_INPUT_DATA",
                "message", "Dữ liệu đầu vào không hợp lệ",
                "errors", errors,
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<?> handleMissingParam(MissingServletRequestParameterException ex) {
        Map<String, Object> body = Map.of(
                "success", false,
                "status_code", 400,
                "error_code", "INVALID_INPUT_DATA",
                "message", "Thiếu tham số bắt buộc: " + ex.getParameterName(),
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        Map<String, Object> body = Map.of(
                "success", false,
                "status_code", 403,
                "error_code", "ACCESS_DENIED",
                "message", "Không đủ quyền hạn thực hiện thao tác",
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.status(403).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnknown(Exception ex) {
        Map<String, Object> body = Map.of(
                "success", false,
                "status_code", 500,
                "error_code", "INTERNAL_SERVER_ERROR",
                "message", "Đã xảy ra lỗi hệ thống",
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.status(500).body(body);
    }
}