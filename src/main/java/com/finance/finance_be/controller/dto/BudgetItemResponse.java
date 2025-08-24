package com.finance.finance_be.controller.dto;

import com.finance.finance_be.model.BudgetCategory;

import java.math.BigDecimal;

public record BudgetItemResponse(Long id,
                                 BudgetCategory category,
                                 BigDecimal amountPlanned,
                                 String note) {
}
