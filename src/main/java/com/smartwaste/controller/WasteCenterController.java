package com.smartwaste.controller;

import com.smartwaste.model.WasteCenter;
import com.smartwaste.repository.WasteCenterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/centers")
@RequiredArgsConstructor
public class WasteCenterController {

    private final WasteCenterRepository centerRepository;

    // GET /api/centers
    // Returns all active waste centers
    @GetMapping
    public ResponseEntity<List<WasteCenter>> getAllCenters() {
        return ResponseEntity.ok(centerRepository.findByActiveTrue());
    }

    // GET /api/centers/nearest?lat=28.45&lng=77.02&limit=5
    // Returns the nearest centers sorted by distance from user's location
    @GetMapping("/nearest")
    public ResponseEntity<List<WasteCenter>> getNearestCenters(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5") int limit) {

        List<WasteCenter> centers = centerRepository.findByActiveTrue();

        // Sort by straight-line distance (Haversine formula)
        centers.sort(Comparator.comparingDouble(c -> haversine(lat, lng, c.getLatitude(), c.getLongitude())));

        return ResponseEntity.ok(centers.stream().limit(limit).toList());
    }

    // GET /api/centers/type?type=Recycling
    @GetMapping("/type")
    public ResponseEntity<List<WasteCenter>> getCentersByType(@RequestParam String type) {
        return ResponseEntity.ok(centerRepository.findByType(type));
    }

    // Haversine formula — calculates distance in km between two GPS coordinates
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
