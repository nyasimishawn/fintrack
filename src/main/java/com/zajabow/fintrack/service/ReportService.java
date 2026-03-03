package com.zajabow.fintrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface ReportService {
    Map<String, Object> getMonthlySummary(int year, int month);
    Map<String, Object> getCategoryBreakdown(LocalDate startDate, LocalDate endDate);
    Map<String, Object> getIncomeVsExpense(LocalDate startDate, LocalDate endDate);
    Map<String, Object> getAccountBalances();
    Map<String, Object> getBudgetProgressReport();
    Map<String, Object> getGoalProgressReport();
}