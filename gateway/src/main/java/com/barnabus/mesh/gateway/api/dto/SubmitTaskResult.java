package com.barnabus.mesh.gateway.api.dto;

import com.barnabus.mesh.gateway.api.TaskStatus;

public class SubmitTaskResult {
    private String id;
    private String correlationId;
    private TaskStatus status;

    public SubmitTaskResult() {}
    public SubmitTaskResult(String id, String correlationId, TaskStatus status) {
        this.id = id;
        this.correlationId = correlationId;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
}


