package com.wellcheck.repository;

import com.wellcheck.model.CitizenReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitizenReportRepository extends JpaRepository<CitizenReport, Long> {
}
