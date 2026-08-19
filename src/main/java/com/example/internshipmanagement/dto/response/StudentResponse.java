package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDate;

@Getter @AllArgsConstructor
public class StudentResponse {
    private Long studentId;
    private String username;
    private String fullName;
    private String email;
    private String studentCode;
    private String major;
    private String studentClass;
    private LocalDate dateOfBirth;
    private String address;
}