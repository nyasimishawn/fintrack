package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.AccountMapper;
import com.zajabow.fintrack.dto.response.AccountResponse;
import com.zajabow.fintrack.entity.Account;
import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.exception.ResourceNotFoundException;
import com.zajabow.fintrack.exception.UnauthorizedAccessException;
import com.zajabow.fintrack.repository.AccountRepository;
import com.zajabow.fintrack.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public AccountResponse createAccount(Account account) {
        User user = userService.getAuthenticatedUser();
        account.setUser(user);
        Account savedAccount = accountRepository.save(account);
        return accountMapper.toResponse(savedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        User user = userService.getAuthenticatedUser();
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getUserAccounts() {
        User user = userService.getAuthenticatedUser();
        List<Account> accounts = accountRepository.findByUserId(user.getId());
        return accounts.stream()
                .map(accountMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountResponse updateAccount(Long id, Account accountDetails) {
        User user = userService.getAuthenticatedUser();
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        account.setName(accountDetails.getName());
        account.setType(accountDetails.getType());
        account.setDescription(accountDetails.getDescription());
        account.setCurrency(accountDetails.getCurrency());

        Account updatedAccount = accountRepository.save(account);
        return accountMapper.toResponse(updatedAccount);
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        User user = userService.getAuthenticatedUser();
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        accountRepository.delete(account);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalBalance() {
        User user = userService.getAuthenticatedUser();
        return accountRepository.getTotalBalanceByUserId(user.getId())
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional
    public AccountResponse updateAccountBalance(Long accountId, BigDecimal newBalance) {
        User user = userService.getAuthenticatedUser();
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);
        return accountMapper.toResponse(updatedAccount);
    }
}