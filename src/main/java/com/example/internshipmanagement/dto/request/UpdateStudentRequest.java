package com.example.internshipmanagement.dto.request;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter
public class UpdateStudentRequest {
    private String major;
    private String studentClass;
    private LocalDate dateOfBirth;
    private String address;
}