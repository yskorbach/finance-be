package com.finance.finance_be.repository;

import com.finance.finance_be.model.BudgetPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetPlanRepository extends JpaRepository<BudgetPlan, Long> {
    Optional<BudgetPlan> findByUserIdAndYearMonth(Long userId, String yearMonth);
    List<BudgetPlan> findAllByUserIdOrderByYearMonthDesc(Long userId);
}
