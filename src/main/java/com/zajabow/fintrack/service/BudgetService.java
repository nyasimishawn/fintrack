package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.request.BudgetRequest;
import com.zajabow.fintrack.dto.response.BudgetResponse;

import java.util.List;

public interface BudgetService {
    BudgetResponse createBudget(BudgetRequest budgetRequest);
    BudgetResponse getBudgetById(Long id);
    List<BudgetResponse> getUserBudgets();
    List<BudgetResponse> getActiveBudgets();
    BudgetResponse updateBudget(Long id, BudgetRequest budgetRequest);
    void deleteBudget(Long id);
    void checkBudgetAlerts();
    BudgetResponse recalculateBudgetProgress(Long budgetId);
}