package com.barnabus.mesh.gateway.api.dto;

import com.barnabus.mesh.gateway.api.TaskStatus;

public class TaskDto {
    private String id;
    private TaskStatus status;
    private String createdAt;
    private String updatedAt;
    private String correlationId;
    private Integer progress;
    private String results;
    private String[] auditRefs;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }
    public String getResults() { return results; }
    public void setResults(String results) { this.results = results; }
    public String[] getAuditRefs() { return auditRefs; }
    public void setAuditRefs(String[] auditRefs) { this.auditRefs = auditRefs; }
}


