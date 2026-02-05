package com.taskflow.taskflow.service;

import com.taskflow.taskflow.domain.AuditLog;
import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.domain.User;
import com.taskflow.taskflow.dto.CreateTaskRequest;
import com.taskflow.taskflow.exception.ResourceNotFoundException;
import com.taskflow.taskflow.repositories.TaskRepository;
import com.taskflow.taskflow.repositories.UserRepository;
import com.taskflow.taskflow.util.TaskPredicates;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TaskService {

    // Constructor injection (RECOMMENDED - immutable, testable)
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository, AuditLogService auditLogService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    public Task createTask(CreateTaskRequest request) {
        // Use Predicate validation before saving
        if (!TaskPredicates.isValidTask.test(request)) {
            throw new IllegalArgumentException("Invalid task data");
        }

        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setStatus(Task.Status.TODO);
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());

        // Assign user
        User user = userRepository.findById(request.assignedUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        task.setAssignedTo(user);

        Task saved = taskRepository.save(task);

        // Async audit logging
        auditLogService.logEvent(AuditLog.EventType.TASK_CREATED, "Task created: " + saved.getTitle());

        return saved;
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    public Task updateTaskStatus(Long id, Task.Status status) {
        Task task = getTaskById(id);
        task.setStatus(status);
        task.setUpdatedAt(Instant.now());
        Task updated = taskRepository.save(task);

        // Async audit logging
        auditLogService.logEvent(AuditLog.EventType.TASK_UPDATED, "Task status updated: " + updated.getTitle() + " -> " + status);

        return updated;
    }

    public List<Task> getTasksByUserId(Long userId) {
        return taskRepository.findByAssignedToId(userId);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
}
