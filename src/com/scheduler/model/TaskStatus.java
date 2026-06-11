// File: TaskScheduler/src/com/scheduler/model/TaskStatus.java
package com.scheduler.model;

public enum TaskStatus {
    PENDING("Pending"),
    RUNNING("Running"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled");
    
    private String displayName;
    
    private TaskStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() { 
        return displayName; 
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}