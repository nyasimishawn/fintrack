package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.UserMapper;
import com.zajabow.fintrack.dto.request.LoginRequest;
import com.zajabow.fintrack.dto.request.RegisterRequest;
import com.zajabow.fintrack.dto.response.AuthResponse;
import com.zajabow.fintrack.dto.response.UserResponse;
import com.zajabow.fintrack.entity.RefreshToken;
import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.exception.DuplicateResourceException;
import com.zajabow.fintrack.exception.UnauthorizedAccessException;
import com.zajabow.fintrack.repository.RefreshTokenRepository;
import com.zajabow.fintrack.repository.UserRepository;
import com.zajabow.fintrack.security.JwtService;
import com.zajabow.fintrack.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + registerRequest.getEmail());
        }

        User user = userMapper.toEntity(registerRequest);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        User savedUser = userRepository.save(user);

        // Load UserDetails for token generation
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(savedUser.getEmail())
                .password(savedUser.getPassword())
                .authorities(savedUser.getRole().name())
                .build();

        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        saveRefreshToken(savedUser, refreshToken);

        UserResponse userResponse = userMapper.toResponse(savedUser);
        return createAuthResponse(accessToken, refreshToken, userResponse);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String accessToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            // Get the User entity from the repository
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new UnauthorizedAccessException("User not found"));

            refreshTokenRepository.deleteByUserId(user.getId());
            saveRefreshToken(user, refreshToken);

            UserResponse userResponse = userMapper.toResponse(user);
            return createAuthResponse(accessToken, refreshToken, userResponse);
        } catch (Exception e) {
            throw new UnauthorizedAccessException("Invalid email or password");
        }
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtService.validateToken(refreshToken)) {
            throw new UnauthorizedAccessException("Invalid refresh token");
        }

        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedAccessException("User not found"));

        RefreshToken storedToken = refreshTokenRepository.findByUserId(user.getId())
                .orElseThrow(() -> new UnauthorizedAccessException("Refresh token not found"));

        if (!storedToken.getToken().equals(refreshToken)) {
            throw new UnauthorizedAccessException("Invalid refresh token");
        }

        if (storedToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(storedToken);
            throw new UnauthorizedAccessException("Refresh token expired");
        }

        // Create UserDetails for token generation
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRole().name())
                .build();

        String newAccessToken = jwtService.generateToken(userDetails);
        String newRefreshToken = jwtService.generateRefreshToken(userDetails);

        refreshTokenRepository.delete(storedToken);
        saveRefreshToken(user, newRefreshToken);

        UserResponse userResponse = userMapper.toResponse(user);
        return createAuthResponse(newAccessToken, newRefreshToken, userResponse);
    }

    @Override
    @Transactional
    public void logout() {
        User user = getAuthenticatedUser();
        refreshTokenRepository.deleteByUserId(user.getId());
    }

    @Override
    public void verifyEmail(String token) {
        // Implementation for email verification (stub)
    }

    @Override
    public void forgotPassword(String email) {
        // Implementation for forgot password (stub)
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        // Implementation for reset password (stub)
    }

    private void saveRefreshToken(User user, String refreshToken) {
        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setExpiryDate(Instant.now().plusMillis(jwtService.getRefreshExpiration()));
        refreshTokenRepository.save(refreshTokenEntity);
    }

    private AuthResponse createAuthResponse(String accessToken, String refreshToken, UserResponse userResponse) {
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpiration());
        response.setUser(userResponse);
        return response;
    }

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedAccessException("User not found"));
    }
}