package com.zajabow.fintrack.dto.response;

import com.zajabow.fintrack.entity.Category.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
    private TransactionType transactionType;
    private Boolean isSystem;
    private LocalDateTime createdAt;
    private Long userId;
}