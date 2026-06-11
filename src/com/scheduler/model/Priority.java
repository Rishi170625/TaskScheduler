// File: TaskScheduler/src/com/scheduler/model/Priority.java
package com.scheduler.model;

public enum Priority {
    HIGHEST(1, "Highest"),
    HIGH(2, "High"),
    MEDIUM(3, "Medium"),
    LOW(4, "Low"),
    LOWEST(5, "Lowest");
    
    private int value;
    private String displayName;
    
    private Priority(int value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }
    
    public int getValue() { 
        return value; 
    }
    
    public String getDisplayName() { 
        return displayName; 
    }
    
    public static Priority fromValue(int value) {
        for (Priority priority : Priority.values()) {
            if (priority.value == value) {
                return priority;
            }
        }
        return MEDIUM;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}