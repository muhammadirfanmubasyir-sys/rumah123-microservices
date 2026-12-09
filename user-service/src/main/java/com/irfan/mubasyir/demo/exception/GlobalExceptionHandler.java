package com.irfan.mubasyir.demo.exception;

// GlobalExceptionHandler.java
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Check if the error happened because Spring couldn't convert the String to an Enum
            if (error.isBindingFailure() && error.contains(org.springframework.beans.TypeMismatchException.class)) {
                Class<?> targetType = ex.getBindingResult().getFieldType(error.getField());

                if (targetType != null && targetType.isEnum()) {
                    String allowedValues = Arrays.toString(targetType.getEnumConstants());
                    fieldErrors.put(error.getField(), "Invalid value '" + error.getRejectedValue() + "'. Allowed values: " + allowedValues);
                    continue;
                }
            }

            // Standard Bean Validation error message (e.g., @NotBlank, @NotNull)
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errors", fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }


    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFound(UserNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problem.setTitle("User Not Found");
        return problem;
    }
}
