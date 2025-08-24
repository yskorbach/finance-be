package com.finance.finance_be.controller.dto;

import com.finance.finance_be.model.BudgetCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BudgetItemRequest(@NotNull BudgetCategory category,
                                @NotNull @DecimalMin(value = "0.00") BigDecimal amountPlanned,
                                @Size(max=255) String note) {
}
