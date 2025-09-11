package com.finance.finance_be.controller;

import com.finance.finance_be.auth.UserPrincipal;
import com.finance.finance_be.controller.dto.BudgetItemRequest;
import com.finance.finance_be.controller.dto.BudgetPlanResponse;
import com.finance.finance_be.controller.dto.BudgetPlanUpsertRequest;
import com.finance.finance_be.model.BudgetPlan;
import com.finance.finance_be.service.BudgetService;
import com.finance.finance_be.utils.BudgetMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Budgets", description = "Operations for managing user budget plans")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService service;
    public BudgetController(BudgetService service){ this.service = service; }

    private Long uid(UserPrincipal principal) {
        return principal.getId();
    }

    @Operation(summary = "Get all budget plans", description = "Returns a list of all budget plans for the current user")
    @ApiResponse(responseCode = "200", description = "List of budget plans")
    @GetMapping
    public List<BudgetPlanResponse> list(@AuthenticationPrincipal UserPrincipal me) {
        return service.listPlans(uid(me)).stream()
                .map(BudgetMapper::toResponse)
                .toList();
    }

    @Operation(summary = "Get a budget plan", description = "Returns a single budget plan for a given year and month")
    @ApiResponse(responseCode = "200", description = "Budget plan found")
    @GetMapping("/{yearMonth}")
    public BudgetPlanResponse get(
            @AuthenticationPrincipal UserPrincipal me,
            @PathVariable @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String yearMonth) {
        return BudgetMapper.toResponse(service.getPlan(uid(me), yearMonth));
    }

    @Operation(summary = "Create or update a budget plan", description = "Creates a new budget plan or updates an existing one for the current user")
    @ApiResponse(responseCode = "200", description = "Budget plan saved")
    @PostMapping
    public ResponseEntity<BudgetPlanResponse> upsert(
            @AuthenticationPrincipal UserPrincipal me,
            @Valid @RequestBody BudgetPlanUpsertRequest req) {
        BudgetPlan saved = service.upsertPlan(uid(me), req);
        return ResponseEntity.ok(BudgetMapper.toResponse(saved));
    }

    @Operation(summary = "Lock a budget plan", description = "Locks a budget plan so it cannot be modified")
    @ApiResponse(responseCode = "200", description = "Budget plan locked")
    @PostMapping("/{yearMonth}/lock")
    public BudgetPlanResponse lock(
            @AuthenticationPrincipal UserPrincipal me,
            @PathVariable @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String yearMonth) {
        return BudgetMapper.toResponse(service.lockPlan(uid(me), yearMonth));
    }

    @Operation(summary = "Copy budget plan", description = "Copies items from another month into the specified budget plan")
    @ApiResponse(responseCode = "200", description = "Budget plan copied")
    @PostMapping("/{yearMonth}/copy-from/{fromYearMonth}")
    public BudgetPlanResponse copy(
            @AuthenticationPrincipal UserPrincipal me,
            @PathVariable @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String yearMonth,
            @PathVariable("fromYearMonth") @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String fromYearMonth) {
        return BudgetMapper.toResponse(service.copyFromPreviousMonth(uid(me), yearMonth, fromYearMonth));
    }

    @Operation(summary = "Delete a budget plan", description = "Deletes the budget plan for the specified year and month")
    @ApiResponse(responseCode = "204", description = "Budget plan deleted")
    @DeleteMapping("/{yearMonth}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal me,
            @PathVariable @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String yearMonth) {
        service.deletePlan(uid(me), yearMonth);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add or update an item", description = "Adds a new item or updates an existing item in the budget plan")
    @ApiResponse(responseCode = "200", description = "Budget plan with updated item")
    @PostMapping(path = "/{yearMonth}/items")
    public BudgetPlanResponse upsertItem(
            @AuthenticationPrincipal UserPrincipal me,
            @PathVariable @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String yearMonth,
            @Valid @RequestBody BudgetItemRequest item) {
        return BudgetMapper.toResponse(service.upsertSingleItem(uid(me), yearMonth, item));
    }

}
