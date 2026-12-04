package com.motormasters.MotorMastersAI.repository;

import com.motormasters.MotorMastersAI.model.ScenarioResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ScenarioRepository extends JpaRepository<ScenarioResult, Long> {
    List<ScenarioResult> findByRequestId(String requestId);
    Optional<ScenarioResult> findByCalculationId(String calculationId);
}