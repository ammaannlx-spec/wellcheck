package com.wellcheck.service;

import com.wellcheck.model.CitizenReport;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-Memory RAM Storage for Citizen Problem Reports.
 * As specified in Project Requirement Section 8:
 * "For this development phase, save submitted reports in the Java application's memory instead of PostgreSQL.
 *  Use a thread-safe in-memory repository, such as ConcurrentHashMap.
 *  Reports should remain accessible during the lifetime of the running backend process.
 *  Reports will disappear after application restart."
 */
@Service
public class InMemoryCitizenReportService {

    private final Map<String, CitizenReport> reports = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1000);

    public CitizenReport createReport(CitizenReport report) {
        long nextId = idSequence.incrementAndGet();
        String reportCode = "WC-" + nextId;

        report.setId(nextId - 1000);
        report.setReportCode(reportCode);
        if (report.getStatus() == null || report.getStatus().isBlank()) {
            report.setStatus("Submitted");
        }
        if (report.getSource() == null || report.getSource().isBlank()) {
            report.setSource("Citizen Web Portal");
        }
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());

        reports.put(reportCode, report);
        // Also map by numeric id for backward compatibility
        reports.put(String.valueOf(report.getId()), report);

        return report;
    }

    public List<CitizenReport> getAllReports() {
        // Return unique reports sorted newest first
        Set<CitizenReport> uniqueReports = new LinkedHashSet<>(reports.values());
        List<CitizenReport> list = new ArrayList<>(uniqueReports);
        list.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return list;
    }

    public Optional<CitizenReport> getReportById(String idOrCode) {
        if (idOrCode == null) return Optional.empty();
        String key = idOrCode.trim();
        if (reports.containsKey(key)) {
            return Optional.of(reports.get(key));
        }
        if (!key.startsWith("WC-")) {
            String wcKey = "WC-" + (1000 + Long.parseLong(key));
            if (reports.containsKey(wcKey)) {
                return Optional.of(reports.get(wcKey));
            }
        } else {
            String numKey = String.valueOf(Long.parseLong(key.replace("WC-", "")) - 1000);
            if (reports.containsKey(numKey)) {
                return Optional.of(reports.get(numKey));
            }
        }
        return Optional.empty();
    }

    public List<CitizenReport> getMyReports(String email) {
        if (email == null || email.isBlank()) {
            return getAllReports();
        }
        return getAllReports().stream()
                .filter(r -> email.equalsIgnoreCase(r.getReportedBy()))
                .toList();
    }

    public Optional<CitizenReport> updateReportStatus(String idOrCode, String status, String adminNotes) {
        Optional<CitizenReport> opt = getReportById(idOrCode);
        if (opt.isPresent()) {
            CitizenReport rep = opt.get();
            rep.setStatus(status);
            if (adminNotes != null) {
                rep.setAdminNotes(adminNotes);
            }
            rep.setUpdatedAt(LocalDateTime.now());
            reports.put(rep.getReportCode(), rep);
            reports.put(String.valueOf(rep.getId()), rep);
            return Optional.of(rep);
        }
        return Optional.empty();
    }

    public int count() {
        Set<CitizenReport> unique = new HashSet<>(reports.values());
        return unique.size();
    }

    public void clearAll() {
        reports.clear();
        idSequence.set(1000);
    }
}
