package com.smartwaste.controller;

import com.smartwaste.dto.PickupRequest;
import com.smartwaste.dto.PickupStatusRequest;
import com.smartwaste.model.PickupSchedule;
import com.smartwaste.model.User;
import com.smartwaste.repository.PickupScheduleRepository;
import com.smartwaste.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pickups")
@RequiredArgsConstructor
public class PickupScheduleController {

    private final PickupScheduleRepository pickupRepository;
    private final UserRepository userRepository;

    // GET /api/pickups
    // Returns all pickups for the logged-in user
    @GetMapping
    public ResponseEntity<List<PickupSchedule>> getMyPickups(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return ResponseEntity.ok(pickupRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
    }

    // POST /api/pickups
    // Book a new pickup
    // Flutter sends: { "centerName": "Recycling Center A", "pickupDate": "2024-12-25T10:00:00" }
    @PostMapping
    public ResponseEntity<PickupSchedule> bookPickup(
            @Valid @RequestBody PickupRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        PickupSchedule schedule = new PickupSchedule();
        schedule.setCenterName(req.getCenterName());
        schedule.setPickupDate(LocalDateTime.parse(req.getPickupDate()));
        schedule.setUser(user);
        return ResponseEntity.ok(pickupRepository.save(schedule));
    }

    // PATCH /api/pickups/{id}/status
    // Update a pickup's status — Flutter sends: { "status": "Cancelled" }
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody PickupStatusRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        return pickupRepository.findById(id)
            .filter(s -> s.getUser().getId().equals(user.getId())) // only owner can update
            .map(s -> {
                s.setStatus(req.getStatus());
                return ResponseEntity.ok(pickupRepository.save(s));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/pickups/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePickup(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        return pickupRepository.findById(id)
            .filter(s -> s.getUser().getId().equals(user.getId()))
            .map(s -> {
                pickupRepository.delete(s);
                return ResponseEntity.ok().build();
            })
            .orElse(ResponseEntity.notFound().build());
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
