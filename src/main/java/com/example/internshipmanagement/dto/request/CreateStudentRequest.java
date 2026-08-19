package com.example.internshipmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter
public class CreateStudentRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotBlank(message = "Mã sinh viên không được để trống")
    private String studentCode;

    private String major;
    private String studentClass;
    private LocalDate dateOfBirth;
    private String address;
}
