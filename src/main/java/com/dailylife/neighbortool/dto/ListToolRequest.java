package com.dailylife.neighbortool.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ListToolRequest(
        @NotBlank @Size(max = 50) String toolCode,
        @NotBlank @Size(max = 80) String ownerHandle,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 60) String category,
        @NotBlank @Size(max = 255) String conditionNotes,
        @NotNull @DecimalMin("0.00") BigDecimal dailyFee,
        @NotNull @DecimalMin("0.00") BigDecimal depositAmount,
        @NotNull @DecimalMin("0.00") BigDecimal lateFeePerDay
) {}