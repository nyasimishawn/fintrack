package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.request.GoalRequest;
import com.zajabow.fintrack.dto.response.GoalResponse;

import java.math.BigDecimal;
import java.util.List;

public interface GoalService {
    GoalResponse createGoal(GoalRequest goalRequest);
    GoalResponse getGoalById(Long id);
    List<GoalResponse> getUserGoals();
    List<GoalResponse> getActiveGoals();
    GoalResponse updateGoal(Long id, GoalRequest goalRequest);
    void deleteGoal(Long id);
    GoalResponse updateGoalProgress(Long goalId, BigDecimal amount);
    void checkGoalCompletion();
}