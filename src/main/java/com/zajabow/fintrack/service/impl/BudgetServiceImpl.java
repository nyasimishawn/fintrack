package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.BudgetMapper;
import com.zajabow.fintrack.dto.request.BudgetRequest;
import com.zajabow.fintrack.dto.response.BudgetResponse;
import com.zajabow.fintrack.entity.Budget;
import com.zajabow.fintrack.entity.Category;
import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.exception.ResourceNotFoundException;
import com.zajabow.fintrack.exception.UnauthorizedAccessException;
import com.zajabow.fintrack.repository.BudgetRepository;
import com.zajabow.fintrack.repository.CategoryRepository;
import com.zajabow.fintrack.repository.TransactionRepository;
import com.zajabow.fintrack.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetMapper budgetMapper;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public BudgetResponse createBudget(BudgetRequest budgetRequest) {
        User user = userService.getAuthenticatedUser();

        Budget budget = budgetMapper.toEntity(budgetRequest);
        budget.setUser(user);

        if (budgetRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(budgetRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            budget.setCategory(category);
        }

        Budget savedBudget = budgetRepository.save(budget);
        return recalculateBudgetProgress(savedBudget.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetById(Long id) {
        User user = userService.getAuthenticatedUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        return budgetMapper.toResponse(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getUserBudgets() {
        User user = userService.getAuthenticatedUser();
        List<Budget> budgets = budgetRepository.findByUserId(user.getId());
        return budgets.stream()
                .map(budgetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getActiveBudgets() {
        User user = userService.getAuthenticatedUser();
        List<Budget> budgets = budgetRepository.findByUserIdAndIsActiveTrue(user.getId());
        return budgets.stream()
                .map(budgetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BudgetResponse updateBudget(Long id, BudgetRequest budgetRequest) {
        User user = userService.getAuthenticatedUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        budget.setName(budgetRequest.getName());
        budget.setDescription(budgetRequest.getDescription());
        budget.setAmount(budgetRequest.getAmount());
        budget.setStartDate(budgetRequest.getStartDate());
        budget.setEndDate(budgetRequest.getEndDate());
        budget.setAlertThreshold(budgetRequest.getAlertThreshold());

        if (budgetRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(budgetRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            budget.setCategory(category);
        } else {
            budget.setCategory(null);
        }

        Budget updatedBudget = budgetRepository.save(budget);
        return recalculateBudgetProgress(updatedBudget.getId());
    }

    @Override
    @Transactional
    public void deleteBudget(Long id) {
        User user = userService.getAuthenticatedUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        budgetRepository.delete(budget);
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkBudgetAlerts() {
        LocalDate today = LocalDate.now();
        List<Budget> expiredBudgets = budgetRepository.findExpiredActiveBudgets(today);

        for (Budget budget : expiredBudgets) {
            budget.setIsActive(false);
            budgetRepository.save(budget);
        }
    }

    @Override
    @Transactional
    public BudgetResponse recalculateBudgetProgress(Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        BigDecimal spentAmount = BigDecimal.ZERO;

        if (budget.getCategory() != null) {
            spentAmount = transactionRepository.getTotalExpensesByUserAndCategoryAndDateRange(
                    budget.getUser().getId(),
                    budget.getCategory().getId(),
                    budget.getStartDate(),
                    budget.getEndDate()
            );
        } else {
            spentAmount = transactionRepository.getTotalExpensesByUserAndDateRange(
                    budget.getUser().getId(),
                    budget.getStartDate(),
                    budget.getEndDate()
            );
        }

        budget.setSpentAmount(spentAmount != null ? spentAmount : BigDecimal.ZERO);
        Budget updatedBudget = budgetRepository.save(budget);

        return budgetMapper.toResponse(updatedBudget);
    }
}