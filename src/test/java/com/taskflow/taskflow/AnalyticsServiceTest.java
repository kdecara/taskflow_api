package com.taskflow.taskflow;

import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.dto.TaskAnalyticsResponse;
import com.taskflow.taskflow.repositories.TaskRepository;
import com.taskflow.taskflow.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnalyticsServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testStreamAnalytics_countsCorrectly() {
        // Test 2: Stream analytics correctness - counts by status and priority
        Task task1 = createTask("Task 1", Task.Status.TODO, Task.Priority.HIGH);
        Task task2 = createTask("Task 2", Task.Status.IN_PROGRESS, Task.Priority.MEDIUM);
        Task task3 = createTask("Task 3", Task.Status.TODO, Task.Priority.HIGH);
        Task task4 = createTask("Task 4", Task.Status.DONE, Task.Priority.LOW);

        when(taskRepository.findAll()).thenReturn(Arrays.asList(task1, task2, task3, task4));

        TaskAnalyticsResponse analytics = analyticsService.getTaskAnalytics(null);

        assertEquals(4, analytics.totalTasks());
        assertEquals(2, analytics.countByStatus().get("TODO"));
        assertEquals(1, analytics.countByStatus().get("IN_PROGRESS"));
        assertEquals(1, analytics.countByStatus().get("DONE"));
        assertEquals(2, analytics.countByPriority().get("HIGH"));
        assertEquals(1, analytics.countByPriority().get("MEDIUM"));
        assertEquals(1, analytics.countByPriority().get("LOW"));
    }

    @Test
    void testHighPriorityTasksFiltering() {
        Task task1 = createTask("Task 1", Task.Status.TODO, Task.Priority.HIGH);
        Task task2 = createTask("Task 2", Task.Status.IN_PROGRESS, Task.Priority.MEDIUM);
        Task task3 = createTask("Task 3", Task.Status.TODO, Task.Priority.HIGH);
        Task task4 = createTask("Task 4", Task.Status.DONE, Task.Priority.HIGH);

        when(taskRepository.findAll()).thenReturn(Arrays.asList(task1, task2, task3, task4));

        List<Task> highPriorityTasks = analyticsService.getHighPriorityTasksSortedByDueDate(null);

        // Should only return HIGH priority tasks that are not DONE
        assertEquals(2, highPriorityTasks.size());
        assertTrue(highPriorityTasks.stream().allMatch(t -> t.getPriority() == Task.Priority.HIGH));
        assertTrue(highPriorityTasks.stream().noneMatch(t -> t.getStatus() == Task.Status.DONE));
    }

    private Task createTask(String title, Task.Status status, Task.Priority priority) {
        Task task = new Task();
        task.setTitle(title);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(LocalDate.now().plusDays(5));
        return task;
    }
}
