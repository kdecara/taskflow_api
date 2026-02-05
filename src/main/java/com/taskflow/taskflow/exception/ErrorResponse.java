package com.taskflow.taskflow.exception;

public record ErrorResponse(
    String code,
    String message
) {
}
