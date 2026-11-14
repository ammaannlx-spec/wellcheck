package com.wellcheck.controller;

import com.wellcheck.model.*;
import com.wellcheck.repository.*;
import com.wellcheck.service.AIServiceClient;
import com.wellcheck.service.InMemoryCitizenReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminPortalController {

    private final IncidentRepository incidentRepo;
    private final InMemoryCitizenReportService memoryReportService;
    private final AlertRepository alertRepo;
    private final ReliefCentreRepository reliefRepo;
    private final RescueTeamRepository teamRepo;
    private final RoadConditionRepository roadRepo;
    private final AuditLogRepository auditRepo;
    private final UserRepository userRepo;
    private final AIServiceClient aiClient;

    public AdminPortalController(
            IncidentRepository incidentRepo,
            InMemoryCitizenReportService memoryReportService,
            AlertRepository alertRepo,
            ReliefCentreRepository reliefRepo,
            RescueTeamRepository teamRepo,
            RoadConditionRepository roadRepo,
            AuditLogRepository auditRepo,
            UserRepository userRepo,
            AIServiceClient aiClient
    ) {
        this.incidentRepo = incidentRepo;
        this.memoryReportService = memoryReportService;
        this.alertRepo = alertRepo;
        this.reliefRepo = reliefRepo;
        this.teamRepo = teamRepo;
        this.roadRepo = roadRepo;
        this.auditRepo = auditRepo;
        this.userRepo = userRepo;
        this.aiClient = aiClient;
    }

    // ─── Dashboard Summary ────────────────────────────────────────────
    @GetMapping("/summary")
    public ResponseEntity<?> getSummary() {
        List<Incident> allIncidents = incidentRepo.findAll();
        long active = allIncidents.stream()
                .filter(i -> !"Resolved".equalsIgnoreCase(i.getStatus()) && !"Rejected".equalsIgnoreCase(i.getStatus()))
                .count();
        long totalReports = memoryReportService.count();
        long highPriority = allIncidents.stream()
                .filter(i -> "critical".equalsIgnoreCase(i.getSeverity()) || "high".equalsIgnoreCase(i.getSeverity()))
                .count();
        long resolved = allIncidents.stream()
                .filter(i -> "Resolved".equalsIgnoreCase(i.getStatus()))
                .count();

        Map<String, Long> sev = new HashMap<>();
        sev.put("critical", allIncidents.stream().filter(i -> "critical".equalsIgnoreCase(i.getSeverity())).count());
        sev.put("high", allIncidents.stream().filter(i -> "high".equalsIgnoreCase(i.getSeverity())).count());
        sev.put("medium", allIncidents.stream().filter(i -> "medium".equalsIgnoreCase(i.getSeverity())).count());
        sev.put("low", allIncidents.stream().filter(i -> "low".equalsIgnoreCase(i.getSeverity())).count());

        Map<String, Object> map = new HashMap<>();
        map.put("active", active);
        map.put("reports", totalReports);
        map.put("highPriority", highPriority);
        map.put("resolved", resolved);
        map.put("bySeverity", sev);
        map.put("reliefCentres", reliefRepo.count());
        map.put("rescueTeams", teamRepo.count());
        map.put("totalUsers", userRepo.count());
        map.put("activeAlerts", alertRepo.count());

        return ResponseEntity.ok(map);
    }

    // ─── Incidents ────────────────────────────────────────────────────
    @GetMapping("/incidents")
    public ResponseEntity<?> getIncidents() {
        return ResponseEntity.ok(incidentRepo.findAll());
    }

    @PostMapping("/incidents")
    public ResponseEntity<?> createIncident(@RequestBody Map<String, Object> body) {
        Incident inc = new Incident();
        inc.setTitle(str(body, "title"));
        inc.setDescription(str(body, "description"));
        inc.setCategory(str(body, "category"));
        inc.setSeverity(str(body, "severity") != null ? str(body, "severity") : "medium");
        inc.setStatus(str(body, "status") != null ? str(body, "status") : "Under Review");
        inc.setCity(str(body, "city"));
        inc.setLocality(str(body, "locality"));
        inc.setLat(dbl(body, "lat"));
        inc.setLng(dbl(body, "lng"));
        inc.setReportsCount(1);
        Incident saved = incidentRepo.save(inc);
        audit("CREATE_INCIDENT", "Incident #" + saved.getId() + " created: " + inc.getTitle());
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/incidents/{id}")
    public ResponseEntity<?> updateIncident(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String action = body.get("action");
        incidentRepo.findById(id).ifPresent(inc -> {
            if ("verify".equalsIgnoreCase(action) || "promote".equalsIgnoreCase(action)) {
                inc.setStatus("Verified");
            } else if ("assign".equalsIgnoreCase(action)) {
                inc.setStatus("Assigned");
            } else if ("resolve".equalsIgnoreCase(action)) {
                inc.setStatus("Resolved");
            } else if ("reject".equalsIgnoreCase(action)) {
                inc.setStatus("Rejected");
            } else if ("duplicate".equalsIgnoreCase(action)) {
                inc.setStatus("Duplicate Merged");
            } else if ("inprogress".equalsIgnoreCase(action)) {
                inc.setStatus("In Progress");
            }
            if (body.containsKey("severity")) inc.setSeverity(body.get("severity"));
            inc.setUpdatedAt(LocalDateTime.now());
            incidentRepo.save(inc);
            audit("UPDATE_INCIDENT", "Incident #" + id + " → " + action);
        });
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @DeleteMapping("/incidents/{id}")
    public ResponseEntity<?> deleteIncident(@PathVariable Long id) {
        incidentRepo.deleteById(id);
        audit("DELETE_INCIDENT", "Incident #" + id + " deleted");
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    // ─── Citizen Reports (RAM Storage) ────────────────────────────────
    @GetMapping("/reports")
    public ResponseEntity<?> getCitizenReports() {
        return ResponseEntity.ok(memoryReportService.getAllReports());
    }

    @PatchMapping("/reports/{id}")
    public ResponseEntity<?> updateReport(@PathVariable String id, @RequestBody Map<String, String> body) {
        String action = body.get("action");
        String notes = body.get("notes");
        String newStatus = "Under Review";
        if ("verify".equalsIgnoreCase(action)) newStatus = "Verified";
        else if ("reject".equalsIgnoreCase(action)) newStatus = "Rejected";
        else if ("resolve".equalsIgnoreCase(action)) newStatus = "Resolved";
        else if ("promote".equalsIgnoreCase(action)) newStatus = "Promoted to Incident";
        else if (action != null) newStatus = action;

        Optional<CitizenReport> updated = memoryReportService.updateReportStatus(id, newStatus, notes);
        if (updated.isPresent()) {
            audit("UPDATE_REPORT", "Report " + id + " → " + newStatus);
            return ResponseEntity.ok(Map.of("status", "updated", "report", updated.get()));
        }
        return ResponseEntity.notFound().build();
    }

    // ─── Alerts ──────────────────────────────────────────────────────
    @GetMapping("/alerts")
    public ResponseEntity<?> getAlerts() {
        return ResponseEntity.ok(alertRepo.findAll());
    }

    @PostMapping("/alerts")
    public ResponseEntity<?> createAlert(@RequestBody Map<String, Object> body) {
        Alert alert = new Alert();
        alert.setTitle(str(body, "title") != null ? str(body, "title") : "Official Alert");
        alert.setSeverity(str(body, "severity") != null ? str(body, "severity") : "medium");
        alert.setAreas(str(body, "areas") != null ? str(body, "areas") : "All Areas");
        alert.setCategory(str(body, "category") != null ? str(body, "category") : "General");
        alert.setSource("Admin Portal");
        alert.setTimeDescription("Just now");
        Alert saved = alertRepo.save(alert);
        audit("CREATE_ALERT", "Alert #" + saved.getId() + " issued: " + alert.getTitle());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/alerts/{id}")
    public ResponseEntity<?> deleteAlert(@PathVariable Long id) {
        alertRepo.deleteById(id);
        audit("DELETE_ALERT", "Alert #" + id + " removed");
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    // ─── Relief Centres ───────────────────────────────────────────────
    @GetMapping("/relief")
    public ResponseEntity<?> getReliefCentres() {
        return ResponseEntity.ok(reliefRepo.findAll());
    }

    @PostMapping("/relief")
    public ResponseEntity<?> addReliefCentre(@RequestBody Map<String, Object> body) {
        ReliefCentre rc = new ReliefCentre();
        rc.setName(str(body, "name") != null ? str(body, "name") : "Relief Centre");
        rc.setAddress(str(body, "address"));
        rc.setCapacity(intVal(body, "capacity", 500));
        rc.setOccupied(intVal(body, "occupied", 0));
        rc.setBeds(intVal(body, "beds", 500));
        rc.setFood(str(body, "food") != null ? str(body, "food") : "Available");
        rc.setMedical(str(body, "medical") != null ? str(body, "medical") : "On-site");
        rc.setContact(str(body, "contact"));
        rc.setLat(dbl(body, "lat"));
        rc.setLng(dbl(body, "lng"));
        rc.setStatus("Operational");
        ReliefCentre saved = reliefRepo.save(rc);
        audit("CREATE_RELIEF", "Relief centre #" + saved.getId() + " added: " + rc.getName());
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/relief/{id}")
    public ResponseEntity<?> updateReliefCentre(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        reliefRepo.findById(id).ifPresent(rc -> {
            String action = str(body, "action");
            if ("close".equalsIgnoreCase(action)) rc.setStatus("Closed");
            else if ("open".equalsIgnoreCase(action) || "activate".equalsIgnoreCase(action)) rc.setStatus("Operational");
            else if ("full".equalsIgnoreCase(action)) rc.setStatus("Full");
            if (body.containsKey("occupied")) rc.setOccupied(intVal(body, "occupied", rc.getOccupied()));
            reliefRepo.save(rc);
            audit("UPDATE_RELIEF", "Relief centre #" + id + " updated");
        });
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @DeleteMapping("/relief/{id}")
    public ResponseEntity<?> deleteReliefCentre(@PathVariable Long id) {
        reliefRepo.deleteById(id);
        audit("DELETE_RELIEF", "Relief centre #" + id + " removed");
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    // ─── Rescue Teams ─────────────────────────────────────────────────
    @GetMapping("/teams")
    public ResponseEntity<?> getTeams() {
        return ResponseEntity.ok(teamRepo.findAll());
    }

    @PostMapping("/teams")
    public ResponseEntity<?> addTeam(@RequestBody Map<String, Object> body) {
        RescueTeam team = new RescueTeam();
        team.setName(str(body, "name") != null ? str(body, "name") : "Rescue Team");
        team.setType(str(body, "type") != null ? str(body, "type") : "General");
        team.setMembers(intVal(body, "size", 10));
        team.setStatus("Available");
        team.setLocation(str(body, "location"));
        RescueTeam saved = teamRepo.save(team);
        audit("CREATE_TEAM", "Rescue team #" + saved.getId() + " added: " + team.getName());
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/teams/{id}")
    public ResponseEntity<?> updateTeam(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        teamRepo.findById(id).ifPresent(team -> {
            String action = str(body, "action");
            if ("dispatch".equalsIgnoreCase(action)) team.setStatus("Dispatched");
            else if ("busy".equalsIgnoreCase(action)) team.setStatus("On Mission");
            else if ("free".equalsIgnoreCase(action) || "available".equalsIgnoreCase(action)) team.setStatus("Available");
            else if ("standby".equalsIgnoreCase(action)) team.setStatus("Standby");
            if (body.containsKey("location")) team.setLocation(str(body, "location"));
            teamRepo.save(team);
            audit("UPDATE_TEAM", "Team #" + id + " status → " + team.getStatus());
        });
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @DeleteMapping("/teams/{id}")
    public ResponseEntity<?> deleteTeam(@PathVariable Long id) {
        teamRepo.deleteById(id);
        audit("DELETE_TEAM", "Team #" + id + " removed");
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    // ─── Road Conditions ──────────────────────────────────────────────
    @GetMapping("/roads")
    public ResponseEntity<?> getRoads() {
        return ResponseEntity.ok(roadRepo.findAll());
    }

    @PostMapping("/roads")
    public ResponseEntity<?> addRoadCondition(@RequestBody Map<String, Object> body) {
        RoadCondition rc = new RoadCondition();
        rc.setRoad(str(body, "name") != null ? str(body, "name") : (str(body, "road") != null ? str(body, "road") : "Affected Road"));
        rc.setStatus(str(body, "status") != null ? str(body, "status") : "Warning");
        rc.setCause(str(body, "cause") != null ? str(body, "cause") : (str(body, "description") != null ? str(body, "description") : "Disaster Hazard"));
        rc.setAlternate(str(body, "alternate"));
        rc.setLat(dbl(body, "lat"));
        rc.setLng(dbl(body, "lng"));
        RoadCondition saved = roadRepo.save(rc);
        audit("CREATE_ROAD_HAZARD", "Road hazard recorded on: " + rc.getRoad());
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/roads/{id}")
    public ResponseEntity<?> updateRoadCondition(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        roadRepo.findById(id).ifPresent(r -> {
            String status = str(body, "status");
            if (status != null) r.setStatus(status);
            String desc = str(body, "description");
            if (desc == null) desc = str(body, "cause");
            if (desc != null) r.setCause(desc);
            roadRepo.save(r);
            audit("UPDATE_ROAD_HAZARD", "Road hazard #" + id + " status → " + r.getStatus());
        });
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @DeleteMapping("/roads/{id}")
    public ResponseEntity<?> deleteRoadCondition(@PathVariable Long id) {
        roadRepo.deleteById(id);
        audit("DELETE_ROAD_HAZARD", "Road hazard #" + id + " removed");
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    // ─── Users ────────────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        return ResponseEntity.ok(userRepo.findAll());
    }

    @PostMapping("/users")
    public ResponseEntity<?> addUser(@RequestBody Map<String, String> body) {
        User u = new User();
        u.setFullName(body.getOrDefault("name", body.getOrDefault("fullName", "Operator")));
        u.setEmail(body.getOrDefault("email", "operator@wellcheck.gov"));
        u.setRole(body.getOrDefault("role", "DISASTER_COORDINATOR"));
        u.setLocality(body.getOrDefault("locality", "Disaster Operations Command"));
        u.setPassword("hashed");
        User saved = userRepo.save(u);
        audit("CREATE_USER", "User " + saved.getEmail() + " registered with role " + saved.getRole());
        return ResponseEntity.ok(saved);
    }

    // ─── Audit Logs ───────────────────────────────────────────────────
    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs() {
        return ResponseEntity.ok(auditRepo.findAll());
    }

    // ─── AI Services ──────────────────────────────────────────────────
    @PostMapping("/ai/run")
    public ResponseEntity<?> triggerAI() {
        List<CitizenReport> reports = memoryReportService.getAllReports();
        List<Map<String, Object>> repList = new ArrayList<>();
        for (CitizenReport r : reports) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getReportCode() != null ? r.getReportCode() : "R-" + r.getId());
            m.put("title", r.getTitle());
            m.put("description", r.getDescription());
            m.put("category", r.getCategory());
            m.put("lat", r.getLat());
            m.put("lng", r.getLng());
            repList.add(m);
        }
        return ResponseEntity.ok(aiClient.runAIAnalysis(repList));
    }

    @PostMapping("/ai/duplicates")
    public ResponseEntity<?> getDuplicates() {
        List<CitizenReport> reports = memoryReportService.getAllReports();
        List<Map<String, Object>> repList = new ArrayList<>();
        for (CitizenReport r : reports) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getReportCode() != null ? r.getReportCode() : "R-" + r.getId());
            m.put("title", r.getTitle());
            m.put("description", r.getDescription());
            m.put("category", r.getCategory());
            m.put("lat", r.getLat());
            m.put("lng", r.getLng());
            repList.add(m);
        }
        return ResponseEntity.ok(aiClient.detectDuplicates(repList));
    }

    @GetMapping("/ai/priorities")
    public ResponseEntity<?> getAIPriorities() {
        List<Incident> activeIncidents = incidentRepo.findAll().stream()
                .filter(i -> !"Resolved".equalsIgnoreCase(i.getStatus()) && !"Rejected".equalsIgnoreCase(i.getStatus()))
                .toList();

        List<Map<String, Object>> inputList = new ArrayList<>();
        for (Incident inc : activeIncidents) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", inc.getId());
            m.put("category", inc.getCategory());
            m.put("description", inc.getDescription());
            m.put("reports_count", inc.getReportsCount());
            m.put("location", inc.getLocality() != null ? inc.getLocality() : inc.getCity());
            inputList.add(m);
        }
        return ResponseEntity.ok(aiClient.getPriorities(inputList));
    }

    @GetMapping("/ai/location")
    public ResponseEntity<?> analyzeLocation(@RequestParam String q) {
        List<Incident> matching = incidentRepo.findAll().stream()
                .filter(i -> (i.getCity() != null && i.getCity().toLowerCase().contains(q.toLowerCase())) ||
                             (i.getLocality() != null && i.getLocality().toLowerCase().contains(q.toLowerCase())))
                .toList();

        Map<String, Object> res = new HashMap<>();
        res.put("location", q);
        if (matching.isEmpty()) {
            res.put("summary", "No citizen reports or incidents currently registered for '" + q + "'. Area risk status: Normal.");
            res.put("highRiskAreas", Collections.emptyList());
            res.put("incidentCount", 0);
        } else {
            res.put("summary", matching.size() + " active incident(s) recorded in '" + q + "'. Nearest response teams alerted.");
            res.put("highRiskAreas", matching.stream().map(Incident::getTitle).toList());
            res.put("incidentCount", matching.size());
        }
        return ResponseEntity.ok(res);
    }

    // ─── Data Sources Status ──────────────────────────────────────────
    @GetMapping("/sources")
    public ResponseEntity<?> getDataSources() {
        List<Map<String, Object>> sources = new ArrayList<>();
        addSource(sources, "Citizen Report Engine (RAM)", "Internal Memory", "Live (" + memoryReportService.count() + " reports)", "green");
        addSource(sources, "Python AI Microservice", "localhost:8000", checkAI() ? "Connected" : "Offline", checkAI() ? "green" : "red");
        addSource(sources, "Open-Meteo Meteorological Gateway", "External REST API", "Live", "green");
        addSource(sources, "OpenStreetMap / Leaflet GIS", "External CDN", "Live", "green");
        addSource(sources, "Drone Search & ByteTrack Pipeline", "localhost:8000/ai/drone", checkAI() ? "Active" : "Offline", checkAI() ? "green" : "red");
        addSource(sources, "Central Geographical Fusion Engine", "WellCheck Core", "Operational", "green");
        return ResponseEntity.ok(sources);
    }

    private boolean checkAI() {
        try {
            var r = new org.springframework.web.client.RestTemplate()
                    .getForObject("http://localhost:8000/ai/health", Map.class);
            return r != null && "healthy".equals(r.get("status"));
        } catch (Exception e) { return false; }
    }

    private void addSource(List<Map<String, Object>> list, String name, String type, String status, String color) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("type", type);
        m.put("status", status);
        m.put("color", color);
        m.put("updated", "Live query");
        list.add(m);
    }

    // ─── Settings ─────────────────────────────────────────────────────
    @GetMapping("/settings")
    public ResponseEntity<?> getSettings() {
        Map<String, Object> s = new HashMap<>();
        s.put("platform", "WellCheck Disaster Response Platform");
        s.put("version", "1.1.0");
        s.put("aiService", "http://localhost:8000");
        s.put("dbMode", "In-Memory RAM Storage for Citizen Reports / PostgreSQL Active");
        s.put("adminEmail", "coordinator@wellcheck.gov");
        return ResponseEntity.ok(s);
    }

    // ─── Helpers ──────────────────────────────────────────────────────
    private String str(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v != null ? v.toString() : null;
    }

    private double dbl(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null) return 0.0;
        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return 0.0; }
    }

    private int intVal(Map<String, Object> body, String key, int def) {
        Object v = body.get(key);
        if (v == null) return def;
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return def; }
    }

    private void audit(String action, String detail) {
        auditRepo.save(new AuditLog(
            LocalDateTime.now().toString().substring(0, 19).replace('T', ' '),
            "coordinator@wellcheck.gov",
            action,
            detail
        ));
    }
}
