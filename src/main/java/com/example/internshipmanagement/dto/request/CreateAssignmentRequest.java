package com.example.internshipmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CreateAssignmentRequest {

    @NotNull(message = "studentId không được để trống")
    private Long studentId;

    @NotNull(message = "mentorId không được để trống")
    private Long mentorId;

    @NotNull(message = "phaseId không được để trống")
    private Long phaseId;
}