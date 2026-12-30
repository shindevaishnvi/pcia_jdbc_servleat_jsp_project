package com.pcia.model;

import java.math.BigDecimal;
import java.sql.Date;

public class ScenarioChange {
    private int id;
    private int scenarioId;
    private int taskId;
    private BigDecimal proposedHours;
    private Date proposedDueDate;
    private String proposedStatus;
    private String taskName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getScenarioId() { return scenarioId; }
    public void setScenarioId(int scenarioId) { this.scenarioId = scenarioId; }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public BigDecimal getProposedHours() { return proposedHours; }
    public void setProposedHours(BigDecimal proposedHours) { this.proposedHours = proposedHours; }

    public Date getProposedDueDate() { return proposedDueDate; }
    public void setProposedDueDate(Date proposedDueDate) { this.proposedDueDate = proposedDueDate; }

    public String getProposedStatus() { return proposedStatus; }
    public void setProposedStatus(String proposedStatus) { this.proposedStatus = proposedStatus; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }
}
