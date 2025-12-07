package ru.is.controller;

import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new HashMap<>();
        Map<String, String> fieldErrors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage != null ? errorMessage : "Validation error");
        });
        
        errors.put("error", "Validation failed");
        errors.put("errors", fieldErrors);
        
        return ResponseEntity.badRequest().body(errors);
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, Object> errors = new HashMap<>();
        Map<String, String> violations = ex.getConstraintViolations().stream()
            .collect(Collectors.toMap(
                v -> v.getPropertyPath().toString(),
                ConstraintViolation::getMessage
            ));
        
        errors.put("error", "Validation failed");
        errors.put("errors", violations);
        
        return ResponseEntity.badRequest().body(errors);
    }
    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        Map<String, String> error = new HashMap<>();
        String message = ex.getMessage();
        if (message != null && message.contains("JSON")) {
            error.put("error", "Invalid JSON format: " + message);
        } else {
            error.put("error", "Invalid request body: " + message);
        }
        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<Map<String, Object>> handleTransactionException(TransactionSystemException ex) {
        Map<String, Object> error = new HashMap<>();
        Throwable rootCause = ex.getRootCause();
        
        // Check for validation errors in the chain
        Throwable cause = rootCause;
        while (cause != null) {
            if (cause instanceof jakarta.validation.ConstraintViolationException) {
                jakarta.validation.ConstraintViolationException cve = (jakarta.validation.ConstraintViolationException) cause;
                Map<String, String> violations = cve.getConstraintViolations().stream()
                    .collect(Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        ConstraintViolation::getMessage
                    ));
                error.put("error", "Validation failed");
                error.put("errors", violations);
                return ResponseEntity.badRequest().body(error);
            }
            cause = cause.getCause();
        }
        
        if (rootCause instanceof PersistenceException) {
            String message = rootCause.getMessage();
            if (message != null && message.contains("ConstraintViolationException")) {
                error.put("error", "Database constraint violation");
                error.put("details", message);
            } else {
                error.put("error", "Database error: " + (message != null ? message : rootCause.getClass().getSimpleName()));
            }
        } else {
            error.put("error", "Transaction failed: " + (rootCause != null ? rootCause.getMessage() : ex.getMessage()));
        }
        
        // Логируем для отладки
        System.err.println("Transaction exception: " + ex.getClass().getName());
        if (rootCause != null) {
            System.err.println("Root cause: " + rootCause.getClass().getName() + " - " + rootCause.getMessage());
            rootCause.printStackTrace();
        } else {
            ex.printStackTrace();
        }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, Object> error = new HashMap<>();
        Throwable rootCause = ex.getRootCause();
        String message = rootCause != null ? rootCause.getMessage() : ex.getMessage();
        
        error.put("error", "Data integrity violation");
        error.put("details", message != null ? message : "Constraint violation occurred");
        
        System.err.println("Data integrity violation: " + message);
        ex.printStackTrace();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(PersistenceException.class)
    public ResponseEntity<Map<String, Object>> handlePersistenceException(PersistenceException ex) {
        Map<String, Object> error = new HashMap<>();
        String message = ex.getMessage();
        
        error.put("error", "Database persistence error");
        error.put("details", message != null ? message : ex.getClass().getSimpleName());
        
        System.err.println("Persistence exception: " + message);
        ex.printStackTrace();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception ex) {
        Map<String, String> error = new HashMap<>();
        String message = ex.getMessage();
        if (message == null) {
            message = ex.getClass().getSimpleName();
        }
        error.put("error", message);
        
        // Логируем для отладки
        System.err.println("Exception occurred: " + ex.getClass().getName());
        ex.printStackTrace();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

