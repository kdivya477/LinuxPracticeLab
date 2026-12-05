package com.linuxlab.backend.auth;

import com.linuxlab.backend.entity.User;
import com.linuxlab.backend.repository.UserRepository;
import com.linuxlab.backend.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    public AuthResponse register(RegisterRequest request) {

        if (request.getUsername() == null
                || request.getUsername().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Username is required"
            );
        }

        if (request.getEmail() == null
                || request.getEmail().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        if (request.getPassword() == null
                || request.getPassword().length() < 6) {

            throw new IllegalArgumentException(
                    "Password must be at least 6 characters"
            );
        }

        if (userRepository.existsByUsername(
                request.getUsername().trim())) {

            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        if (userRepository.existsByEmail(
                request.getEmail().trim())) {

            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        User user = new User();

        user.setUsername(
                request.getUsername().trim()
        );

        user.setEmail(
                request.getEmail().trim()
        );

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        user.setRole("USER");

        User savedUser =
                userRepository.save(user);

        String token =
                jwtService.generateToken(
                        savedUser.getUsername(),
                        savedUser.getRole()
                );

        return new AuthResponse(
                token,
                savedUser.getUsername(),
                savedUser.getRole()
        );
    }

    public AuthResponse login(LoginRequest request) {

        if (request.getUsername() == null
                || request.getUsername().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Username is required"
            );
        }

        if (request.getPassword() == null
                || request.getPassword().isEmpty()) {

            throw new IllegalArgumentException(
                    "Password is required"
            );
        }

        User user =
                userRepository
                        .findByUsername(
                                request.getUsername().trim()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid username or password"
                                )
                        );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid username or password"
            );
        }

        String token =
                jwtService.generateToken(
                        user.getUsername(),
                        user.getRole()
                );

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getRole()
        );
    }
}
