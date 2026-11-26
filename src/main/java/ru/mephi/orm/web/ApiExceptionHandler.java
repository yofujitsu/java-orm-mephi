package ru.mephi.orm.web;

import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.mephi.orm.service.DomainException;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErrorBody(String code, String message, Map<String, String> fieldErrors) {}

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorBody> domain(DomainException error) {
        HttpStatus status = switch (error.getKind()) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
        return ResponseEntity.status(status).body(new ErrorBody(error.getKind().name(), error.getMessage(), Map.of()));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorBody conflict(DataIntegrityViolationException error) {
        return new ErrorBody("CONFLICT", "Duplicate value or object has dependent records; no changes saved", Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorBody validation(MethodArgumentNotValidException error) {
        Map<String, String> fields = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors().forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return new ErrorBody("VALIDATION", "Invalid input", fields);
    }
    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorBody invalid(RuntimeException error) {
        return new ErrorBody("VALIDATION", error.getMessage(), Map.of());
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorBody malformed(Exception error) {
        return new ErrorBody("BAD_REQUEST", "Malformed request, unknown field or missing required parameter", Map.of());
    }
}

