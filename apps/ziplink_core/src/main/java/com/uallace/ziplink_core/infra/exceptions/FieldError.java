package com.uallace.ziplink_core.infra.exceptions;

public record FieldError(
        String field,
        String message,
        Object rejectedValue
) {}
