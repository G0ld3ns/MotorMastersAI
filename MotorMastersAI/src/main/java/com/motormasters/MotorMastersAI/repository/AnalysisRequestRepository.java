package com.motormasters.MotorMastersAI.repository;


import com.motormasters.MotorMastersAI.entity.AnalysisRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisRequestRepository extends JpaRepository<AnalysisRequest, String> {
}