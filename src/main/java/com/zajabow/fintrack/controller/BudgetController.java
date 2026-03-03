package com.zajabow.fintrack.controller;

import com.zajabow.fintrack.dto.request.BudgetRequest;
import com.zajabow.fintrack.dto.response.ApiResponse;
import com.zajabow.fintrack.dto.response.BudgetResponse;
import com.zajabow.fintrack.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<ApiResponse> createBudget(@Valid @RequestBody BudgetRequest budgetRequest) {
        BudgetResponse budget = budgetService.createBudget(budgetRequest);
        return ResponseEntity.ok(ApiResponse.success("Budget created successfully", budget));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getUserBudgets() {
        List<BudgetResponse> budgets = budgetService.getUserBudgets();
        return ResponseEntity.ok(ApiResponse.success("Budgets retrieved successfully", budgets));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveBudgets() {
        List<BudgetResponse> budgets = budgetService.getActiveBudgets();
        return ResponseEntity.ok(ApiResponse.success("Active budgets retrieved successfully", budgets));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getBudgetById(@PathVariable Long id) {
        BudgetResponse budget = budgetService.getBudgetById(id);
        return ResponseEntity.ok(ApiResponse.success("Budget retrieved successfully", budget));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest budgetRequest) {
        BudgetResponse updatedBudget = budgetService.updateBudget(id, budgetRequest);
        return ResponseEntity.ok(ApiResponse.success("Budget updated successfully", updatedBudget));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        return ResponseEntity.ok(ApiResponse.success("Budget deleted successfully"));
    }

    @PostMapping("/{id}/recalculate")
    public ResponseEntity<ApiResponse> recalculateBudgetProgress(@PathVariable Long id) {
        BudgetResponse budget = budgetService.recalculateBudgetProgress(id);
        return ResponseEntity.ok(ApiResponse.success("Budget progress recalculated successfully", budget));
    }

    @PostMapping("/check-alerts")
    public ResponseEntity<ApiResponse> checkBudgetAlerts() {
        budgetService.checkBudgetAlerts();
        return ResponseEntity.ok(ApiResponse.success("Budget alerts checked successfully"));
    }
}