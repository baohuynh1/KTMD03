package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter @AllArgsConstructor
public class AssignmentResponse {
    private Long assignmentId;
    private Long studentId;
    private String studentName;
    private Long mentorId;
    private String mentorName;
    private Long phaseId;
    private String phaseName;
    private LocalDateTime assignedDate;
    private String status;
}