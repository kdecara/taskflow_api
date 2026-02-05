package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.dto.TaskAnalyticsResponse;
import com.taskflow.taskflow.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/analytics")
    public TaskAnalyticsResponse getAnalytics(@RequestParam(required = false) Long assignedUserId) {
        return analyticsService.getTaskAnalytics(assignedUserId);
    }

    @GetMapping("/high-priority")
    public List<Task> getHighPriorityTasks(@RequestParam(required = false) Long assignedUserId) {
        return analyticsService.getHighPriorityTasksSortedByDueDate(assignedUserId);
    }
}
