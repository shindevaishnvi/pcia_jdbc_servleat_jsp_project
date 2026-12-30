package com.pcia.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class SimulationResult {
    private int resultId;
    private int scenarioId;
    private int predictedDelayDays;
    private BigDecimal predictedCost;
    private BigDecimal riskScore;
    private String resultSummary;
    private Timestamp simulatedAt;

    private String scenarioName;
    private String projectName;
    private int projectId;

    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }

    public int getScenarioId() { return scenarioId; }
    public void setScenarioId(int scenarioId) { this.scenarioId = scenarioId; }

    public int getPredictedDelayDays() { return predictedDelayDays; }
    public void setPredictedDelayDays(int predictedDelayDays) { this.predictedDelayDays = predictedDelayDays; }

    public BigDecimal getPredictedCost() { return predictedCost; }
    public void setPredictedCost(BigDecimal predictedCost) { this.predictedCost = predictedCost; }

    public BigDecimal getRiskScore() { return riskScore; }
    public void setRiskScore(BigDecimal riskScore) { this.riskScore = riskScore; }

    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }

    public Timestamp getSimulatedAt() { return simulatedAt; }
    public void setSimulatedAt(Timestamp simulatedAt) { this.simulatedAt = simulatedAt; }

    public String getScenarioName() { return scenarioName; }
    public void setScenarioName(String scenarioName) { this.scenarioName = scenarioName; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
}
