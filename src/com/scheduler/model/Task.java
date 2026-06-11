// File: TaskScheduler/src/com/scheduler/model/Task.java
package com.scheduler.model;

import java.util.Date;
import java.util.UUID;

public class Task<T> {
    private String id;
    private String name;
    private T payload;
    private Priority priority;
    private TaskStatus status;
    private Date scheduledTime;
    private Date executedTime;
    private int retryCount;
    private long executionTime;
    
    public Task(String name, T payload, Priority priority, Date scheduledTime) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.payload = payload;
        this.priority = priority;
        this.status = TaskStatus.PENDING;
        this.scheduledTime = scheduledTime;
        this.retryCount = 0;
    }
    
    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public T getPayload() { return payload; }
    public Priority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public Date getScheduledTime() { return scheduledTime; }
    public Date getExecutedTime() { return executedTime; }
    public long getExecutionTime() { return executionTime; }
    public int getRetryCount() { return retryCount; }
    
    // Setters
    public void setStatus(TaskStatus status) { 
        this.status = status; 
    }
    
    public void setExecutedTime(Date executedTime) { 
        this.executedTime = executedTime; 
    }
    
    public void setExecutionTime(long executionTime) { 
        this.executionTime = executionTime; 
    }
    
    public void incrementRetryCount() { 
        this.retryCount++; 
    }
    
    @Override
    public String toString() {
        return "Task{id='" + id + "', name='" + name + "', priority=" + priority + 
               ", status=" + status + ", scheduled=" + scheduledTime + "}";
    }
}