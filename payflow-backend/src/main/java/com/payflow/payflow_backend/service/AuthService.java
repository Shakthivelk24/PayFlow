
package com.payflow.payflow_backend.service;

import com.payflow.payflow_backend.dto.AuthResponse;
import com.payflow.payflow_backend.dto.LoginRequest;
import com.payflow.payflow_backend.dto.RegisterRequest;
import com.payflow.payflow_backend.entity.Role;
import com.payflow.payflow_backend.entity.User;
import com.payflow.payflow_backend.exception.DuplicateResourceException;
import com.payflow.payflow_backend.exception.InvalidCredentialsException;
import com.payflow.payflow_backend.repository.UserRepository;
import com.payflow.payflow_backend.security.JwtService;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Merchant registration
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = request.getPassword();

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password exceeds the supported length"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.MERCHANT);

        User savedUser = userRepository.save(user);

        UserDetails userDetails = createUserDetails(savedUser);

        String token = jwtService.generateToken(userDetails);

        return createAuthResponse(savedUser, token);
    }

    // Merchant login
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        UserDetails userDetails = createUserDetails(user);

        String token = jwtService.generateToken(userDetails);

        return createAuthResponse(user, token);
    }

    // Convert database user into Spring Security UserDetails
    private UserDetails createUserDetails(User user) {

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    // Build authentication response
    private AuthResponse createAuthResponse(
            User user,
            String token) {

        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
