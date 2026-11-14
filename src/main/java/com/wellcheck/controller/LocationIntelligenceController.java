package com.wellcheck.controller;

import com.wellcheck.service.LocationIntelligenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class LocationIntelligenceController {

    private final LocationIntelligenceService intelligenceService;

    public LocationIntelligenceController(LocationIntelligenceService intelligenceService) {
        this.intelligenceService = intelligenceService;
    }

    // ─── Location Intelligence Zones & Fused Records ─────────────────
    @GetMapping("/location-intelligence")
    public ResponseEntity<?> getFusedZones() {
        return ResponseEntity.ok(intelligenceService.getFusedGeographicalIntelligence());
    }

    @GetMapping("/location-intelligence/{id}")
    public ResponseEntity<?> getZoneDetails(@PathVariable String id) {
        Map<String, Object> zone = intelligenceService.getZoneIntelligence(id);
        if (zone.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(zone);
    }

    @GetMapping("/location-intelligence/{id}/summary")
    public ResponseEntity<?> getZoneSummary(@PathVariable String id) {
        Map<String, Object> zone = intelligenceService.getZoneIntelligence(id);
        if (zone.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "zoneId", id,
                "name", zone.get("name"),
                "summary", zone.get("situationSummary"),
                "riskScore", zone.get("riskScore"),
                "severity", zone.get("severity")
        ));
    }

    @GetMapping("/location-intelligence/{id}/timeline")
    public ResponseEntity<?> getZoneTimeline(@PathVariable String id) {
        return ResponseEntity.ok(intelligenceService.getTimeline(id));
    }

    @GetMapping("/location-intelligence/{id}/detections")
    public ResponseEntity<?> getZoneDetections(@PathVariable String id) {
        Map<String, Object> zone = intelligenceService.getZoneIntelligence(id);
        return ResponseEntity.ok(Map.of(
                "zoneId", id,
                "name", zone.getOrDefault("name", "Zone"),
                "detectionsCount", zone.getOrDefault("droneDetectionsCount", 0),
                "strandedPeopleDetected", zone.getOrDefault("strandedPeopleDetected", 0)
        ));
    }

    @PostMapping("/location-intelligence/{id}/analyse")
    public ResponseEntity<?> triggerAnalysis(@PathVariable String id) {
        // Trigger fresh on-demand intelligence re-evaluation
        Map<String, Object> zone = intelligenceService.getZoneIntelligence(id);
        return ResponseEntity.ok(Map.of(
                "status", "ANALYSIS_COMPLETE",
                "zoneId", id,
                "assessment", zone
        ));
    }

    // ─── Data Fusion Sources & Health ────────────────────────────────
    @GetMapping("/data-fusion/sources")
    public ResponseEntity<?> getFusionSources() {
        return ResponseEntity.ok(intelligenceService.getFusionSources());
    }

    @GetMapping("/data-fusion/health")
    public ResponseEntity<?> getFusionHealth() {
        return ResponseEntity.ok(intelligenceService.getFusionHealth());
    }

    // ─── AI Assessments & Recommendations ────────────────────────────
    @GetMapping("/ai/assessments")
    public ResponseEntity<?> getAIAssessments() {
        return ResponseEntity.ok(intelligenceService.getAllAssessments());
    }

    @GetMapping("/ai/recommendations")
    public ResponseEntity<?> getAIRecommendations() {
        return ResponseEntity.ok(intelligenceService.getAllRecommendations());
    }
}
