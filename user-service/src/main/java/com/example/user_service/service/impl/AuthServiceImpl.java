package com.example.user_service.service.impl;

import com.example.user_service.dto.request.LoginRequest;
import com.example.user_service.dto.request.RefreshTokenRequest;
import com.example.user_service.dto.request.RegisterRequest;
import com.example.user_service.dto.response.AuthResponse;
import com.example.user_service.entity.RefreshToken;
import com.example.user_service.entity.User;
import com.example.user_service.entity.UserStatus;
import com.example.user_service.exception.EmailAlreadyExistsException;
import com.example.user_service.exception.InvalidCredentialsException;
import com.example.user_service.repository.RoleRepository;
import com.example.user_service.repository.UserRepository;
import com.example.user_service.repository.RefreshTokenRepository;
import com.example.user_service.service.AuthService;
import com.example.user_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
        private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Attempting to register new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.error("Registration failed: Email {} already exists", request.getEmail());
            throw new EmailAlreadyExistsException("A user with this email already exists.");
        }

        var defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Critical Error: Default role ROLE_USER not found in database."));

        var user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .status(UserStatus.ACTIVE)
                .roles(Set.of(defaultRole))
                .build();

        var savedUser = userRepository.save(user);
        log.info("User successfully registered with ID: {}", savedUser.getId());

        // Generate JWT token using the specialized security component
        // Note: Creating a mock UserDetails representation for the token provider
        String token = jwtUtil.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(savedUser.getId().toString())
                        .password(savedUser.getPasswordHash())
                        .roles("USER")
                        .build());

        // create refresh token and persist
        String refresh = generateRefreshToken();
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refresh)
                .user(savedUser)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        return AuthResponse.builder()
                .accessToken(token)
                .refreshToken(refresh)
                .email(savedUser.getEmail())
                .message("User registered successfully")
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Attempting login for user: {}", request.getEmail());

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            log.warn("Login attempt for non-active user: {} (Status: {})", user.getEmail(), user.getStatus());
            throw new InvalidCredentialsException("Account is " + user.getStatus().toString().toLowerCase());
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Login failed: invalid password for email {}", request.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        var authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();

        String token = jwtUtil.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getId().toString())
                        .password(user.getPasswordHash())
                        .authorities(authorities)
                        .build());
        // create refresh token and persist
        String refresh = generateRefreshToken();
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refresh)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        return AuthResponse.builder()
                .accessToken(token)
                .refreshToken(refresh)
                .email(user.getEmail())
                .message("Login successful")
                .build();
    }
private String generateRefreshToken() {
    return UUID.randomUUID().toString() +
            UUID.randomUUID();
}

@Override
public AuthResponse refreshToken(
        RefreshTokenRequest request) {

    RefreshToken tokenEntity =
            refreshTokenRepository
                    .findByToken(request.getRefreshToken())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Invalid refresh token"));

    if (Boolean.TRUE.equals(tokenEntity.getRevoked())) {
        throw new RuntimeException(
                "Refresh token revoked");
    }

    if (tokenEntity.getExpiresAt()
            .isBefore(LocalDateTime.now())) {

        throw new RuntimeException(
                "Refresh token expired");
    }

    User user = tokenEntity.getUser();

    String accessToken =
            jwtUtil.generateToken(
                    org.springframework.security.core.userdetails.User
                            .builder()
                            .username(user.getId().toString())
                            .password(user.getPasswordHash())
                            .roles("USER")
                            .build());

    return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(request.getRefreshToken())
            .email(user.getEmail())
            .message("Token refreshed")
            .build();
}

@Override
public AuthResponse logout(
        RefreshTokenRequest request) {

    return refreshTokenRepository
            .findByToken(request.getRefreshToken())
            .map(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
                return AuthResponse.builder()
                        .message("Logout successful")
                        .email(token.getUser() != null ? token.getUser().getEmail() : null)
                        .build();
            })
            .orElseGet(() -> AuthResponse.builder()
                    .message("Refresh token not found")
                    .build());
}
}