package com.finance.finance_be.service;

import com.finance.finance_be.controller.BudgetItemRepository;
import com.finance.finance_be.controller.BudgetPlanRepository;
import com.finance.finance_be.controller.dto.BudgetItemRequest;
import com.finance.finance_be.controller.dto.BudgetPlanUpsertRequest;
import com.finance.finance_be.model.BudgetItem;
import com.finance.finance_be.model.BudgetPlan;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;

@Service
public class BudgetService {

    private final BudgetPlanRepository planRepo;
    private final BudgetItemRepository itemRepo;

    public BudgetService(BudgetPlanRepository planRepo, BudgetItemRepository itemRepo) {
        this.planRepo = planRepo;
        this.itemRepo = itemRepo;
    }

    @Transactional
    public BudgetPlan upsertPlan(Long userId, BudgetPlanUpsertRequest req) {
        BudgetPlan plan = planRepo.findByUserIdAndYearMonth(userId, req.yearMonth())
                .orElseGet(() -> {
                    BudgetPlan p = new BudgetPlan();
                    p.setUserId(userId);
                    p.setYearMonth(req.yearMonth());
                    return p;
                });

        if (plan.isLocked()) {
            throw new IllegalStateException("Plan dla " + req.yearMonth() + " jest zablokowany.");
        }

        plan.getItems().clear();
        for (BudgetItemRequest it : req.items()) {
            BudgetItem item = new BudgetItem();
            item.setPlan(plan);
            item.setCategory(it.category());
            item.setAmountPlanned(it.amountPlanned().setScale(2));
            item.setNote(it.note());
            plan.getItems().add(item);
        }
        return planRepo.save(plan);
    }

    @Transactional(readOnly = true)
    public BudgetPlan getPlan(Long userId, String yearMonth) {
        return planRepo.findByUserIdAndYearMonth(userId, yearMonth)
                .orElseThrow(() -> new EntityNotFoundException("Brak planu dla " + yearMonth));
    }

    @Transactional
    public BudgetPlan lockPlan(Long userId, String yearMonth) {
        BudgetPlan plan = getPlan(userId, yearMonth);
        plan.setLocked(true);
        return planRepo.save(plan);
    }

    @Transactional
    public BudgetPlan copyFromPreviousMonth(Long userId, String yearMonth, String fromYearMonth) {
        Optional<BudgetPlan> existing = planRepo.findByUserIdAndYearMonth(userId, yearMonth);
        if (existing.isPresent()) return existing.get();

        BudgetPlan source = getPlan(userId, fromYearMonth);
        BudgetPlan target = new BudgetPlan();
        target.setUserId(userId);
        target.setYearMonth(yearMonth);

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

    @Transactional(readOnly = true)
    public List<BudgetPlan> listPlans(Long userId) {
        return planRepo.findAllByUserIdOrderByYearMonthDesc(userId);
    }

    @Transactional
    public void deletePlan(Long userId, String yearMonth) {
        BudgetPlan plan = getPlan(userId, yearMonth);
        if (plan.isLocked()) throw new IllegalStateException("Nie można usunąć zablokowanego planu.");
        planRepo.delete(plan);
    }

    @Transactional
    public BudgetPlan upsertSingleItem(Long userId, String yearMonth, BudgetItemRequest itemReq) {
        BudgetPlan plan = planRepo.findByUserIdAndYearMonth(userId, yearMonth)
                .orElseThrow(() -> new EntityNotFoundException("Brak planu dla " + yearMonth));

        if (plan.isLocked()) throw new IllegalStateException("Plan zablokowany.");

        // znajdź istniejący dla kategorii lub dodaj
        BudgetItem existing = plan.getItems().stream()
                .filter(i -> i.getCategory() == itemReq.category())
                .findFirst().orElse(null);

        if (existing == null) {
            existing = new BudgetItem();
            existing.setPlan(plan);
            existing.setCategory(itemReq.category());
            plan.getItems().add(existing);
        }
        existing.setAmountPlanned(itemReq.amountPlanned().setScale(2));
        existing.setNote(itemReq.note());

        return planRepo.save(plan);
    }

    @Transactional(readOnly = true)
    public BigDecimal totalPlanned(Long userId, String yearMonth) {
        BudgetPlan plan = getPlan(userId, yearMonth);
        return plan.getItems().stream()
                .map(BudgetItem::getAmountPlanned)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
