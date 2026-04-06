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

    // GET /api/profile
    @GetMapping
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        // Don't return password hash!
        return ResponseEntity.ok(new ProfileResponse(
            user.getId(), user.getUsername(), user.getEmail(),
            user.getFullName(), user.getPhone()
        ));
    }

    // PUT /api/profile
    // Flutter sends: { "fullName": "Rahul Singh", "phone": "9999999999" }
    @PutMapping
    public ResponseEntity<?> updateProfile(
            @RequestBody ProfileUpdateRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getPhone()    != null) user.setPhone(req.getPhone());
        if (req.getEmail()    != null) user.setEmail(req.getEmail());
        userRepository.save(user);

        return ResponseEntity.ok(new ProfileResponse(
            user.getId(), user.getUsername(), user.getEmail(),
            user.getFullName(), user.getPhone()
        ));
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Inline response/request classes (safe — no password exposed)
    @Data static class ProfileResponse {
        final String id, username, email, fullName, phone;
    }

    @Data static class ProfileUpdateRequest {
        String fullName, phone, email;
    }
}
