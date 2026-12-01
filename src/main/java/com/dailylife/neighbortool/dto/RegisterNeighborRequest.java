package com.dailylife.neighbortool.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RegisterNeighborRequest(
        @NotBlank @Size(max = 80) String handle,
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 80) String apartmentOrBlock,
        @NotNull @DecimalMin("0.00") BigDecimal initialBalance
) {}