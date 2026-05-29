package com.smartwaste.controller;

import com.smartwaste.model.*;
import com.smartwaste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final PickupScheduleRepository pickupRepository;
    private final WasteCenterRepository wasteCenterRepository;

    // ══════════════════════════════════════════════════════
    // USERS
    // ══════════════════════════════════════════════════════

    // GET /api/admin/users — all users ordered by points (leaderboard)
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userRepository.findAllByOrderByPointsDesc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : users) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id",       u.getId());
            map.put("username", u.getUsername());
            map.put("email",    u.getEmail());
            map.put("phone",    u.getPhone());
            map.put("role",     u.getRole());
            map.put("points",   u.getPoints());
            map.put("level",    u.getLevel());
            map.put("streak",   u.getStreak());
            map.put("active",   u.getActive());

            // activity history: reports + pickups for this user
            List<Map<String, String>> history = new ArrayList<>();
            List<Report> reports = reportRepository.findByUserOrderByCreatedAtDesc(u);
            for (Report r : reports) {
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("type",        "Report");
                entry.put("description", r.getDescription());
                entry.put("status",      r.getStatus());
                entry.put("date",        r.getCreatedAt().toString());
                history.add(entry);
            }
            List<PickupSchedule> pickups = pickupRepository.findByUserOrderByPickupDateAsc(u);
            for (PickupSchedule p : pickups) {
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("type",        "Pickup");
                entry.put("description", "Pickup at " + p.getCenterName());
                entry.put("status",      p.getStatus());
                entry.put("date",        p.getPickupDate().toString());
                history.add(entry);
            }
            // sort history by date descending
            history.sort((a, b) -> b.get("date").compareTo(a.get("date")));
            map.put("history",      history);
            map.put("totalReports", reports.size());
            map.put("totalPickups", pickups.size());
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    // PATCH /api/admin/users/{id}/points — add/deduct points
    @PatchMapping("/users/{id}/points")
    public ResponseEntity<?> updatePoints(
            @PathVariable String id,
            @RequestBody Map<String, Integer> body) {
        return userRepository.findById(id).map(user -> {
            int delta = body.getOrDefault("delta", 0);
            user.setPoints(Math.max(0, user.getPoints() + delta));
            // auto level-up every 500 points
            user.setLevel((user.getPoints() / 500) + 1);
            userRepository.save(user);
            return ResponseEntity.ok(Map.of(
                    "points", user.getPoints(),
                    "level",  user.getLevel()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/admin/users/{id}
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted");
    }

    // ══════════════════════════════════════════════════════
    // REPORTS
    // ══════════════════════════════════════════════════════

    // GET /api/admin/reports — all reports from all users
    @GetMapping("/reports")
    public ResponseEntity<?> getAllReports(
            @RequestParam(required = false) String status) {
        List<Report> reports = status != null
                ? reportRepository.findByStatusOrderByCreatedAtDesc(status)
                : reportRepository.findAllByOrderByCreatedAtDesc();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Report r : reports) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id",             r.getId());
            map.put("description",    r.getDescription());
            map.put("latitude",       r.getLatitude());
            map.put("longitude",      r.getLongitude());
            map.put("photoPath",      r.getPhotoPath());
            map.put("status",         r.getStatus());
            map.put("assignedCenter", r.getAssignedCenter());
            map.put("assignedAt",     r.getAssignedAt());
            map.put("createdAt",      r.getCreatedAt());
            map.put("username",       r.getUser().getUsername());
            map.put("userId",         r.getUser().getId());

            // find nearest center to this report's GPS location
            if (r.getLatitude() != null && r.getLongitude() != null) {
                List<WasteCenter> centers = wasteCenterRepository.findByActiveTrue();
                centers.sort(Comparator.comparingDouble(c ->
                        haversine(r.getLatitude(), r.getLongitude(),
                                c.getLatitude(), c.getLongitude())));
                if (!centers.isEmpty()) {
                    WasteCenter nearest = centers.get(0);
                    map.put("nearestCenter",     nearest.getName());
                    map.put("nearestCenterId",   nearest.getId());
                    map.put("nearestDistanceKm",
                            String.format("%.2f", haversine(
                                    r.getLatitude(), r.getLongitude(),
                                    nearest.getLatitude(), nearest.getLongitude())));
                }
            }
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    // PATCH /api/admin/reports/{id}/assign — assign to a waste center
    @PatchMapping("/reports/{id}/assign")
    public ResponseEntity<?> assignReport(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        return reportRepository.findById(id).map(report -> {
            String centerName = body.get("centerName");
            report.setAssignedCenter(centerName);
            report.setStatus("Assigned");
            report.setAssignedAt(LocalDateTime.now());
            reportRepository.save(report);

            // Give the reporting user 50 points for a valid report
            User user = report.getUser();
            user.setPoints(user.getPoints() + 50);
            user.setLevel((user.getPoints() / 500) + 1);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "message",       "Report assigned to " + centerName,
                    "status",        "Assigned",
                    "assignedCenter", centerName,
                    "userPoints",    user.getPoints()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    // PATCH /api/admin/reports/{id}/resolve — mark as resolved
    @PatchMapping("/reports/{id}/resolve")
    public ResponseEntity<?> resolveReport(@PathVariable String id) {
        return reportRepository.findById(id).map(report -> {
            report.setStatus("Resolved");
            reportRepository.save(report);

            // Give user 100 points for resolved report
            User user = report.getUser();
            user.setPoints(user.getPoints() + 100);
            user.setLevel((user.getPoints() / 500) + 1);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "message",    "Report resolved",
                    "userPoints", user.getPoints()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/admin/reports/{id}
    @DeleteMapping("/reports/{id}")
    public ResponseEntity<?> deleteReport(@PathVariable String id) {
        if (!reportRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        reportRepository.deleteById(id);
        return ResponseEntity.ok("Report deleted");
    }

    // ══════════════════════════════════════════════════════
    // PICKUPS
    // ══════════════════════════════════════════════════════

    // GET /api/admin/pickups — all pickups from all users
    @GetMapping("/pickups")
    public ResponseEntity<?> getAllPickups(
            @RequestParam(required = false) String status) {
        List<PickupSchedule> pickups = status != null
                ? pickupRepository.findByStatusOrderByPickupDateDesc(status)
                : pickupRepository.findAllByOrderByPickupDateDesc();

        List<Map<String, Object>> result = new ArrayList<>();
        for (PickupSchedule p : pickups) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id",         p.getId());
            map.put("centerName", p.getCenterName());
            map.put("pickupDate", p.getPickupDate());
            map.put("status",     p.getStatus());
            map.put("username",   p.getUser().getUsername());
            map.put("userId",     p.getUser().getId());
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    // PATCH /api/admin/pickups/{id}/status
    @PatchMapping("/pickups/{id}/status")
    public ResponseEntity<?> updatePickupStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        return pickupRepository.findById(id).map(pickup -> {
            String newStatus = body.get("status");
            pickup.setStatus(newStatus);
            pickupRepository.save(pickup);

            // Give user 30 points for completed pickup
            if ("Completed".equals(newStatus)) {
                User user = pickup.getUser();
                user.setPoints(user.getPoints() + 30);
                user.setLevel((user.getPoints() / 500) + 1);
                userRepository.save(user);
            }
            return ResponseEntity.ok(Map.of("status", newStatus));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ══════════════════════════════════════════════════════
    // WASTE CENTERS
    // ══════════════════════════════════════════════════════

    // GET /api/admin/centers — all centers including inactive
    @GetMapping("/centers")
    public ResponseEntity<?> getAllCenters() {
        return ResponseEntity.ok(wasteCenterRepository.findAll());
    }

    // POST /api/admin/centers — add new center
    @PostMapping("/centers")
    public ResponseEntity<?> addCenter(@RequestBody WasteCenter center) {
        center.setId(null); // let UUID generate
        if (center.getActive () == null) center.setActive(true);
        WasteCenter saved = wasteCenterRepository.save(center);
        return ResponseEntity.status(201).body(saved);
    }

    // PATCH /api/admin/centers/{id} — update center
    @PatchMapping("/centers/{id}")
    public ResponseEntity<?> updateCenter(
            @PathVariable String id,
            @RequestBody Map<String, Object> body) {
        return wasteCenterRepository.findById(id).map(center -> {
            if (body.containsKey("name"))    center.setName((String) body.get("name"));
            if (body.containsKey("type"))    center.setType((String) body.get("type"));
            if (body.containsKey("address")) center.setAddress((String) body.get("address"));
            if (body.containsKey("phone"))   center.setPhone((String) body.get("phone"));
            if (body.containsKey("active"))  center.setActive((Boolean) body.get("active"));
            wasteCenterRepository.save(center);
            return ResponseEntity.ok(center);
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/admin/centers/{id}
    @DeleteMapping("/centers/{id}")
    public ResponseEntity<?> deleteCenter(@PathVariable String id) {
        if (!wasteCenterRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        wasteCenterRepository.deleteById(id);
        return ResponseEntity.ok("Center deleted");
    }

    // ══════════════════════════════════════════════════════
    // STATS OVERVIEW
    // ══════════════════════════════════════════════════════

    // GET /api/admin/stats — dashboard overview numbers
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        long totalUsers    = userRepository.count();
        long totalReports  = reportRepository.count();
        long pendingReports   = reportRepository.findByStatusOrderByCreatedAtDesc("Pending").size();
        long assignedReports  = reportRepository.findByStatusOrderByCreatedAtDesc("Assigned").size();
        long resolvedReports  = reportRepository.findByStatusOrderByCreatedAtDesc("Resolved").size();
        long totalPickups     = pickupRepository.count();
        long scheduledPickups = pickupRepository.findByStatusOrderByPickupDateDesc("Scheduled").size();
        long totalCenters     = wasteCenterRepository.count();
        long activeCenters    = wasteCenterRepository.findByActiveTrue().size();

        return ResponseEntity.ok(Map.of(
                "totalUsers",       totalUsers,
                "totalReports",     totalReports,
                "pendingReports",   pendingReports,
                "assignedReports",  assignedReports,
                "resolvedReports",  resolvedReports,
                "totalPickups",     totalPickups,
                "scheduledPickups", scheduledPickups,
                "totalCenters",     totalCenters,
                "activeCenters",    activeCenters
        ));
    }

    // ── Haversine distance (km) ───────────────────────────
    private double haversine(double lat1, double lon1,
                             double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon/2) * Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}