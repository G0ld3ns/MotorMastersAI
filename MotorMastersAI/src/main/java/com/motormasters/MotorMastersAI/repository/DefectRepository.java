package com.motormasters.MotorMastersAI.repository;

import com.motormasters.MotorMastersAI.model.DefectResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DefectRepository extends JpaRepository<DefectResult, String> {
    List<DefectResult> findByRequestId(String requestId);
}