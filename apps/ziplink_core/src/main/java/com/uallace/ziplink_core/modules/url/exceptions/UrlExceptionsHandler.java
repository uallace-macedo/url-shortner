package com.uallace.ziplink_core.modules.url.exceptions;

import com.uallace.ziplink_core.infra.exceptions.ExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice(basePackages = "com.uallace.ziplink_core.modules.url")
@Order(1)
public class UrlExceptionsHandler {
    @ExceptionHandler(UrlNotFoundException.class)
    public ResponseEntity<?> handleUrlNotFoundExceptions(UrlNotFoundException ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "URL_NOT_FOUND",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exceptionResponse);
    }

    @ExceptionHandler(UrlIdentifierAlreadyExistsException.class)
    public ResponseEntity<?> handleUrlIdentifierAlreadyExists(UrlIdentifierAlreadyExistsException ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "IDENTIFIER_ALREADY_EXISTS",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(UrlShortMaxClickCountException.class)
    public ResponseEntity<?> handleUrlShortMaxClickCountExceptions(UrlShortMaxClickCountException ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "MAX_CLICK_COUNT_SHORT",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }
}
