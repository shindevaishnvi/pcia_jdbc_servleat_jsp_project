package com.pcia.model;

public class Risk {
    private int riskId;
    private int projectId;
    private Integer analysisId;
    private String riskTitle;
    private String description;
    private int probability;
    private int impactScore;
    private int riskScore;
    private String riskLevel;
    private String mitigationPlan;

    private String projectName;

    public int getRiskId() { return riskId; }
    public void setRiskId(int riskId) { this.riskId = riskId; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public Integer getAnalysisId() { return analysisId; }
    public void setAnalysisId(Integer analysisId) { this.analysisId = analysisId; }

    public String getRiskTitle() { return riskTitle; }
    public void setRiskTitle(String riskTitle) { this.riskTitle = riskTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getProbability() { return probability; }
    public void setProbability(int probability) { this.probability = probability; }

    public int getImpactScore() { return impactScore; }
    public void setImpactScore(int impactScore) { this.impactScore = impactScore; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getMitigationPlan() { return mitigationPlan; }
    public void setMitigationPlan(String mitigationPlan) { this.mitigationPlan = mitigationPlan; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
}
