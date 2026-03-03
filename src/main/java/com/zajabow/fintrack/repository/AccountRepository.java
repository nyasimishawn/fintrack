package com.zajabow.fintrack.repository;

import com.zajabow.fintrack.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByUserId(Long userId);

    @Query("SELECT a FROM Account a WHERE a.user.id = :userId AND a.id = :accountId")
    Optional<Account> findByUserIdAndId(@Param("userId") Long userId, @Param("accountId") Long accountId);

    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.transactions WHERE a.id = :id")
    Optional<Account> findByIdWithTransactions(@Param("id") Long id);

    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.user.id = :userId")
    Optional<BigDecimal> getTotalBalanceByUserId(@Param("userId") Long userId);
}