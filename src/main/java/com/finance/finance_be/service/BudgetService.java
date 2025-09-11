package com.finance.finance_be.service;

import com.finance.finance_be.repository.BudgetPlanRepository;
import com.finance.finance_be.controller.dto.BudgetItemRequest;
import com.finance.finance_be.controller.dto.BudgetPlanUpsertRequest;
import com.finance.finance_be.model.BudgetItem;
import com.finance.finance_be.model.BudgetPlan;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.*;
@Service
public class BudgetService {

    private static final RoundingMode ROUND = RoundingMode.HALF_UP;

    private final BudgetPlanRepository planRepo;

    public BudgetService(BudgetPlanRepository planRepo) {
        this.planRepo = planRepo;
    }

    public BudgetPlan upsertPlan(Long userId, BudgetPlanUpsertRequest req) {
        BudgetPlan plan = planRepo.findByUserIdAndYearMonth(userId, req.yearMonth())
                .orElseGet(() -> {
                    BudgetPlan p = new BudgetPlan();
                    p.setUserId(userId);
                    p.setYearMonth(req.yearMonth());
                    return p;
                });

        assertNotLocked(plan, "Plan for %s is locked.".formatted(req.yearMonth()));

        plan.getItems().clear();
        for (BudgetItemRequest it : req.items()) {
            BudgetItem item = new BudgetItem();
            item.setPlan(plan);
            item.setCategory(it.category());
            item.setAmountPlanned(it.amountPlanned().setScale(2, ROUND));
            item.setNote(it.note());
            plan.getItems().add(item);
        }
        return planRepo.save(plan);
    }

    public BudgetPlan getPlan(Long userId, String yearMonth) {
        return planRepo.findByUserIdAndYearMonth(userId, yearMonth)
                .orElseThrow(() -> new EntityNotFoundException("Budget plan not found for " + yearMonth));
    }


    public BudgetPlan lockPlan(Long userId, String yearMonth) {
        BudgetPlan plan = getPlan(userId, yearMonth);
        plan.setLocked(true);
        return planRepo.save(plan);
    }

    public BudgetPlan copyFromPreviousMonth(Long userId, String yearMonth, String fromYearMonth) {
        var existing = planRepo.findByUserIdAndYearMonth(userId, yearMonth);
        if (existing.isPresent()) return existing.get();

        BudgetPlan source = getPlan(userId, fromYearMonth);
        BudgetPlan target = new BudgetPlan();
        target.setUserId(userId);
        target.setYearMonth(yearMonth);

        assertNotLocked(target, "Target plan %s is locked.".formatted(yearMonth));

        source.getItems().forEach(si -> {
            BudgetItem ti = new BudgetItem();
            ti.setPlan(target);
            ti.setCategory(si.getCategory());
            ti.setAmountPlanned(si.getAmountPlanned());
            ti.setNote(si.getNote());
            target.getItems().add(ti);
        });

        return planRepo.save(target);
    }

    public List<BudgetPlan> listPlans(Long userId) {
        return planRepo.findAllByUserIdOrderByYearMonthDesc(userId);
    }

    public void deletePlan(Long userId, String yearMonth) {
        BudgetPlan plan = getPlan(userId, yearMonth);
        assertNotLocked(plan, "Cannot delete a locked plan.");
        planRepo.delete(plan);
    }

    public BudgetPlan upsertSingleItem(Long userId, String yearMonth, BudgetItemRequest itemReq) {
        BudgetPlan plan = planRepo.findByUserIdAndYearMonth(userId, yearMonth)
                .orElseThrow(() ->new EntityNotFoundException("Budget plan not found for " + yearMonth));

        assertNotLocked(plan, "Plan %s is locked.".formatted(yearMonth));

        BudgetItem existing = plan.getItems().stream()
                .filter(i -> i.getCategory() == itemReq.category())
                .findFirst().orElse(null);

        if (existing == null) {
            existing = new BudgetItem();
            existing.setPlan(plan);
            existing.setCategory(itemReq.category());
            plan.getItems().add(existing);
        }
        existing.setAmountPlanned(itemReq.amountPlanned().setScale(2, ROUND));
        existing.setNote(itemReq.note());

        return planRepo.save(plan);
    }

    private static void assertNotLocked(BudgetPlan plan, String message) {
        if (plan.isLocked()) {
            throw new IllegalStateException(message);
        }
    }
}
