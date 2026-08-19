package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter @AllArgsConstructor
public class RoundCriterionResponse {
    private Long roundCriterionId;
    private Long roundId;
    private Long criterionId;
    private String criterionName;
    private BigDecimal weight;
}