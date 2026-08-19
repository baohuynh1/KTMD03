package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class MentorResponse {
    private Long mentorId;
    private String username;
    private String fullName;
    private String email;
    private String department;
    private String academicRank;
}
