package com.uallace.ziplink_core.modules.auth.exceptions;

import com.uallace.ziplink_core.infra.exceptions.ExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice(basePackages = "com.uallace.ziplink_core.modules.auth")
@Order(1)
public class AuthExceptionsHandler {
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<?> handleInvalidCredentialsExceptions(InvalidCredentialsException ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "INVALID_CREDENTIALS",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }

    @ExceptionHandler(UsersEmailAlreadyRegisteredException.class)
    public ResponseEntity<?> handleUsersEmailAlreadyRegisteredExceptions(UsersEmailAlreadyRegisteredException ex, HttpServletRequest req) {
        ExceptionResponse exceptionResponse = new ExceptionResponse(
                Instant.now(),
                "EMAIL_CONFLICT",
                ex.getMessage(),
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponse);
    }
}
