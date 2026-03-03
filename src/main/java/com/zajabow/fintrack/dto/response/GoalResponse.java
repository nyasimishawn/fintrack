package com.zajabow.fintrack.dto.response;

import com.zajabow.fintrack.entity.Goal.GoalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoalResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private LocalDate targetDate;
    private GoalStatus status;
    private Boolean isCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Progress calculation
    private BigDecimal progressPercentage;
    private Long daysRemaining;

    // Related entities
    private Long userId;
    private Long savingsAccountId;
    private String savingsAccountName;
}