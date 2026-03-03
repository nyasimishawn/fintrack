package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.AccountMapper;
import com.zajabow.fintrack.dto.response.AccountResponse;
import com.zajabow.fintrack.entity.Budget;
import com.zajabow.fintrack.entity.Goal;
import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.repository.AccountRepository;
import com.zajabow.fintrack.repository.BudgetRepository;
import com.zajabow.fintrack.repository.GoalRepository;
import com.zajabow.fintrack.repository.TransactionRepository;
import com.zajabow.fintrack.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final BudgetRepository budgetRepository;
    private final GoalRepository goalRepository;
    private final AccountMapper accountMapper;
    private final UserServiceImpl userService;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getMonthlySummary(int year, int month) {
        User user = userService.getAuthenticatedUser();
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        BigDecimal totalIncome = transactionRepository.getTotalIncomeByUserAndDateRange(user.getId(), startDate, endDate);
        BigDecimal totalExpenses = transactionRepository.getTotalExpensesByUserAndDateRange(user.getId(), startDate, endDate);
        BigDecimal netSavings = totalIncome.subtract(totalExpenses);

        Map<String, Object> summary = new HashMap<>();
        summary.put("year", year);
        summary.put("month", month);
        summary.put("totalIncome", totalIncome != null ? totalIncome : BigDecimal.ZERO);
        summary.put("totalExpenses", totalExpenses != null ? totalExpenses : BigDecimal.ZERO);
        summary.put("netSavings", netSavings != null ? netSavings : BigDecimal.ZERO);

        if (totalIncome != null && totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal savingsRate = netSavings.divide(totalIncome, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            summary.put("savingsRate", savingsRate);
        } else {
            summary.put("savingsRate", BigDecimal.ZERO);
        }

        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCategoryBreakdown(LocalDate startDate, LocalDate endDate) {
        User user = userService.getAuthenticatedUser();

        // This would need a more complex query - returning basic structure for now
        Map<String, Object> breakdown = new HashMap<>();
        breakdown.put("startDate", startDate);
        breakdown.put("endDate", endDate);
        breakdown.put("message", "Category breakdown report - implementation needed");

        return breakdown;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getIncomeVsExpense(LocalDate startDate, LocalDate endDate) {
        User user = userService.getAuthenticatedUser();

        BigDecimal totalIncome = transactionRepository.getTotalIncomeByUserAndDateRange(user.getId(), startDate, endDate);
        BigDecimal totalExpenses = transactionRepository.getTotalExpensesByUserAndDateRange(user.getId(), startDate, endDate);

        Map<String, Object> comparison = new HashMap<>();
        comparison.put("startDate", startDate);
        comparison.put("endDate", endDate);
        comparison.put("totalIncome", totalIncome != null ? totalIncome : BigDecimal.ZERO);
        comparison.put("totalExpenses", totalExpenses != null ? totalExpenses : BigDecimal.ZERO);
        comparison.put("difference", totalIncome != null && totalExpenses != null ?
                totalIncome.subtract(totalExpenses) : BigDecimal.ZERO);

        return comparison;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAccountBalances() {
        User user = userService.getAuthenticatedUser();
        BigDecimal totalBalance = accountRepository.getTotalBalanceByUserId(user.getId())
                .orElse(BigDecimal.ZERO);

        List<AccountResponse> accounts = accountRepository.findByUserId(user.getId()).stream()
                .map(accountMapper::toResponse)
                .collect(Collectors.toList());

        Map<String, Object> balances = new HashMap<>();
        balances.put("totalBalance", totalBalance);
        balances.put("accounts", accounts);

        return balances;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getBudgetProgressReport() {
        User user = userService.getAuthenticatedUser();
        List<Budget> activeBudgets = budgetRepository.findByUserIdAndIsActiveTrue(user.getId());

        Map<String, Object> report = new HashMap<>();
        report.put("activeBudgets", activeBudgets.size());
        report.put("budgets", activeBudgets);

        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getGoalProgressReport() {
        User user = userService.getAuthenticatedUser();
        List<Goal> activeGoals = goalRepository.findByUserIdAndIsCompletedFalse(user.getId());

        Map<String, Object> report = new HashMap<>();
        report.put("activeGoals", activeGoals.size());
        report.put("goals", activeGoals);

        return report;
    }
}