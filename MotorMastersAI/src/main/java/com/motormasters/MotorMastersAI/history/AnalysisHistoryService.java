package com.motormasters.MotorMastersAI.history;

import com.motormasters.MotorMastersAI.history.dto.AnalysisHistoryResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalysisHistoryService {

    private final AnalysisHistoryRepository repository;

    public AnalysisHistoryService(AnalysisHistoryRepository repository) {
        this.repository = repository;
    }

    // Get all analyses for a user
    public List<AnalysisHistoryResponse> getHistoryByUser(String userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Get single analysis by id
    public AnalysisHistoryResponse getById(Long id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Analizė nerasta: " + id));
    }

    // Save a new analysis (hardcoded demo data for now)
    public AnalysisHistory saveHardcoded() {
        AnalysisHistory history = new AnalysisHistory();
        history.setUserId("user-001");
        history.setCarMake("Toyota");
        history.setCarModel("Corolla");
        history.setCarYear(2018);
        history.setAnalysisResult("Rasta defektų: rūdys, įbrėžimai");
        history.setStatus("COMPLETED");
        history.setCreatedAt(LocalDateTime.now());
        return repository.save(history);
    }

    private AnalysisHistoryResponse toResponse(AnalysisHistory h) {
        return new AnalysisHistoryResponse(
                h.getId(),
                h.getUserId(),
                h.getCarMake(),
                h.getCarModel(),
                h.getCarYear(),
                h.getAnalysisResult(),
                h.getStatus(),
                h.getCreatedAt()
        );
    }
}