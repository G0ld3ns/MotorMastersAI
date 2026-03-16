package com.motormastersai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.motormastersai.model.AnalysisRequest;

public interface AnalysisRepository extends JpaRepository<AnalysisRequest, Long> {
}