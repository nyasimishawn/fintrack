package com.zajabow.fintrack.controller;

import com.zajabow.fintrack.dto.response.AccountResponse;
import com.zajabow.fintrack.dto.response.ApiResponse;
import com.zajabow.fintrack.entity.Account;
import com.zajabow.fintrack.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiResponse> createAccount(@Valid @RequestBody Account account) {
        AccountResponse createdAccount = accountService.createAccount(account);
        return ResponseEntity.ok(ApiResponse.success("Account created successfully", createdAccount));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getUserAccounts() {
        List<AccountResponse> accounts = accountService.getUserAccounts();
        return ResponseEntity.ok(ApiResponse.success("Accounts retrieved successfully", accounts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getAccountById(@PathVariable Long id) {
        AccountResponse account = accountService.getAccountById(id);
        return ResponseEntity.ok(ApiResponse.success("Account retrieved successfully", account));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody Account account) {
        AccountResponse updatedAccount = accountService.updateAccount(id, account);
        return ResponseEntity.ok(ApiResponse.success("Account updated successfully", updatedAccount));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully"));
    }

    @GetMapping("/total-balance")
    public ResponseEntity<ApiResponse> getTotalBalance() {
        BigDecimal totalBalance = accountService.getTotalBalance();
        return ResponseEntity.ok(ApiResponse.success("Total balance retrieved successfully", totalBalance));
    }
}