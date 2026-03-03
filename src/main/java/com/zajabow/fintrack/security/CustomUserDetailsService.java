package com.zajabow.fintrack.security;

import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.exception.ResourceNotFoundException;
import com.zajabow.fintrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService { // This implements UserDetailsService

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with email: " + email)
                );

        if (!user.getIsEnabled()) {
            throw new UsernameNotFoundException("User account is disabled: " + email);
        }

        return UserPrincipal.create(user);
    }

    @Transactional
    public UserDetails loadUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id)
                );

        if (!user.getIsEnabled()) {
            throw new ResourceNotFoundException("User account is disabled: " + id);
        }

        return UserPrincipal.create(user);
    }
}