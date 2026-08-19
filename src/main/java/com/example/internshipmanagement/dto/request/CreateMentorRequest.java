package com.example.internshipmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CreateMentorRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    private String department;
    private String academicRank;
}