package com.deliverytech.delivery_api.exception;

import com.deliverytech.delivery_api.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handling for the API.
 *
 * Rules:
 * - Each known error type gets the correct HTTP status.
 * - The generic handler (500) logs the stack trace, but returns
 *   only a generic message to the client (without exposing internal details).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------------------------------------------------------------
    // Domain errors
    // ---------------------------------------------------------------

    /** Domain exception: resource not found (404). */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFound(
            EntityNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Entity not found", ex.getMessage(), request);
    }

    /**
     * JPA exception with the same simple name as our domain class
     * (thrown, for example, by getReferenceById). Fully qualified name to avoid a clash.
     */
    @ExceptionHandler(jakarta.persistence.EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleJpaEntityNotFound(
            jakarta.persistence.EntityNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Entity not found",
                "The requested resource was not found.", request);
    }

    /** Business rule violation (400). */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Business rule error", ex.getMessage(), request);
    }

    // ---------------------------------------------------------------
    // Validation and request errors
    // ---------------------------------------------------------------

    /** @Valid failure on the request body (400), with per-field details. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        // LinkedHashMap keeps insertion order; putIfAbsent keeps the first error of each field.
        // getFieldErrors() avoids a ClassCastException with global errors (ObjectError).
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid data",
                "An error occurred while validating the submitted fields.",
                request.getRequestURI()
        );
        errorResponse.setDetails(errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /** Malformed JSON or missing body (400). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request",
                "Request body is missing or invalid.", request);
    }

    /** Invalid type in a path variable or parameter, e.g. /api/clients/abc (400). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String message = String.format("Invalid value for parameter '%s'.", ex.getName());
        return build(HttpStatus.BAD_REQUEST, "Invalid parameter", message, request);
    }

    /** Required query parameter missing (400). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        String message = String.format("Required parameter '%s' was not provided.", ex.getParameterName());
        return build(HttpStatus.BAD_REQUEST, "Missing parameter", message, request);
    }

    /** Nonexistent route (404). */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(
            NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Resource not found",
                "The requested endpoint does not exist.", request);
    }

    /** HTTP method not supported by the endpoint (405). */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        String message = String.format("Method '%s' is not supported for this endpoint.", ex.getMethod());
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Method not supported", message, request);
    }

    /** Content-Type not supported (415). */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported content type",
                "Use Content-Type: application/json.", request);
    }

    // ---------------------------------------------------------------
    // Security and persistence
    // ---------------------------------------------------------------

    /**
     * Access denied by method security (@PreAuthorize) (403).
     * Without this handler, the generic handler would turn the 403 into a 500.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "Access denied",
                "You do not have permission to perform this operation.", request);
    }

    /**
     * Database constraint violation, e.g. duplicate email in a UNIQUE column (409).
     * The original message may contain SQL and table names, so it only goes to the log.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Integrity violation at {}: {}", request.getRequestURI(),
                ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "Data conflict",
                "The operation violates a data constraint (e.g. duplicate record).", request);
    }


    /** Any unexpected error (500). Logs the stack trace and does not expose details. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled error at {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                "An unexpected error occurred. Please try again later.", request);
    }

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status, String error, String message, HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(status.value(), error, message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

        @ExceptionHandler(HandlerMethodValidationException.class)
        public ResponseEntity<Map<String, Object>> handleMethodValidation(HandlerMethodValidationException ex) {
            Map<String, String> details = new LinkedHashMap<>();

            ex.getParameterValidationResults().forEach(result -> {
                if (result instanceof ParameterErrors errors) {
                    // Errors on objects inside collections: e.g. items[0].quantity
                    String prefix = errors.getContainerIndex() != null
                            ? "items[" + errors.getContainerIndex() + "]."
                            : "";
                    errors.getFieldErrors().forEach(fe ->
                            details.put(prefix + fe.getField(), fe.getDefaultMessage()));
                } else {
                    // Errors directly on the parameter (e.g. @NotEmpty on the list)
                    result.getResolvableErrors().forEach(err ->
                            details.put(result.getMethodParameter().getParameterName(), err.getDefaultMessage()));
                }
            });

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", HttpStatus.BAD_REQUEST.value());
            body.put("message", "Invalid data");
            body.put("details", details);
            return ResponseEntity.badRequest().body(body);
        }
}
