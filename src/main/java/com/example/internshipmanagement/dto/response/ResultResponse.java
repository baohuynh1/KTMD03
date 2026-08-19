package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @AllArgsConstructor
public class ResultResponse {
    private Long resultId;
    private Long assignmentId;
    private Long roundId;
    private Long criterionId;
    private String criterionName;
    private BigDecimal score;
    private String comments;
    private String evaluatedByUsername;
    private LocalDateTime evaluationDate;
}