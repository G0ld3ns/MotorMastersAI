package com.motormasters.MotorMastersAI.history.dto;

import java.time.LocalDateTime;

public class AnalysisHistoryResponse {

    private Long id;
    private String userId;
    private String carMake;
    private String carModel;
    private Integer carYear;
    private String analysisResult;
    private String status;
    private LocalDateTime createdAt;

    public AnalysisHistoryResponse() {}

    public AnalysisHistoryResponse(Long id, String userId, String carMake, String carModel,
                                   Integer carYear, String analysisResult,
                                   String status, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.carMake = carMake;
        this.carModel = carModel;
        this.carYear = carYear;
        this.analysisResult = analysisResult;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCarMake() { return carMake; }
    public void setCarMake(String carMake) { this.carMake = carMake; }

    public String getCarModel() { return carModel; }
    public void setCarModel(String carModel) { this.carModel = carModel; }

    public Integer getCarYear() { return carYear; }
    public void setCarYear(Integer carYear) { this.carYear = carYear; }

    public String getAnalysisResult() { return analysisResult; }
    public void setAnalysisResult(String analysisResult) { this.analysisResult = analysisResult; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}