// File: TaskScheduler/src/com/scheduler/scheduler/SchedulerEngine.java
package com.scheduler.scheduler;

import com.scheduler.model.*;
import java.util.*;
import java.util.concurrent.*;

public class SchedulerEngine {
    private ScheduledThreadPoolExecutor scheduler;
    private ExecutorService taskExecutor;
    private PriorityBlockingQueue<Task<?>> taskQueue;
    private Map<String, Task<?>> taskMap;
    private volatile boolean isRunning;
    
    public SchedulerEngine(int corePoolSize) {
        this.scheduler = new ScheduledThreadPoolExecutor(1);
        this.taskExecutor = Executors.newFixedThreadPool(corePoolSize);
        this.taskQueue = new PriorityBlockingQueue<Task<?>>(11, new TaskComparator());
        this.taskMap = new ConcurrentHashMap<String, Task<?>>();
        this.isRunning = true;
        
        startQueueProcessor();
    }
    
    private void startQueueProcessor() {
        scheduler.scheduleAtFixedRate(new Runnable() {
            public void run() {
                processDueTasks();
            }
        }, 0, 1, TimeUnit.SECONDS);
    }
    
    private void processDueTasks() {
        if (!isRunning) return;
        
        Date now = new Date();
        List<Task<?>> dueTasks = new ArrayList<Task<?>>();
        
        // Collect due tasks
        while (!taskQueue.isEmpty()) {
            Task<?> task = taskQueue.peek();
            if (task != null && task.getScheduledTime().getTime() <= now.getTime()) {
                dueTasks.add(taskQueue.poll());
            } else {
                break;
            }
        }
        
        // Execute due tasks
        for (final Task<?> task : dueTasks) {
            taskExecutor.submit(new Runnable() {
                public void run() {
                    executeTask(task);
                }
            });
        }
    }
    
    private void executeTask(Task<?> task) {
        if (task.getStatus() == TaskStatus.CANCELLED) {
            return;
        }
        
        task.setStatus(TaskStatus.RUNNING);
        System.out.println("[" + new Date() + "] Executing task: " + task.getName() + 
                         " (Priority: " + task.getPriority() + ")");
        
        long startTime = System.currentTimeMillis();
        try {
            // Simulate task execution based on payload type
            if (task.getPayload() instanceof String) {
                simulateStringTask((String)task.getPayload());
            } else if (task.getPayload() instanceof Integer) {
                simulateIntegerTask((Integer)task.getPayload());
            } else {
                Thread.sleep(100); // Default simulation
            }
            
            task.setStatus(TaskStatus.COMPLETED);
            task.setExecutionTime(System.currentTimeMillis() - startTime);
            task.setExecutedTime(new Date());
            
            System.out.println("[" + new Date() + "] Task completed: " + task.getName() + 
                             " (Time: " + task.getExecutionTime() + "ms)");
        } catch (Exception e) {
            task.setStatus(TaskStatus.FAILED);
            System.err.println("Task failed: " + task.getName() + " - " + e.getMessage());
        }
    }
    
    private void simulateStringTask(String payload) throws InterruptedException {
        System.out.println("  Processing: " + payload);
        Thread.sleep(100);
    }
    
    private void simulateIntegerTask(Integer payload) throws InterruptedException {
        System.out.println("  Calculating: " + payload + " operations");
        Thread.sleep(payload % 100 + 50);
    }
    
    public <T> void scheduleTask(Task<T> task) {
        taskMap.put(task.getId(), task);
        taskQueue.offer(task);
        System.out.println("[" + new Date() + "] Task scheduled: " + task.getName() + 
                         " at " + task.getScheduledTime() + 
                         " (Priority: " + task.getPriority() + ")");
    }
    
    public void cancelTask(String taskId) {
        Task<?> task = taskMap.get(taskId);
        if (task != null && task.getStatus() == TaskStatus.PENDING) {
            task.setStatus(TaskStatus.CANCELLED);
            taskQueue.remove(task);
            System.out.println("[" + new Date() + "] Task cancelled: " + task.getName());
        }
    }
    
    public Task<?> getTaskStatus(String taskId) {
        return taskMap.get(taskId);
    }
    
    public List<Task<?>> getAllTasks() {
        return new ArrayList<Task<?>>(taskMap.values());
    }
    
    public List<Task<?>> getTasksByStatus(TaskStatus status) {
        List<Task<?>> result = new ArrayList<Task<?>>();
        for (Task<?> task : taskMap.values()) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        return result;
    }
    
    public void shutdown() {
        isRunning = false;
        scheduler.shutdown();
        taskExecutor.shutdown();
        try {
            if (!taskExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                taskExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            taskExecutor.shutdownNow();
        }
        System.out.println("Scheduler engine shutdown complete");
    }
    
    // Comparator for priority queue
    private static class TaskComparator implements Comparator<Task<?>> {
        public int compare(Task<?> t1, Task<?> t2) {
            // Higher priority (lower value) and earlier time first
            int priorityCompare = Integer.compare(t1.getPriority().getValue(), 
                                                  t2.getPriority().getValue());
            if (priorityCompare != 0) {
                return priorityCompare;
            }
            return Long.compare(t1.getScheduledTime().getTime(), 
                               t2.getScheduledTime().getTime());
        }
    }
}