package com.pockettrack.service;

import com.pockettrack.dto.request.LoginRequest;
import com.pockettrack.dto.request.RegisterRequest;
import com.pockettrack.dto.response.AuthResponse;
import com.pockettrack.exception.DuplicateResourceException;
import com.pockettrack.model.User;
import com.pockettrack.repository.UserRepository;
import com.pockettrack.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtTokenProvider      jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    // ── Register ─────────────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "An account with email '" + request.getEmail() + "' already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        String token = generateToken(user.getEmail());
        return AuthResponse.of(token, user.getId(), user.getName(), user.getEmail());
    }

    // ── Login ────────────────────────────────────────────────

    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager throws BadCredentialsException on failure
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();   // impossible — auth already verified the user exists

        log.info("User logged in: {}", user.getEmail());

        String token = jwtTokenProvider.generateToken(userDetails);
        return AuthResponse.of(token, user.getId(), user.getName(), user.getEmail());
    }

    // ── Helpers ──────────────────────────────────────────────

    private String generateToken(String email) {
        UserDetails userDetails = org.springframework.security.core.userdetails
                .User.withUsername(email).password("").authorities("ROLE_USER").build();
        return jwtTokenProvider.generateToken(userDetails);
    }
}
