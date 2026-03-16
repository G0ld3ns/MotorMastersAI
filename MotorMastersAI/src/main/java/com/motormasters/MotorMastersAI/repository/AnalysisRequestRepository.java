package com.motormasters.MotorMastersAI.repository;

import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisRequestRepository extends JpaRepository<AnalysisRequest, UUID> {
    List<AnalysisRequest> findByUser_UserIdOrderByCreatedAtDesc(UUID userId);
}