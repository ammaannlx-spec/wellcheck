package com.wellcheck.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/aerial")
public class AerialSearchController {

    @Value("${wellcheck.ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/health")
    public ResponseEntity<?> getAIHealth() {
        try {
            Map<?, ?> res = restTemplate.getForObject(aiServiceUrl + "/ai/health", Map.class);
            return ResponseEntity.ok(res != null ? res : Map.of("status", "unknown"));
        } catch (Exception ex) {
            return ResponseEntity.ok(Map.of("status", "offline", "error", ex.getMessage()));
        }
    }

    // List all drone missions
    @GetMapping("/missions")
    public ResponseEntity<?> getMissions() {
        try {
            List<?> res = restTemplate.getForObject(aiServiceUrl + "/ai/drone/missions", List.class);
            return ResponseEntity.ok(res != null ? res : Collections.emptyList());
        } catch (Exception ex) {
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    // Get specific mission status
    @GetMapping("/missions/{id}/status")
    public ResponseEntity<?> getMissionStatus(@PathVariable String id) {
        try {
            Map<?, ?> res = restTemplate.getForObject(aiServiceUrl + "/ai/drone/mission/" + id + "/status", Map.class);
            return ResponseEntity.ok(res != null ? res : Map.of("error", "Not found"));
        } catch (org.springframework.web.client.HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", ex.getMessage()));
        }
    }

    // Get specific mission results (all tracks, frames, telemetry)
    @GetMapping({"/missions/{id}", "/missions/{id}/results"})
    public ResponseEntity<?> getMissionResults(@PathVariable String id) {
        try {
            Map<?, ?> res = restTemplate.getForObject(aiServiceUrl + "/ai/drone/mission/" + id + "/results", Map.class);
            return ResponseEntity.ok(res != null ? res : Map.of("error", "Not found"));
        } catch (org.springframework.web.client.HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", ex.getMessage()));
        }
    }

    // Candidate review action: verify, reject, false_positive, rescue
    @PostMapping("/missions/{id}/action")
    public ResponseEntity<?> actionCandidate(
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            Map<?, ?> res = restTemplate.postForObject(aiServiceUrl + "/ai/drone/mission/" + id + "/action", entity, Map.class);
            return ResponseEntity.ok(res != null ? res : Map.of("status", "success"));
        } catch (org.springframework.web.client.HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", ex.getMessage()));
        }
    }

    // Proxy annotated frame image
    @GetMapping("/missions/{id}/frames/{filename}")
    public ResponseEntity<byte[]> getMissionFrame(
            @PathVariable String id,
            @PathVariable String filename
    ) {
        try {
            byte[] imageBytes = restTemplate.getForObject(
                    aiServiceUrl + "/ai/drone/mission/" + id + "/frames/" + filename,
                    byte[].class
            );
            if (imageBytes != null && imageBytes.length > 0) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.IMAGE_JPEG);
                return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // All detections across all missions for maps / intelligence fusion
    @GetMapping("/detections")
    public ResponseEntity<?> getAllDetections() {
        try {
            List<?> missions = restTemplate.getForObject(aiServiceUrl + "/ai/drone/missions", List.class);
            List<Map<String, Object>> allTracks = new ArrayList<>();
            if (missions != null) {
                for (Object mObj : missions) {
                    if (mObj instanceof Map<?, ?> mMap) {
                        String mId = (String) mMap.get("mission_id");
                        if (mId != null) {
                            try {
                                Map<?, ?> res = restTemplate.getForObject(aiServiceUrl + "/ai/drone/mission/" + mId + "/results", Map.class);
                                if (res != null && res.containsKey("unique_tracks")) {
                                    List<?> tracks = (List<?>) res.get("unique_tracks");
                                    for (Object t : tracks) {
                                        if (t instanceof Map<?, ?> tMap) {
                                            Map<String, Object> copy = new HashMap<>();
                                            tMap.forEach((k, v) -> copy.put(String.valueOf(k), v));
                                            copy.put("mission_id", mId);
                                            copy.put("mission_name", mMap.get("name"));
                                            allTracks.add(copy);
                                        }
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }
            return ResponseEntity.ok(allTracks);
        } catch (Exception ex) {
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    // Upload drone prerecorded video or aerial image for async mission processing
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadDroneMedia(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String telemetry
    ) {
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename() != null ? file.getOriginalFilename() : "drone_media.mp4";
                }
            });

            if (name != null && !name.isBlank()) {
                body.add("name", name);
            } else {
                body.add("name", "Drone Recon Flight - " + file.getOriginalFilename());
            }

            if (description != null && !description.isBlank()) {
                body.add("description", description);
            }

            if (telemetry != null && !telemetry.isBlank()) {
                body.add("telemetry_json", telemetry);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            Map<?, ?> resp = restTemplate.postForObject(
                    aiServiceUrl + "/ai/drone/upload-mission",
                    requestEntity,
                    Map.class
            );
            return ResponseEntity.ok(resp != null ? resp : Collections.emptyMap());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to forward media to AI pipeline: " + ex.getMessage()));
        }
    }
}
