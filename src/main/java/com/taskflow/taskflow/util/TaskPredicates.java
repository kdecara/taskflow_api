package com.taskflow.taskflow.util;

import com.taskflow.taskflow.dto.CreateTaskRequest;
import java.time.LocalDate;
import java.util.function.Predicate;

public class TaskPredicates {
    
    // Predicate to validate title is not blank
    public static final Predicate<CreateTaskRequest> hasValidTitle = 
        request -> request.title() != null && !request.title().trim().isEmpty();
    
    // Predicate to validate dueDate is in the future
    public static final Predicate<CreateTaskRequest> hasFutureDueDate = 
        request -> request.dueDate() == null || request.dueDate().isAfter(LocalDate.now());
    
    // Predicate to validate priority is not null
    public static final Predicate<CreateTaskRequest> hasValidPriority = 
        request -> request.priority() != null;
    
    // Combine all validations
    public static final Predicate<CreateTaskRequest> isValidTask = 
        hasValidTitle.and(hasFutureDueDate).and(hasValidPriority);
}
