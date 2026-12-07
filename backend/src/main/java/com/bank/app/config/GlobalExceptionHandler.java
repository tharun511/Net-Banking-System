package com.bank.app.config;

import com.bank.app.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Global exception handler for the REST API.
 *
 * <p>Catches all unhandled exceptions and returns consistent error responses
 * using the ApiResponse format. This ensures clients always receive a
 * predictable JSON structure regardless of the error type.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles requests to non-API endpoints.
     *
     * <p>This backend is a pure REST API and doesn't serve the frontend.
     * Returns a helpful message directing users to the frontend URL.
     *
     * @param ex the resource not found exception
     * @return 404 response with guidance message
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.fail("No such endpoint. This is the API server — open the frontend (e.g. http://localhost:5500) in your browser instead."));
    }

    /**
     * Handles illegal argument exceptions (client errors like validation, business rules).
     *
     * @param ex the illegal argument exception with error details
     * @return 400 response with the exception message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.fail(ex.getMessage()));
    }

    /**
     * Handles illegal state exceptions (server-side constraint violations).
     *
     * <p>Typical causes: inactive accounts, insufficient balance, daily limits exceeded.
     *
     * @param ex the illegal state exception with error details
     * @return 409 response with the exception message
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.fail(ex.getMessage()));
    }

    /**
     * Handles security exceptions (authorization failures).
     *
     * <p>Triggered when a user attempts to access resources they don't own
     * (IDOR prevention).
     *
     * @param ex the security exception with error details
     * @return 403 response with the exception message
     */
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.fail(ex.getMessage()));
    }

    /**
     * Handles validation errors from @Valid annotations on request DTOs.
     *
     * <p>Returns the first validation error message for brevity.
     *
     * @param ex the method argument not valid exception
     * @return 400 response with the validation error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("Validation failed");
        return ResponseEntity.badRequest().body(ApiResponse.fail(message));
    }

    /**
     * Handles database constraint violations (duplicate entries, etc.).
     *
     * <p>Provides user-friendly messages for common constraint issues
     * instead of raw database errors.
     *
     * @param ex the data integrity violation exception
     * @return 409 response with a user-friendly message
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.error("Database constraint violation", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.fail("This beneficiary already exists for your account"));
    }

    /**
     * Catch-all handler for unexpected exceptions.
     *
     * <p>Logs the full stack trace for debugging and returns a generic
     * message to the client to avoid leaking sensitive information.
     *
     * @param ex the unexpected exception
     * @return 500 response with a generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        log.error("Unhandled exception while processing request", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail("Something went wrong. Please try again later."));
    }
}
