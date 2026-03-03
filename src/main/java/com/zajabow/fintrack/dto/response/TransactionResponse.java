package com.zajabow.fintrack.dto.response;

import com.zajabow.fintrack.entity.Transaction.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private String description;
    private BigDecimal amount;
    private TransactionType type;
    private LocalDate transactionDate;
    private String notes;
    private String attachmentUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Related entities (IDs or simplified objects)
    private Long accountId;
    private String accountName;
    private Long categoryId;
    private String categoryName;
    private Long toAccountId;
    private String toAccountName;
    private Long userId;
}