package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.dto.CreateTaskRequest;
import com.taskflow.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    // Constructor injection
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public Task createTask(@Valid @RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PutMapping("/{id}/status")
    public Task updateTaskStatus(@PathVariable Long id, @RequestParam Task.Status status) {
        return taskService.updateTaskStatus(id, status);
    }

    @GetMapping
    public List<Task> getTasksByUserId(@RequestParam Long assignedUserId) {
        return taskService.getTasksByUserId(assignedUserId);
    }
}
