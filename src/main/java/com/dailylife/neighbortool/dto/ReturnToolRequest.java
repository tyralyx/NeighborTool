package com.dailylife.neighbortool.dto;

import jakarta.validation.constraints.Size;

public record ReturnToolRequest(
        @Size(max = 255) String updatedConditionNotes
) {}