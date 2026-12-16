package com.corruptiontracker.analytics.controller;

import com.corruptiontracker.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR','INVESTIGATOR')")
    public ResponseEntity<Map<String, Object>> overview() {
        return ResponseEntity.ok(analyticsService.overview());
    }

    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR','INVESTIGATOR')")
    public ResponseEntity<Map<String, Long>> categories() {
        return ResponseEntity.ok(analyticsService.categories());
    }

    @GetMapping("/locations")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    public ResponseEntity<Map<String, Long>> locations() {
        return ResponseEntity.ok(analyticsService.locations());
    }

    @GetMapping("/monthly-trends")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR','INVESTIGATOR')")
    public ResponseEntity<Map<String, Long>> monthly() {
        return ResponseEntity.ok(analyticsService.monthlyTrends());
    }

    @GetMapping("/resolution")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR','INVESTIGATOR')")
    public ResponseEntity<Map<String, Object>> resolution() {
        return ResponseEntity.ok(analyticsService.resolution());
    }

    @GetMapping("/priority")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR','INVESTIGATOR')")
    public ResponseEntity<Map<String, Long>> priority() {
        return ResponseEntity.ok(analyticsService.priorities());
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(analyticsService.dashboard());
    }
}
