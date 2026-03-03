package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.request.TransactionRequest;
import com.zajabow.fintrack.dto.response.TransactionResponse;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {
    TransactionResponse createTransaction(TransactionRequest transactionRequest);
    TransactionResponse getTransactionById(Long id);
    List<TransactionResponse> getUserTransactions();
    List<TransactionResponse> getAccountTransactions(Long accountId);
    List<TransactionResponse> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate);
    TransactionResponse updateTransaction(Long id, TransactionRequest transactionRequest);
    void deleteTransaction(Long id);
}