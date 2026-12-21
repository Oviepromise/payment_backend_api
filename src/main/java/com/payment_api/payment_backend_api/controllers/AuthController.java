package com.payment_api.payment_backend_api.controllers;

import com.payment_api.payment_backend_api.dtos.LoginRequest;
import com.payment_api.payment_backend_api.dtos.RegisterRequest;
import com.payment_api.payment_backend_api.dtos.RegisterResponse;
import com.payment_api.payment_backend_api.jwtauth.JwtUtil;
import com.payment_api.payment_backend_api.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

@Autowired
private AuthenticationManager authenticationManager;

@Autowired
private JwtUtil jwtUtil;

@Autowired
private AuthService authService;

@PostMapping("/register")
public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
    RegisterResponse response = authService.register(request);
    return ResponseEntity.ok(response);
}

@PostMapping("/login")
public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
    try {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );
        
        String token = jwtUtil.generateToken(loginRequest.getEmail());
        
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        return ResponseEntity.status(401).body("Invalid credentials");
    }
}
}