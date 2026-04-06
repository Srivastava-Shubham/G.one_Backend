package com.smartwaste.controller;

import com.smartwaste.dto.AuthResponse;
import com.smartwaste.dto.LoginRequest;
import com.smartwaste.dto.RegisterRequest;
import com.smartwaste.model.User;
import com.smartwaste.repository.UserRepository;
import com.smartwaste.security.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

// @RestController = this class handles HTTP requests and returns JSON
// @RequestMapping = base URL for all methods in this class
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    // POST /api/auth/login
    // Flutter sends: { "username": "rahul", "password": "123456" }
    // Returns:       { "token": "eyJ...", "userId": "...", "username": "rahul" }
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        // Throws exception if username/password is wrong
        Authentication auth = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        String username = auth.getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtils.generateToken(username);
        return ResponseEntity.ok(new AuthResponse(token, user.getId(), user.getUsername()));
    }

    // POST /api/auth/register
    // Flutter sends: { "username": "rahul", "password": "123456", "email": "r@g.com" }
    // Returns:       { "token": "eyJ...", "userId": "...", "username": "rahul" }
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            return ResponseEntity.badRequest().body("Username already taken");
        }
        if (req.getEmail() != null && userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword())); // hash password!
        user.setEmail(req.getEmail());
        user.setFullName(req.getFullName());
        user.setPhone(req.getPhone());
        userRepository.save(user);

        String token = jwtUtils.generateToken(user.getUsername());
        return ResponseEntity.ok(new AuthResponse(token, user.getId(), user.getUsername()));
    }
}
