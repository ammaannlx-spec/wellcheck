package com.wellcheck.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "wc_audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String timeDescription;
    private String username;
    private String action;
    private String details;
    private LocalDateTime timestamp = LocalDateTime.now();

    public AuditLog() {}
    public AuditLog(String timeDescription, String username, String action, String details) {
        this.timeDescription = timeDescription;
        this.username = username;
        this.action = action;
        this.details = details;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTimeDescription() { return timeDescription; }
    public void setTimeDescription(String timeDescription) { this.timeDescription = timeDescription; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
