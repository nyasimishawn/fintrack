package com.zajabow.fintrack.dto.mapper;

import com.zajabow.fintrack.dto.request.RegisterRequest;
import com.zajabow.fintrack.dto.response.UserResponse;
import com.zajabow.fintrack.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(RegisterRequest registerRequest) {
        if (registerRequest == null) return null;

        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(registerRequest.getPassword()); // Will be encoded in service
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        // Role, isEnabled, emailVerified are set by default in User entity

        return user;
    }

    public UserResponse toResponse(User user) {
        if (user == null) return null;

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setRole(user.getRole());
        response.setEmailVerified(user.getEmailVerified());
        response.setIsEnabled(user.getIsEnabled());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }
}