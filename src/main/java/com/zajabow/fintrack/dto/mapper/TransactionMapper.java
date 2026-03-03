package com.zajabow.fintrack.dto.mapper;

import com.zajabow.fintrack.dto.request.TransactionRequest;
import com.zajabow.fintrack.dto.response.TransactionResponse;
import com.zajabow.fintrack.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public Transaction toEntity(TransactionRequest transactionRequest) {
        if (transactionRequest == null) return null;

        Transaction transaction = new Transaction();
        transaction.setDescription(transactionRequest.getDescription());
        transaction.setAmount(transactionRequest.getAmount());
        transaction.setType(transactionRequest.getType());
        transaction.setTransactionDate(transactionRequest.getTransactionDate());
        transaction.setNotes(transactionRequest.getNotes());
        // Other fields will be set by the service

        return transaction;
    }

    public TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) return null;

        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setDescription(transaction.getDescription());
        response.setAmount(transaction.getAmount());
        response.setType(transaction.getType());
        response.setTransactionDate(transaction.getTransactionDate());
        response.setNotes(transaction.getNotes());
        response.setAttachmentUrl(transaction.getAttachmentUrl());
        response.setCreatedAt(transaction.getCreatedAt());
        response.setUpdatedAt(transaction.getUpdatedAt());

        // Set related entity IDs
        if (transaction.getAccount() != null) {
            response.setAccountId(transaction.getAccount().getId());
            response.setAccountName(transaction.getAccount().getName());
        }
        if (transaction.getCategory() != null) {
            response.setCategoryId(transaction.getCategory().getId());
            response.setCategoryName(transaction.getCategory().getName());
        }
        if (transaction.getToAccount() != null) {
            response.setToAccountId(transaction.getToAccount().getId());
            response.setToAccountName(transaction.getToAccount().getName());
        }
        if (transaction.getUser() != null) {
            response.setUserId(transaction.getUser().getId());
        }

        return response;
    }
}