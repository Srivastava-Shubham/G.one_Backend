package com.smartwaste.controller;

import com.smartwaste.model.User;
import com.smartwaste.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(new ProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                null,
                user.getPhone(),
                user.getPoints(),
                user.getLevel(),
                user.getStreak()
        ));
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(
            @RequestBody ProfileUpdateRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getEmail() != null) user.setEmail(req.getEmail());
        userRepository.save(user);

        return ResponseEntity.ok(new ProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                null,
                user.getPhone(),
                user.getPoints(),
                user.getLevel(),
                user.getStreak()
        ));
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Data static class ProfileResponse {
        final String id, username, email, fullName, phone;
        final int points, level, streak;
    }

    @Data static class ProfileUpdateRequest {
        String fullName, phone, email;
    }
}