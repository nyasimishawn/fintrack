package com.zajabow.fintrack.dto.mapper;

import com.zajabow.fintrack.dto.request.BudgetRequest;
import com.zajabow.fintrack.dto.response.BudgetResponse;
import com.zajabow.fintrack.entity.Budget;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BudgetMapper {

    public Budget toEntity(BudgetRequest budgetRequest) {
        if (budgetRequest == null) return null;

        Budget budget = new Budget();
        budget.setName(budgetRequest.getName());
        budget.setDescription(budgetRequest.getDescription());
        budget.setAmount(budgetRequest.getAmount());
        budget.setStartDate(budgetRequest.getStartDate());
        budget.setEndDate(budgetRequest.getEndDate());
        budget.setAlertThreshold(budgetRequest.getAlertThreshold());
        return budget;
    }

    public BudgetResponse toResponse(Budget budget) {
        if (budget == null) return null;

        BudgetResponse response = new BudgetResponse();
        response.setId(budget.getId());
        response.setName(budget.getName());
        response.setDescription(budget.getDescription());
        response.setAmount(budget.getAmount());
        response.setSpentAmount(budget.getSpentAmount());
        response.setStartDate(budget.getStartDate());
        response.setEndDate(budget.getEndDate());
        response.setIsActive(budget.getIsActive());
        response.setAlertThreshold(budget.getAlertThreshold());
        response.setCreatedAt(budget.getCreatedAt());
        response.setUpdatedAt(budget.getUpdatedAt());

        // Set related entity IDs
        if (budget.getUser() != null) {
            response.setUserId(budget.getUser().getId());
        }
        if (budget.getCategory() != null) {
            response.setCategoryId(budget.getCategory().getId());
            response.setCategoryName(budget.getCategory().getName());
        }

        // Calculate progress
        if (budget.getAmount() != null && budget.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal percentage = budget.getSpentAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(budget.getAmount(), 2, BigDecimal.ROUND_HALF_UP);
            response.setProgressPercentage(percentage);
            response.setIsOverBudget(percentage.compareTo(BigDecimal.valueOf(100)) > 0);
        } else {
            response.setProgressPercentage(BigDecimal.ZERO);
            response.setIsOverBudget(false);
        }

        return response;
    }
}