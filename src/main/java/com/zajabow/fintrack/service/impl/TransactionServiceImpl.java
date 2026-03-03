package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.TransactionMapper;
import com.zajabow.fintrack.dto.request.TransactionRequest;
import com.zajabow.fintrack.dto.response.TransactionResponse;
import com.zajabow.fintrack.entity.*;
import com.zajabow.fintrack.exception.ResourceNotFoundException;
import com.zajabow.fintrack.exception.UnauthorizedAccessException;
import com.zajabow.fintrack.repository.AccountRepository;
import com.zajabow.fintrack.repository.CategoryRepository;
import com.zajabow.fintrack.repository.TransactionRepository;
import com.zajabow.fintrack.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionMapper transactionMapper;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public TransactionResponse createTransaction(TransactionRequest transactionRequest) {
        User user = userService.getAuthenticatedUser();
        Account account = getAccountForUser(transactionRequest.getAccountId(), user.getId());

        Transaction transaction = transactionMapper.toEntity(transactionRequest);
        transaction.setUser(user);
        transaction.setAccount(account);

        if (transactionRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(transactionRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            transaction.setCategory(category);
        }

        if (transactionRequest.getToAccountId() != null) {
            Account toAccount = getAccountForUser(transactionRequest.getToAccountId(), user.getId());
            transaction.setToAccount(toAccount);
        }

        updateAccountBalance(transaction);
        Transaction savedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toResponse(savedTransaction);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long id) {
        User user = userService.getAuthenticatedUser();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        return transactionMapper.toResponse(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getUserTransactions() {
        User user = userService.getAuthenticatedUser();
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId());
        return transactions.stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransactions(Long accountId) {
        User user = userService.getAuthenticatedUser();
        getAccountForUser(accountId, user.getId());

        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId);
        return transactions.stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        User user = userService.getAuthenticatedUser();
        List<Transaction> transactions = transactionRepository.findByUserIdAndTransactionDateBetween(user.getId(), startDate, endDate);
        return transactions.stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TransactionResponse updateTransaction(Long id, TransactionRequest transactionRequest) {
        User user = userService.getAuthenticatedUser();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        revertAccountBalance(transaction);

        transaction.setDescription(transactionRequest.getDescription());
        transaction.setAmount(transactionRequest.getAmount());
        transaction.setType(transactionRequest.getType());
        transaction.setTransactionDate(transactionRequest.getTransactionDate());
        transaction.setNotes(transactionRequest.getNotes());

        if (transactionRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(transactionRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            transaction.setCategory(category);
        } else {
            transaction.setCategory(null);
        }

        if (transactionRequest.getToAccountId() != null) {
            Account toAccount = getAccountForUser(transactionRequest.getToAccountId(), user.getId());
            transaction.setToAccount(toAccount);
        } else {
            transaction.setToAccount(null);
        }

        updateAccountBalance(transaction);
        Transaction updatedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toResponse(updatedTransaction);
    }

    @Override
    @Transactional
    public void deleteTransaction(Long id) {
        User user = userService.getAuthenticatedUser();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        revertAccountBalance(transaction);
        transactionRepository.delete(transaction);
    }

    // Helper method to get account for a specific user
    private Account getAccountForUser(Long accountId, Long userId) {
        return accountRepository.findByUserIdAndId(userId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found or access denied"));
    }

    // Helper method to update account balance after transaction
    private void updateAccountBalance(Transaction transaction) {
        Account account = transaction.getAccount();
        BigDecimal amount = transaction.getAmount();

        switch (transaction.getType()) {
            case INCOME -> {
                account.setBalance(account.getBalance().add(amount));
                accountRepository.save(account);
            }
            case EXPENSE -> {
                // Check for sufficient funds
                if (account.getBalance().compareTo(amount) < 0) {
                    throw new UnauthorizedAccessException("Insufficient funds in account: " + account.getName());
                }
                account.setBalance(account.getBalance().subtract(amount));
                accountRepository.save(account);
            }
            case TRANSFER -> {
                // Check for sufficient funds in source account
                if (account.getBalance().compareTo(amount) < 0) {
                    throw new UnauthorizedAccessException("Insufficient funds in source account: " + account.getName());
                }

                // Deduct from source account
                account.setBalance(account.getBalance().subtract(amount));
                accountRepository.save(account);

                // Add to destination account
                Account toAccount = transaction.getToAccount();
                toAccount.setBalance(toAccount.getBalance().add(amount));
                accountRepository.save(toAccount);
            }
        }
    }

    // Helper method to revert account balance when transaction is updated or deleted
    private void revertAccountBalance(Transaction transaction) {
        Account account = transaction.getAccount();
        BigDecimal amount = transaction.getAmount();

        switch (transaction.getType()) {
            case INCOME -> {
                account.setBalance(account.getBalance().subtract(amount));
                accountRepository.save(account);
            }
            case EXPENSE -> {
                account.setBalance(account.getBalance().add(amount));
                accountRepository.save(account);
            }
            case TRANSFER -> {
                // Add back to source account
                account.setBalance(account.getBalance().add(amount));
                accountRepository.save(account);

                // Deduct from destination account
                Account toAccount = transaction.getToAccount();
                toAccount.setBalance(toAccount.getBalance().subtract(amount));
                accountRepository.save(toAccount);
            }
        }
    }

    // Additional business logic methods
    @Transactional(readOnly = true)
    public BigDecimal getTotalExpensesForUser(LocalDate startDate, LocalDate endDate) {
        User user = userService.getAuthenticatedUser();
        BigDecimal totalExpenses = transactionRepository.getTotalExpensesByUserAndDateRange(
                user.getId(), startDate, endDate);
        return totalExpenses != null ? totalExpenses : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalIncomeForUser(LocalDate startDate, LocalDate endDate) {
        User user = userService.getAuthenticatedUser();
        BigDecimal totalIncome = transactionRepository.getTotalIncomeByUserAndDateRange(
                user.getId(), startDate, endDate);
        return totalIncome != null ? totalIncome : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getNetSavingsForUser(LocalDate startDate, LocalDate endDate) {
        BigDecimal totalIncome = getTotalIncomeForUser(startDate, endDate);
        BigDecimal totalExpenses = getTotalExpensesForUser(startDate, endDate);
        return totalIncome.subtract(totalExpenses);
    }
}