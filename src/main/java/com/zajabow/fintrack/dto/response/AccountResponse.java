package com.zajabow.fintrack.dto.response;

import com.zajabow.fintrack.entity.Account.AccountType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {
    private Long id;
    private String name;
    private AccountType type;
    private BigDecimal balance;
    private BigDecimal initialBalance;
    private String description;
    private String currency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long userId;
}