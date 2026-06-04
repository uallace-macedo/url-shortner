package com.uallace.ziplink_core.infra.exceptions;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.uallace.ziplink_core.infra.exceptions.custom.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@RestControllerAdvice
@Order(5)
public class GlobalExceptionsHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValidExceptions(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new FieldError(
                        f.getField(),
                        f.getDefaultMessage(),
                        f.getRejectedValue()
                ))
                .toList();

        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "VALIDATION_ERROR",
                "One or more fields are invalid",
                req.getRequestURI(),
                fieldErrors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadableExceptions(HttpMessageNotReadableException ex, HttpServletRequest req) {
        Throwable cause = ex.getCause();
        if(cause instanceof InvalidFormatException invalidFormat && invalidFormat.getTargetType().isEnum()) {
            String field = invalidFormat.getPath().getFirst().getFieldName();
            List<String> validValues = Arrays.stream(invalidFormat.getTargetType().getEnumConstants())
                    .map(Object::toString)
                    .toList();

            List<FieldError> fieldErrors = List.of(
                    new FieldError(field, "Invalid value", validValues)
            );

            ExceptionResponse exceptionResponse = new ExceptionResponse(
                    Instant.now(),
                    "VALIDATION_ERROR",
                    "Invalid value for field '" + field + "'",
                    req.getRequestURI(),
                    fieldErrors
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
        }

        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "VALIDATION_ERROR",
                "Invalid request body",
                req.getRequestURI(),
                null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<?> handleBadRequestExceptions(BadRequestException ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "BAD_REQUEST",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleExceptions(Exception ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "INTERNAL_SERVER_ERROR",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(exceptionResponse);
    }
}
