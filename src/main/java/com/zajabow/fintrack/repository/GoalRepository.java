package com.zajabow.fintrack.repository;

import com.zajabow.fintrack.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByUserId(Long userId);
    List<Goal> findByUserIdAndIsCompletedFalse(Long userId);
    List<Goal> findByUserIdAndIsCompletedTrue(Long userId);

    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId AND g.targetDate <= CURRENT_DATE AND g.isCompleted = false")
    List<Goal> findOverdueGoalsByUser(@Param("userId") Long userId);

    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId AND g.targetDate BETWEEN CURRENT_DATE AND :futureDate AND g.isCompleted = false")
    List<Goal> findUpcomingGoalsByUser(@Param("userId") Long userId, @Param("futureDate") java.time.LocalDate futureDate);
}