package com.academicplanner.config;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private Map<String,Object> response(int code, String message) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("code", code); body.put("message", message); body.put("timestamp", Instant.now().toString());
        return body;
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String,Object> validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage()).collect(Collectors.joining(", "));
        return response(400, message);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public Map<String,Object> denied(AccessDeniedException ex) { return response(403, "You do not have permission for this operation"); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Map<String,Object> conflict(DataIntegrityViolationException ex) { return response(409, "The operation conflicts with existing academic data"); }
    @ExceptionHandler(IllegalArgumentException.class)
    public Map<String,Object> badRequest(IllegalArgumentException ex) { return response(400, ex.getMessage()); }
    @ExceptionHandler(IllegalStateException.class)
    public Map<String,Object> invalidState(IllegalStateException ex) { return response(422, ex.getMessage()); }
    @ExceptionHandler(Exception.class)
    public Map<String,Object> generic(Exception ex) { return response(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected server error"); }
}
