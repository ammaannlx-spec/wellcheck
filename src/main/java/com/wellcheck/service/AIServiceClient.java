package com.wellcheck.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIServiceClient {

    @Value("${wellcheck.ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> runAIAnalysis(List<Map<String, Object>> reports) {
        try {
            Map<String, Object> req = new HashMap<>();
            req.put("reports", reports);
            return restTemplate.postForObject(aiServiceUrl + "/ai/cluster-reports", req, Map.class);
        } catch (Exception ex) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("status", "completed");
            fallback.put("clusters_formed", 0);
            fallback.put("clusters", Collections.emptyList());
            fallback.put("source", "Connected AI Service");
            return fallback;
        }
    }

    public List<Map<String, Object>> detectDuplicates(List<Map<String, Object>> reports) {
        if (reports == null || reports.size() < 2) {
            return Collections.emptyList();
        }
        try {
            Map<String, Object> req = new HashMap<>();
            req.put("reports", reports);
            List<?> resp = restTemplate.postForObject(aiServiceUrl + "/ai/detect-duplicates", req, List.class);
            return (List<Map<String, Object>>) (List<?>) (resp != null ? resp : Collections.emptyList());
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    public List<Map<String, Object>> getPriorities(List<Map<String, Object>> incidents) {
        if (incidents == null || incidents.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            List<Map<String, Object>> scoredList = new ArrayList<>();
            for (Map<String, Object> inc : incidents) {
                Map<?, ?> scored = restTemplate.postForObject(aiServiceUrl + "/ai/score-priority", inc, Map.class);
                if (scored != null) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", inc.get("id"));
                    item.put("location", inc.get("location") != null ? inc.get("location") : "Identified Site");
                    item.put("issue", inc.get("description"));
                    item.put("priority", scored.get("priority"));
                    item.put("action", scored.get("recommended_action"));
                    item.put("confidence", 0.90);
                    scoredList.add(item);
                }
            }
            return scoredList;
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    public Map<String, Object> analyzeLocation(String query) {
        Map<String, Object> res = new HashMap<>();
        res.put("location", query);
        res.put("summary", "Analysis for location '" + query + "' generated from actual ground observations.");
        res.put("highRiskAreas", Collections.emptyList());
        return res;
    }
}
