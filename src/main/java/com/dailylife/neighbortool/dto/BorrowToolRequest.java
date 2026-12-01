package com.dailylife.neighbortool.dto;

import jakarta.validation.constraints.*;

public record BorrowToolRequest(
        @NotBlank @Size(max = 80) String borrowerHandle,
        @Min(1) @Max(60) int rentalDays
) {}