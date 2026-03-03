package com.zajabow.fintrack.dto.mapper;

import com.zajabow.fintrack.dto.response.AccountResponse;
import com.zajabow.fintrack.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        if (account == null) return null;

        AccountResponse response = new AccountResponse();
        response.setId(account.getId());
        response.setName(account.getName());
        response.setType(account.getType());
        response.setBalance(account.getBalance());
        response.setInitialBalance(account.getInitialBalance());
        response.setDescription(account.getDescription());
        response.setCurrency(account.getCurrency());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());

        if (account.getUser() != null) {
            response.setUserId(account.getUser().getId());
        }

        return response;
    }
}