package com.example.internshipmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class UpdateWeightRequest {

    @NotNull(message = "Trọng số không được để trống")
    @DecimalMin(value = "0.01", message = "Trọng số phải lớn hơn 0")
    private BigDecimal weight;
}