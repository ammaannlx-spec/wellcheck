package com.wellcheck.repository;

import com.wellcheck.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByStatusNot(String status);
    List<Incident> findBySeverity(String severity);
}
