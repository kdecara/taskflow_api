package com.taskflow.taskflow;

import com.taskflow.taskflow.domain.AuditLog;
import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.repositories.TaskRepository;
import com.taskflow.taskflow.scheduler.TaskScheduler;
import com.taskflow.taskflow.service.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

class TaskSchedulerTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private TaskScheduler taskScheduler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testScheduledJob_updatesOverdueTasks() {
        // Test 3: Scheduled job behavior - overdue tasks get updated
        Task overdueTask1 = new Task();
        overdueTask1.setTitle("Overdue Task 1");
        overdueTask1.setDueDate(LocalDate.now().minusDays(5));
        overdueTask1.setStatus(Task.Status.IN_PROGRESS);

        Task overdueTask2 = new Task();
        overdueTask2.setTitle("Overdue Task 2");
        overdueTask2.setDueDate(LocalDate.now().minusDays(1));
        overdueTask2.setStatus(Task.Status.TODO);

        Task doneTask = new Task();
        doneTask.setTitle("Done Task");
        doneTask.setDueDate(LocalDate.now().minusDays(2));
        doneTask.setStatus(Task.Status.DONE);

        Task futureTask = new Task();
        futureTask.setTitle("Future Task");
        futureTask.setDueDate(LocalDate.now().plusDays(5));
        futureTask.setStatus(Task.Status.TODO);

        List<Task> allTasks = Arrays.asList(overdueTask1, overdueTask2, doneTask, futureTask);
        when(taskRepository.findAll()).thenReturn(allTasks);

        taskScheduler.updateOverdueTasks();

        // Verify that overdue tasks were saved (2 overdue tasks that are not DONE)
        verify(taskRepository, times(2)).save(any(Task.class));

        // Verify that audit logs were created for overdue tasks
        verify(auditLogService, times(2)).logEvent(eq(AuditLog.EventType.TASK_AUTO_EXPIRED), anyString());
    }
}
