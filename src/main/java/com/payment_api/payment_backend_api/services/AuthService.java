package com.payment_api.payment_backend_api.services;

import com.payment_api.payment_backend_api.dtos.LoginRequest;
import com.payment_api.payment_backend_api.dtos.LoginResponse;
import com.payment_api.payment_backend_api.dtos.RegisterRequest;
import com.payment_api.payment_backend_api.dtos.RegisterResponse;
import com.payment_api.payment_backend_api.entities.User;
import com.payment_api.payment_backend_api.exceptions.AppException;
import com.payment_api.payment_backend_api.jwtauth.JwtUtil;
import com.payment_api.payment_backend_api.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        // 1. Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email already registered", HttpStatus.CONFLICT);
        }

        // 2. Map DTO to Entity and hash password
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        // 3. Save to database
        User savedUser = userRepository.save(user);

        // 4. Return Response
        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .message("Registration successful")
                .build();
    }

    public LoginResponse login(LoginRequest request) {
        // 1. Find user by email
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            throw new AppException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        User user = userOptional.get();

        // 2. Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AppException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        // 3. Generate JWT Token
        String token = jwtUtil.generateToken(user.getEmail());

        // 4. Return Response with Token
        return LoginResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .token(token)
                .message("Login successful")
                .build();
    }
}