package com.example.internshipmanagement.exception;
import lombok.Getter;
@Getter
public class ApiException extends RuntimeException {
    private final int statusCode;
    private final String errorCode;

    public ApiException(int statusCode, String errorCode, String message){
        super(message);
        this.statusCode=statusCode;
        this.errorCode=errorCode;
    }
}
