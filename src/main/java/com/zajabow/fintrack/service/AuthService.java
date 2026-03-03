package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.request.LoginRequest;
import com.zajabow.fintrack.dto.request.RegisterRequest;
import com.zajabow.fintrack.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);
    AuthResponse login(LoginRequest loginRequest);
    AuthResponse refreshToken(String refreshToken);
    void logout();
    void verifyEmail(String token);
    void forgotPassword(String email);
    void resetPassword(String token, String newPassword);
}