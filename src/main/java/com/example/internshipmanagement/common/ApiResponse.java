package com.example.internshipmanagement.common;
import lombok.Builder;
import lombok.Getter;
import java.time.Instant;
@Getter
@Builder
public class ApiResponse<T>{
    private boolean success;
    private int statusCode;
    private String message;
    private T data;
    private Instant timestamp;
    public static <T> ApiResponse<T> success (int statusCode, String message, T data){
        return ApiResponse.<T>builder()
                .success(true)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();

    }
}


