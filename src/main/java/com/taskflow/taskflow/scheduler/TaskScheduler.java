package com.taskflow.taskflow.scheduler;

import com.taskflow.taskflow.domain.AuditLog;
import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.repositories.TaskRepository;
import com.taskflow.taskflow.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Component
public class TaskScheduler {

    private static final Logger log = LoggerFactory.getLogger(TaskScheduler.class);

    private final TaskRepository taskRepository;
    private final AuditLogService auditLogService;

    public TaskScheduler(TaskRepository taskRepository, AuditLogService auditLogService) {
        this.taskRepository = taskRepository;
        this.auditLogService = auditLogService;
    }

    // Run every 60 seconds
    @Scheduled(fixedRate = 60000)
    public void updateOverdueTasks() {
        log.info("Running scheduled task to update overdue tasks");

        List<Task> allTasks = taskRepository.findAll();

        // Find overdue tasks that are not done
        List<Task> overdueTasks = allTasks.stream()
            .filter(task -> task.getDueDate() != null)
            .filter(task -> task.getDueDate().isBefore(LocalDate.now()))
            .filter(task -> task.getStatus() != Task.Status.DONE)
            .toList();

        // Update overdue tasks
        overdueTasks.forEach(task -> {
            task.setStatus(Task.Status.TODO);
            task.setUpdatedAt(Instant.now());
            taskRepository.save(task);

            // Log asynchronously
            auditLogService.logEvent(
                AuditLog.EventType.TASK_AUTO_EXPIRED,
                "Task marked as overdue: " + task.getTitle()
            );
        });

        if (!overdueTasks.isEmpty()) {
            log.info("Updated {} overdue tasks", overdueTasks.size());
        }
    }
}
