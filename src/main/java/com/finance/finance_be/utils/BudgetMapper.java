package com.finance.finance_be.utils;


import com.finance.finance_be.controller.dto.BudgetItemResponse;
import com.finance.finance_be.controller.dto.BudgetPlanResponse;
import com.finance.finance_be.model.BudgetPlan;

import java.util.stream.Collectors;

public class BudgetMapper {
    public static BudgetPlanResponse toResponse(BudgetPlan plan){
        return new BudgetPlanResponse(
                plan.getId(),
                plan.getYearMonth(),
                plan.isLocked(),
                plan.getItems().stream().map(i ->
                        new BudgetItemResponse(i.getId(), i.getCategory(), i.getAmountPlanned(), i.getNote())
                ).collect(Collectors.toList())
        );
    }
}