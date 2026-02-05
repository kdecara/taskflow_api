package com.taskflow.taskflow.dto;

import jakarta.validation.constraints.NotEmpty;

public record CreateExceptionRequest(

        @NotEmpty
        String title,

        @NotEmpty
        String type,

        String description,

        String sourceSystem,

        // Optional: tie back to an external system or trade id
        String externalRef,

        // Optional: if you allow creating already-assigned cases (otherwise assign later)
        Long assignedUserId
) { }

