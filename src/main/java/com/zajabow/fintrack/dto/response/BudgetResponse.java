package com.zajabow.fintrack.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal amount;
    private BigDecimal spentAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isActive;
    private Integer alertThreshold;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Progress calculation
    private BigDecimal progressPercentage;
    private Boolean isOverBudget;

    // Related entities
    private Long userId;
    private Long categoryId;
    private String categoryName;
}