package com.zajabow.fintrack.repository;

import com.zajabow.fintrack.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserId(Long userId);
    List<Budget> findByUserIdAndIsActiveTrue(Long userId);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.startDate <= :date AND b.endDate >= :date AND b.isActive = true")
    List<Budget> findActiveBudgetsByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category.id = :categoryId AND b.startDate <= :date AND b.endDate >= :date AND b.isActive = true")
    Optional<Budget> findActiveBudgetByUserAndCategoryAndDate(@Param("userId") Long userId,
                                                              @Param("categoryId") Long categoryId,
                                                              @Param("date") LocalDate date);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category.id IS NULL AND b.startDate <= :date AND b.endDate >= :date AND b.isActive = true")
    Optional<Budget> findActiveOverallBudgetByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT b FROM Budget b WHERE b.endDate < :today AND b.isActive = true")
    List<Budget> findExpiredActiveBudgets(@Param("today") LocalDate today);
}