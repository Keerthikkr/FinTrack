package com.fintrack.service;

import com.fintrack.dto.AuthResponse;
import com.fintrack.dto.RegisterRequest;
import com.fintrack.entity.Role;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.UnauthorizedException;
import com.fintrack.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // =========================================================
    // REGISTER
    // =========================================================

    @Transactional
    public AuthResponse register(
            RegisterRequest request) {

        String normalizedEmail =
                request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);

        if (userRepository.existsByEmail(
                normalizedEmail)) {

            throw new BadRequestException(
                    "User with this email already exists"
            );
        }

        User user = new User();

        user.setName(
                request.getName()
        );

        user.setEmail(normalizedEmail);

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        user.setRole(Role.USER);

        userRepository.save(user);

        return new AuthResponse(
                "User registered successfully",
                user.getEmail(),
                null
        );
    }

    // =========================================================
    // LOGIN
    // =========================================================

    public AuthResponse login(
            String email,
            String password) {

        String normalizedEmail =
                email.trim().toLowerCase(java.util.Locale.ROOT);

        User user =
                userRepository.findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new UnauthorizedException(
                                        "Invalid email or password"
                                ));

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        String token =
                jwtService.generateToken(user);

        return new AuthResponse(
                "Login successful",
                user.getEmail(),
                token
        );
    }
}