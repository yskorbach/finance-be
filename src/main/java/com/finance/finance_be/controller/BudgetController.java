package com.finance.finance_be.controller;

import com.finance.finance_be.controller.dto.BudgetItemRequest;
import com.finance.finance_be.controller.dto.BudgetPlanResponse;
import com.finance.finance_be.controller.dto.BudgetPlanUpsertRequest;
import com.finance.finance_be.model.BudgetPlan;
import com.finance.finance_be.service.BudgetService;
import com.finance.finance_be.utils.BudgetMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService service;
    public BudgetController(BudgetService service){ this.service = service; }

    private Long userId(Principal principal) {
        // zaadaptuj do swojego JWT/principal
        return Long.valueOf(principal.getName()); // np. name == userId
    }

    @GetMapping
    public List<BudgetPlanResponse> list(Principal principal){
        Long uid = userId(principal);
        return service.listPlans(uid).stream().map(BudgetMapper::toResponse).toList();
    }

    @GetMapping("/{yearMonth}")
    public BudgetPlanResponse get(@PathVariable String yearMonth, Principal principal){
        return BudgetMapper.toResponse(service.getPlan(userId(principal), yearMonth));
    }

    @PostMapping
    public ResponseEntity<BudgetPlanResponse> upsert(@Valid @RequestBody BudgetPlanUpsertRequest req, Principal principal){
        BudgetPlan saved = service.upsertPlan(userId(principal), req);
        return ResponseEntity.ok(BudgetMapper.toResponse(saved));
    }

    @PostMapping("/{yearMonth}/lock")
    public BudgetPlanResponse lock(@PathVariable String yearMonth, Principal principal){
        return BudgetMapper.toResponse(service.lockPlan(userId(principal), yearMonth));
    }

    @PostMapping("/{yearMonth}/copy-from/{fromYearMonth}")
    public BudgetPlanResponse copy(@PathVariable String yearMonth, @PathVariable String fromYearMonth, Principal principal){
        return BudgetMapper.toResponse(service.copyFromPreviousMonth(userId(principal), yearMonth, fromYearMonth));
    }

    @DeleteMapping("/{yearMonth}")
    public ResponseEntity<Void> delete(@PathVariable String yearMonth, Principal principal){
        service.deletePlan(userId(principal), yearMonth);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{yearMonth}/items")
    public BudgetPlanResponse upsertItem(@PathVariable String yearMonth,
                                         @Valid @RequestBody BudgetItemRequest item,
                                         Principal principal){
        return BudgetMapper.toResponse(service.upsertSingleItem(userId(principal), yearMonth, item));
    }

    @GetMapping("/{yearMonth}/total")
    public String total(@PathVariable String yearMonth, Principal principal){
        return service.totalPlanned(userId(principal), yearMonth).toPlainString();
    }
}
