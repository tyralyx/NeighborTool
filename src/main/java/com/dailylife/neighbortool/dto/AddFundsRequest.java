package com.dailylife.neighbortool.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AddFundsRequest(
        @NotNull @DecimalMin("0.01") BigDecimal amount
) {}