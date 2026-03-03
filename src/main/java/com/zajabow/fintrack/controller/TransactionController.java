package com.zajabow.fintrack.controller;

import com.zajabow.fintrack.dto.request.TransactionRequest;
import com.zajabow.fintrack.dto.response.ApiResponse;
import com.zajabow.fintrack.dto.response.TransactionResponse;
import com.zajabow.fintrack.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<ApiResponse> createTransaction(@Valid @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transaction = transactionService.createTransaction(transactionRequest);
        return ResponseEntity.ok(ApiResponse.success("Transaction created successfully", transaction));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getUserTransactions() {
        List<TransactionResponse> transactions = transactionService.getUserTransactions();
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", transactions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTransactionById(@PathVariable Long id) {
        TransactionResponse transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success("Transaction retrieved successfully", transaction));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse> getAccountTransactions(@PathVariable Long accountId) {
        List<TransactionResponse> transactions = transactionService.getAccountTransactions(accountId);
        return ResponseEntity.ok(ApiResponse.success("Account transactions retrieved successfully", transactions));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<TransactionResponse> transactions = transactionService.getTransactionsByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", transactions));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse updatedTransaction = transactionService.updateTransaction(id, transactionRequest);
        return ResponseEntity.ok(ApiResponse.success("Transaction updated successfully", updatedTransaction));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.ok(ApiResponse.success("Transaction deleted successfully"));
    }
}