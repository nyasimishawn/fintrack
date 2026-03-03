package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.response.AccountResponse;
import com.zajabow.fintrack.entity.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    AccountResponse createAccount(Account account);
    AccountResponse getAccountById(Long id);
    List<AccountResponse> getUserAccounts();
    AccountResponse updateAccount(Long id, Account account);
    void deleteAccount(Long id);
    BigDecimal getTotalBalance();
    AccountResponse updateAccountBalance(Long accountId, BigDecimal newBalance);
}