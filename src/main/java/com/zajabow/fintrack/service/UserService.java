package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.response.UserResponse;
import com.zajabow.fintrack.entity.User;

import java.util.List;

public interface UserService {
    UserResponse getCurrentUser();
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(User user);
    void deleteUser(Long id);
    User getAuthenticatedUser();
}