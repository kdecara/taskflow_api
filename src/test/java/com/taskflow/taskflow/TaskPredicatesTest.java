package com.taskflow.taskflow;

import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.dto.CreateTaskRequest;
import com.taskflow.taskflow.util.TaskPredicates;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskPredicatesTest {

    @Test
    void testValidTask_withFutureDueDate() {
        // Test 1: dueDate must be in the future
        CreateTaskRequest validRequest = new CreateTaskRequest(
            "Valid Task",
            "Description",
            Task.Priority.HIGH,
            LocalDate.now().plusDays(5),
            1L
        );

        assertTrue(TaskPredicates.isValidTask.test(validRequest));
    }

    @Test
    void testInvalidTask_withPastDueDate() {
        CreateTaskRequest invalidRequest = new CreateTaskRequest(
            "Invalid Task",
            "Description",
            Task.Priority.HIGH,
            LocalDate.now().minusDays(1),
            1L
        );

        assertFalse(TaskPredicates.isValidTask.test(invalidRequest));
    }

    @Test
    void testInvalidTask_withBlankTitle() {
        CreateTaskRequest invalidRequest = new CreateTaskRequest(
            "  ",
            "Description",
            Task.Priority.HIGH,
            LocalDate.now().plusDays(5),
            1L
        );

        assertFalse(TaskPredicates.isValidTask.test(invalidRequest));
    }

    @Test
    void testInvalidTask_withNullPriority() {
        CreateTaskRequest invalidRequest = new CreateTaskRequest(
            "Task",
            "Description",
            null,
            LocalDate.now().plusDays(5),
            1L
        );

        assertFalse(TaskPredicates.isValidTask.test(invalidRequest));
    }
}
