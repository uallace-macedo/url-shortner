package com.uallace.ziplink_core.infra.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExceptionResponse(
        Instant timestamp,
        String error,
        String message,
        String uri,
        List<FieldError> fieldErrors
) {}
