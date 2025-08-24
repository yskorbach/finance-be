package com.finance.finance_be.controller.dto;

import java.util.List;

public record BudgetPlanResponse(Long id,
                                 String yearMonth,
                                 boolean locked,
                                 List<BudgetItemResponse> items) {
}
