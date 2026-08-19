package com.example.internshipmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDate;

@Getter @AllArgsConstructor
public class RoundResponse {
    private Long roundId;
    private Long phaseId;
    private String phaseName;
    private String roundName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private Boolean isActive;
}