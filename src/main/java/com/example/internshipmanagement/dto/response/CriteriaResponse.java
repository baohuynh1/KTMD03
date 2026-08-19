package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter @AllArgsConstructor
public class CriteriaResponse {
    private Long criterionId;
    private String criterionName;
    private String description;
    private BigDecimal maxScore;
}