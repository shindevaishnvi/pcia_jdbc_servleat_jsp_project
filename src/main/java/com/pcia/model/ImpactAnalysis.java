package com.pcia.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class ImpactAnalysis {
    private int analysisId;
    private int changeId;
    private int analyzedBy;
    private int totalAffectedTasks;
    private int estimatedDelayDays;
    private BigDecimal estimatedCost;
    private String riskLevel;
    private Timestamp analysisDate;

    private String changeTitle;
    private String projectName;
    private int projectId;
    private String analyzedByName;

    public int getAnalysisId() { return analysisId; }
    public void setAnalysisId(int analysisId) { this.analysisId = analysisId; }

    public int getChangeId() { return changeId; }
    public void setChangeId(int changeId) { this.changeId = changeId; }

    public int getAnalyzedBy() { return analyzedBy; }
    public void setAnalyzedBy(int analyzedBy) { this.analyzedBy = analyzedBy; }

    public int getTotalAffectedTasks() { return totalAffectedTasks; }
    public void setTotalAffectedTasks(int totalAffectedTasks) { this.totalAffectedTasks = totalAffectedTasks; }

    public int getEstimatedDelayDays() { return estimatedDelayDays; }
    public void setEstimatedDelayDays(int estimatedDelayDays) { this.estimatedDelayDays = estimatedDelayDays; }

    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public Timestamp getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(Timestamp analysisDate) { this.analysisDate = analysisDate; }

    public String getChangeTitle() { return changeTitle; }
    public void setChangeTitle(String changeTitle) { this.changeTitle = changeTitle; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getAnalyzedByName() { return analyzedByName; }
    public void setAnalyzedByName(String analyzedByName) { this.analyzedByName = analyzedByName; }
}
