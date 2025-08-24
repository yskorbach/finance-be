package com.finance.finance_be.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record BudgetPlanUpsertRequest(
        // "2025-09"
        @Pattern(regexp="^\\d{4}-(0[1-9]|1[0-2])$") String yearMonth,
        @NotEmpty List<@Valid BudgetItemRequest> items
) {
}
