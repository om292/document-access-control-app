package com.time.documentaccess.exception;

import java.time.Instant;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorBody(boolean success, String message, int status, String path, Instant timestamp, Map<String,String> errors) {}
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorBody> handleApi(ApiException ex, HttpServletRequest req) {
        return response(ex.getStatus(), ex.getMessage(), req, Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String,String> errors = ex.getBindingResult().getFieldErrors().stream().collect(java.util.stream.Collectors.toMap(FieldError::getField, e -> e.getDefaultMessage()==null?"Invalid value":e.getDefaultMessage(), (a,b)->a));
        return response(HttpStatus.BAD_REQUEST, "Validation failed", req, errors);
    }
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorBody> handleDuplicate(DuplicateKeyException ex, HttpServletRequest req) {
        return response(HttpStatus.CONFLICT, "A record with the same unique value already exists", req, Map.of());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleOther(Exception ex, HttpServletRequest req) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred", req, Map.of());
    }
    private ResponseEntity<ErrorBody> response(HttpStatus status, String message, HttpServletRequest req, Map<String,String> errors) {
        return ResponseEntity.status(status).body(new ErrorBody(false, message, status.value(), req.getRequestURI(), Instant.now(), errors));
    }
}
