package com.motormasters.MotorMastersAI.repository;


import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnalysisRequestRepository extends JpaRepository<AnalysisRequest, String> {
    Optional<AnalysisRequest> findByRequestId(String requestId);
}