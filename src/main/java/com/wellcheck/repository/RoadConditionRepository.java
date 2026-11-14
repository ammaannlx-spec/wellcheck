package com.wellcheck.repository;

import com.wellcheck.model.RoadCondition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadConditionRepository extends JpaRepository<RoadCondition, Long> {
}
