package com.taskflow.taskflow.dto;

import java.time.LocalDate;
import java.util.Map;

public record TaskAnalyticsResponse(
    long totalTasks,
    Map<String, Long> countByStatus,
    Map<String, Long> countByPriority,
    LocalDate nearestDueDate
) {
}
