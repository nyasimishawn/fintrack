package com.zajabow.fintrack.controller;

import com.zajabow.fintrack.dto.request.GoalRequest;
import com.zajabow.fintrack.dto.response.ApiResponse;
import com.zajabow.fintrack.dto.response.GoalResponse;
import com.zajabow.fintrack.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @PostMapping
    public ResponseEntity<ApiResponse> createGoal(@Valid @RequestBody GoalRequest goalRequest) {
        GoalResponse goal = goalService.createGoal(goalRequest);
        return ResponseEntity.ok(ApiResponse.success("Goal created successfully", goal));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getUserGoals() {
        List<GoalResponse> goals = goalService.getUserGoals();
        return ResponseEntity.ok(ApiResponse.success("Goals retrieved successfully", goals));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveGoals() {
        List<GoalResponse> goals = goalService.getActiveGoals();
        return ResponseEntity.ok(ApiResponse.success("Active goals retrieved successfully", goals));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getGoalById(@PathVariable Long id) {
        GoalResponse goal = goalService.getGoalById(id);
        return ResponseEntity.ok(ApiResponse.success("Goal retrieved successfully", goal));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateGoal(
            @PathVariable Long id,
            @Valid @RequestBody GoalRequest goalRequest) {
        GoalResponse updatedGoal = goalService.updateGoal(id, goalRequest);
        return ResponseEntity.ok(ApiResponse.success("Goal updated successfully", updatedGoal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return ResponseEntity.ok(ApiResponse.success("Goal deleted successfully"));
    }

    @PostMapping("/{id}/update-progress")
    public ResponseEntity<ApiResponse> updateGoalProgress(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        GoalResponse goal = goalService.updateGoalProgress(id, amount);
        return ResponseEntity.ok(ApiResponse.success("Goal progress updated successfully", goal));
    }

    @PostMapping("/check-completion")
    public ResponseEntity<ApiResponse> checkGoalCompletion() {
        goalService.checkGoalCompletion();
        return ResponseEntity.ok(ApiResponse.success("Goal completion checked successfully"));
    }
}