package com.fintrack.common.api;

import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorResponse(String code, String message) {}

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException exception) {
        String code = exception.getStatusCode() == HttpStatus.CONFLICT
            ? "CONFLICT"
            : exception.getStatusCode() == HttpStatus.UNAUTHORIZED
                ? "UNAUTHORIZED"
                : "REQUEST_ERROR";
        return ResponseEntity.status(exception.getStatusCode())
            .body(new ErrorResponse(code, exception.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("VALIDATION_ERROR", "Request validation failed"));
    }
}
