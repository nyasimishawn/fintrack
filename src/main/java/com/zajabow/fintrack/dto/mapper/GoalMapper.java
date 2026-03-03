package com.zajabow.fintrack.dto.mapper;

import com.zajabow.fintrack.dto.request.GoalRequest;
import com.zajabow.fintrack.dto.response.GoalResponse;
import com.zajabow.fintrack.entity.Goal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class GoalMapper {

    public Goal toEntity(GoalRequest goalRequest) {
        if (goalRequest == null) return null;

        Goal goal = new Goal();
        goal.setName(goalRequest.getName());
        goal.setDescription(goalRequest.getDescription());
        goal.setTargetAmount(goalRequest.getTargetAmount());
        goal.setTargetDate(goalRequest.getTargetDate());
        return goal;
    }

    public GoalResponse toResponse(Goal goal) {
        if (goal == null) return null;

        GoalResponse response = new GoalResponse();
        response.setId(goal.getId());
        response.setName(goal.getName());
        response.setDescription(goal.getDescription());
        response.setTargetAmount(goal.getTargetAmount());
        response.setCurrentAmount(goal.getCurrentAmount());
        response.setTargetDate(goal.getTargetDate());
        response.setStatus(goal.getStatus());
        response.setIsCompleted(goal.getIsCompleted());
        response.setCreatedAt(goal.getCreatedAt());
        response.setUpdatedAt(goal.getUpdatedAt());

        // Set related entity IDs
        if (goal.getUser() != null) {
            response.setUserId(goal.getUser().getId());
        }
        if (goal.getSavingsAccount() != null) {
            response.setSavingsAccountId(goal.getSavingsAccount().getId());
            response.setSavingsAccountName(goal.getSavingsAccount().getName());
        }

        // Calculate progress
        if (goal.getTargetAmount() != null && goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal percentage = goal.getCurrentAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(goal.getTargetAmount(), 2, BigDecimal.ROUND_HALF_UP);
            response.setProgressPercentage(percentage);
        } else {
            response.setProgressPercentage(BigDecimal.ZERO);
        }

        // Calculate days remaining
        if (goal.getTargetDate() != null) {
            long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), goal.getTargetDate());
            response.setDaysRemaining(Math.max(0, daysRemaining));
        }

        return response;
    }
}