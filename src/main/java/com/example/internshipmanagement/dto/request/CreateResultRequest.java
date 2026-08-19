package com.example.internshipmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class CreateResultRequest {

    @NotNull(message = "assignmentId không được để trống")
    private Long assignmentId;

    @NotNull(message = "roundId không được để trống")
    private Long roundId;

    @NotNull(message = "criterionId không được để trống")
    private Long criterionId;

    @NotNull(message = "Điểm số không được để trống")
    @DecimalMin(value = "0", inclusive = true, message = "Điểm số không được nhỏ hơn 0")
    private BigDecimal score;

    private String comments;
}