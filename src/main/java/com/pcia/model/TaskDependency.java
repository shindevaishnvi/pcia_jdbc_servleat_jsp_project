package com.pcia.model;

public class TaskDependency {
    private int dependencyId;
    private int taskId;
    private int dependsOnTaskId;

    private String taskName;
    private String dependsOnTaskName;
    private String projectName;
    private int projectId;

    public int getDependencyId() { return dependencyId; }
    public void setDependencyId(int dependencyId) { this.dependencyId = dependencyId; }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public int getDependsOnTaskId() { return dependsOnTaskId; }
    public void setDependsOnTaskId(int dependsOnTaskId) { this.dependsOnTaskId = dependsOnTaskId; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getDependsOnTaskName() { return dependsOnTaskName; }
    public void setDependsOnTaskName(String dependsOnTaskName) { this.dependsOnTaskName = dependsOnTaskName; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
}
