package com.pcia.model;

import java.math.BigDecimal;

public class AffectedTask {
    private int id;
    private int analysisId;
    private int taskId;
    private String impactType;
    private BigDecimal additionalHours;

    private String taskName;
    private String developerName;
    private String status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAnalysisId() { return analysisId; }
    public void setAnalysisId(int analysisId) { this.analysisId = analysisId; }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public String getImpactType() { return impactType; }
    public void setImpactType(String impactType) { this.impactType = impactType; }

    public BigDecimal getAdditionalHours() { return additionalHours; }
    public void setAdditionalHours(BigDecimal additionalHours) { this.additionalHours = additionalHours; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getDeveloperName() { return developerName; }
    public void setDeveloperName(String developerName) { this.developerName = developerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
