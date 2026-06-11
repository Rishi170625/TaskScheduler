// File: TaskScheduler/src/com/scheduler/main/SchedulerMain.java
package com.scheduler.main;

import com.scheduler.model.*;
import com.scheduler.scheduler.SchedulerEngine;
import java.util.Date;

public class SchedulerMain {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Task Scheduler Demo ===\n");
        
        // Create scheduler engine with 3 worker threads
        SchedulerEngine scheduler = new SchedulerEngine(3);
        
        // Schedule different types of tasks
        scheduleTasks(scheduler);
        
        // Wait for tasks to execute
        Thread.sleep(8000);
        
        // Cancel a pending task
        cancelPendingTask(scheduler);
        
        // Display task status
        displayTaskStatus(scheduler);
        
        // Schedule more tasks dynamically
        scheduleDynamicTasks(scheduler);
        
        // Wait a bit more
        Thread.sleep(5000);
        
        // Shutdown scheduler
        scheduler.shutdown();
        
        System.out.println("\nTask Scheduler Demo Completed!");
    }
    
    private static void scheduleTasks(SchedulerEngine scheduler) {
        System.out.println("Scheduling initial tasks...\n");
        
        // Get current time for scheduling
        long now = System.currentTimeMillis();
        
        // Task 1: Database backup (Highest priority, runs in 2 seconds)
        Task<String> backupTask = new Task<String>(
            "Database Backup",
            "Backup user data",
            Priority.HIGHEST,
            new Date(now + 2000)
        );
        scheduler.scheduleTask(backupTask);
        
        // Task 2: Email reports (High priority, runs in 3 seconds)
        Task<String> emailTask = new Task<String>(
            "Send Email Reports",
            "Generate and send daily reports",
            Priority.HIGH,
            new Date(now + 3000)
        );
        scheduler.scheduleTask(emailTask);
        
        // Task 3: Process images (Medium priority, runs in 1 second)
        Task<String> imageTask = new Task<String>(
            "Process Images",
            "Resize and optimize images",
            Priority.MEDIUM,
            new Date(now + 1000)
        );
        scheduler.scheduleTask(imageTask);
        
        // Task 4: Calculate statistics (Medium priority, runs in 4 seconds)
        Task<Integer> statsTask = new Task<Integer>(
            "Calculate Statistics",
            10000,
            Priority.MEDIUM,
            new Date(now + 4000)
        );
        scheduler.scheduleTask(statsTask);
        
        // Task 5: Generate logs (Low priority, runs in 5 seconds)
        Task<String> logTask = new Task<String>(
            "Generate Logs",
            "Create system logs",
            Priority.LOW,
            new Date(now + 5000)
        );
        scheduler.scheduleTask(logTask);
        
        // Task 6: Cleanup temp files (Lowest priority, runs in 6 seconds)
        Task<String> cleanupTask = new Task<String>(
            "Cleanup Temp Files",
            "Remove temporary files",
            Priority.LOWEST,
            new Date(now + 6000)
        );
        scheduler.scheduleTask(cleanupTask);
    }
    
    private static void cancelPendingTask(SchedulerEngine scheduler) {
        System.out.println("\n--- Attempting to cancel a pending task ---");
        
        // Find a pending task to cancel
        for (Task<?> task : scheduler.getAllTasks()) {
            if (task.getStatus() == TaskStatus.PENDING && 
                task.getName().equals("Cleanup Temp Files")) {
                scheduler.cancelTask(task.getId());
                break;
            }
        }
    }
    
    private static void displayTaskStatus(SchedulerEngine scheduler) {
        System.out.println("\n=== Task Status Report ===");
        
        System.out.println("\nAll Tasks:");
        for (Task<?> task : scheduler.getAllTasks()) {
            System.out.printf("  %-25s | %-10s | Priority: %-8s | Time: %dms%n",
                task.getName(),
                task.getStatus(),
                task.getPriority(),
                task.getExecutionTime()
            );
        }
        
        System.out.println("\nCompleted Tasks:");
        for (Task<?> task : scheduler.getTasksByStatus(TaskStatus.COMPLETED)) {
            System.out.printf("  %-25s - Completed in %dms%n", 
                task.getName(), task.getExecutionTime());
        }
        
        System.out.println("\nPending Tasks:");
        for (Task<?> task : scheduler.getTasksByStatus(TaskStatus.PENDING)) {
            System.out.printf("  %-25s - Scheduled at: %s%n", 
                task.getName(), task.getScheduledTime());
        }
        
        System.out.println("\nFailed Tasks:");
        for (Task<?> task : scheduler.getTasksByStatus(TaskStatus.FAILED)) {
            System.out.printf("  %-25s - Failed%n", task.getName());
        }
        
        System.out.println("\nCancelled Tasks:");
        for (Task<?> task : scheduler.getTasksByStatus(TaskStatus.CANCELLED)) {
            System.out.printf("  %-25s - Cancelled%n", task.getName());
        }
    }
    
    private static void scheduleDynamicTasks(SchedulerEngine scheduler) {
        System.out.println("\n=== Scheduling Dynamic Tasks ===");
        
        long now = System.currentTimeMillis();
        
        // Schedule multiple tasks with different priorities using array
        String[] taskNames = {
            "Cache Refresh",
            "Health Check", 
            "Metrics Collection",
            "Alert Monitoring",
            "Data Sync"
        };
        
        Priority[] priorities = {
            Priority.HIGH,
            Priority.HIGHEST,
            Priority.MEDIUM,
            Priority.LOW,
            Priority.MEDIUM
        };
        
        // Using enhanced for-loop to schedule tasks
        for (int i = 0; i < taskNames.length; i++) {
            Task<String> task = new Task<String>(
                taskNames[i],
                "Dynamic task execution",
                priorities[i],
                new Date(now + (i + 1) * 1000 + 7000) // Schedule after previous tasks
            );
            scheduler.scheduleTask(task);
            System.out.println("  Scheduled: " + taskNames[i] + 
                             " with " + priorities[i] + " priority");
        }
    }
}