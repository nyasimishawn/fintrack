package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.GoalMapper;
import com.zajabow.fintrack.dto.request.GoalRequest;
import com.zajabow.fintrack.dto.response.GoalResponse;
import com.zajabow.fintrack.entity.Goal;
import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.exception.ResourceNotFoundException;
import com.zajabow.fintrack.exception.UnauthorizedAccessException;
import com.zajabow.fintrack.repository.GoalRepository;
import com.zajabow.fintrack.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalServiceImpl implements GoalService {

    private final GoalRepository goalRepository;
    private final GoalMapper goalMapper;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public GoalResponse createGoal(GoalRequest goalRequest) {
        User user = userService.getAuthenticatedUser();

        Goal goal = goalMapper.toEntity(goalRequest);
        goal.setUser(user);

        Goal savedGoal = goalRepository.save(goal);
        return goalMapper.toResponse(savedGoal);
    }

    @Override
    @Transactional(readOnly = true)
    public GoalResponse getGoalById(Long id) {
        User user = userService.getAuthenticatedUser();
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        return goalMapper.toResponse(goal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoalResponse> getUserGoals() {
        User user = userService.getAuthenticatedUser();
        List<Goal> goals = goalRepository.findByUserId(user.getId());
        return goals.stream()
                .map(goalMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoalResponse> getActiveGoals() {
        User user = userService.getAuthenticatedUser();
        List<Goal> goals = goalRepository.findByUserIdAndIsCompletedFalse(user.getId());
        return goals.stream()
                .map(goalMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GoalResponse updateGoal(Long id, GoalRequest goalRequest) {
        User user = userService.getAuthenticatedUser();
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        goal.setName(goalRequest.getName());
        goal.setDescription(goalRequest.getDescription());
        goal.setTargetAmount(goalRequest.getTargetAmount());
        goal.setTargetDate(goalRequest.getTargetDate());

        Goal updatedGoal = goalRepository.save(goal);
        return goalMapper.toResponse(updatedGoal);
    }

    @Override
    @Transactional
    public void deleteGoal(Long id) {
        User user = userService.getAuthenticatedUser();
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        goalRepository.delete(goal);
    }

    @Override
    @Transactional
    public GoalResponse updateGoalProgress(Long goalId, BigDecimal amount) {
        User user = userService.getAuthenticatedUser();
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        BigDecimal newAmount = goal.getCurrentAmount().add(amount);
        goal.setCurrentAmount(newAmount);

        // Check if goal is completed
        if (newAmount.compareTo(goal.getTargetAmount()) >= 0) {
            goal.setIsCompleted(true);
        }

        Goal updatedGoal = goalRepository.save(goal);
        return goalMapper.toResponse(updatedGoal);
    }

    @Override
    @Transactional
    public void checkGoalCompletion() {
        List<Goal> activeGoals = goalRepository.findByUserIdAndIsCompletedFalse(userService.getAuthenticatedUser().getId());

        for (Goal goal : activeGoals) {
            if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
                goal.setIsCompleted(true);
                goalRepository.save(goal);
            }
        }
    }
}