package com.zajabow.fintrack.controller;

import com.zajabow.fintrack.dto.response.ApiResponse;
import com.zajabow.fintrack.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/monthly-summary")
    public ResponseEntity<ApiResponse> getMonthlySummary(
            @RequestParam int year,
            @RequestParam int month) {
        var summary = reportService.getMonthlySummary(year, month);
        return ResponseEntity.ok(ApiResponse.success("Monthly summary retrieved successfully", summary));
    }

    @GetMapping("/category-breakdown")
    public ResponseEntity<ApiResponse> getCategoryBreakdown(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        var breakdown = reportService.getCategoryBreakdown(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Category breakdown retrieved successfully", breakdown));
    }

    @GetMapping("/income-vs-expense")
    public ResponseEntity<ApiResponse> getIncomeVsExpense(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        var comparison = reportService.getIncomeVsExpense(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Income vs expense report retrieved successfully", comparison));
    }

    @GetMapping("/account-balances")
    public ResponseEntity<ApiResponse> getAccountBalances() {
        var balances = reportService.getAccountBalances();
        return ResponseEntity.ok(ApiResponse.success("Account balances retrieved successfully", balances));
    }

    @GetMapping("/budget-progress")
    public ResponseEntity<ApiResponse> getBudgetProgressReport() {
        var report = reportService.getBudgetProgressReport();
        return ResponseEntity.ok(ApiResponse.success("Budget progress report retrieved successfully", report));
    }

    @GetMapping("/goal-progress")
    public ResponseEntity<ApiResponse> getGoalProgressReport() {
        var report = reportService.getGoalProgressReport();
        return ResponseEntity.ok(ApiResponse.success("Goal progress report retrieved successfully", report));
    }
}