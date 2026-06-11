// File: TaskScheduler/src/com/scheduler/scheduler/TaskExecutor.java
package com.scheduler.scheduler;

import com.scheduler.model.Task;
import com.scheduler.model.Priority;
import java.util.concurrent.*;

public class TaskExecutor {
    private ExecutorService executorService;
    
    public TaskExecutor(int threadCount) {
        this.executorService = Executors.newFixedThreadPool(threadCount);
    }
    
    public void executeTask(Task<?> task) {
        executorService.submit(new Runnable() {
            public void run() {
                long startTime = System.currentTimeMillis();
                System.out.println("[" + Thread.currentThread().getName() + "] Executing: " + 
                                 task.getName());
                
                try {
                    long executionTime = calculateExecutionTime(task.getPriority());
                    Thread.sleep(executionTime);
                    
                    long elapsed = System.currentTimeMillis() - startTime;
                    System.out.println("[" + Thread.currentThread().getName() + "] Completed: " + 
                                     task.getName() + " in " + elapsed + "ms");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Task interrupted: " + task.getName());
                }
            }
        });
    }
    
    private long calculateExecutionTime(Priority priority) {
        switch (priority) {
            case HIGHEST: return 50;
            case HIGH: return 100;
            case MEDIUM: return 200;
            case LOW: return 500;
            case LOWEST: return 1000;
            default: return 200;
        }
    }
    
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }
}