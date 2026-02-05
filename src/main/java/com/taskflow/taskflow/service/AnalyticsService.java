package com.taskflow.taskflow.service;

import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.dto.TaskAnalyticsResponse;
import com.taskflow.taskflow.repositories.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final TaskRepository taskRepository;

    public AnalyticsService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskAnalyticsResponse getTaskAnalytics(Long userId) {
        List<Task> tasks = userId != null 
            ? taskRepository.findByAssignedToId(userId)
            : taskRepository.findAll();

        // Use Stream API - no loops allowed
        long totalTasks = tasks.size();

        // Count by status using streams
        Map<String, Long> countByStatus = tasks.stream()
            .collect(Collectors.groupingBy(
                task -> task.getStatus().name(),
                Collectors.counting()
            ));

        // Count by priority using streams
        Map<String, Long> countByPriority = tasks.stream()
            .collect(Collectors.groupingBy(
                task -> task.getPriority().name(),
                Collectors.counting()
            ));

        // Find nearest due date using streams
        LocalDate nearestDueDate = tasks.stream()
            .map(Task::getDueDate)
            .filter(date -> date != null)
            .min(LocalDate::compareTo)
            .orElse(null);

        return new TaskAnalyticsResponse(
            totalTasks,
            countByStatus,
            countByPriority,
            nearestDueDate
        );
    }

    // Second Streams usage - filter and sort tasks
    public List<Task> getHighPriorityTasksSortedByDueDate(Long userId) {
        List<Task> tasks = userId != null 
            ? taskRepository.findByAssignedToId(userId)
            : taskRepository.findAll();

        // Use Stream API to filter high priority and sort by due date
        return tasks.stream()
            .filter(task -> task.getPriority() == Task.Priority.HIGH)
            .filter(task -> task.getStatus() != Task.Status.DONE)
            .sorted((t1, t2) -> {
                if (t1.getDueDate() == null && t2.getDueDate() == null) return 0;
                if (t1.getDueDate() == null) return 1;
                if (t2.getDueDate() == null) return -1;
                return t1.getDueDate().compareTo(t2.getDueDate());
            })
            .collect(Collectors.toList());
    }
}
