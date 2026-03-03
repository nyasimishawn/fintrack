package com.zajabow.fintrack.repository;

import com.zajabow.fintrack.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserIdIsNull();
    List<Category> findByUserId(Long userId);
    List<Category> findByTransactionType(Category.TransactionType transactionType);

    @Query("SELECT c FROM Category c WHERE c.user.id IS NULL OR c.user.id = :userId")
    List<Category> findAvailableCategoriesForUser(@Param("userId") Long userId);

    @Query("SELECT c FROM Category c WHERE (c.user.id IS NULL OR c.user.id = :userId) AND c.transactionType = :transactionType")
    List<Category> findAvailableCategoriesByTypeForUser(@Param("userId") Long userId,
                                                        @Param("transactionType") Category.TransactionType transactionType);

    Boolean existsByNameAndUserId(String name, Long userId);
}