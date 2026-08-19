package com.example.internshipmanagement.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateMentorRequest {
    private String department;
    private String academicRank;
}