package com.bank.app.dto;

/**
 * Standard response wrapper for all API endpoints.
 * Provides a consistent structure for both success and error responses.
 *
 * @param <T> the type of the data payload
 */
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    // No-arg constructor for JSON deserialization
    public ApiResponse() {
    }

    // Full constructor
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // Static factory methods for convenience
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }

    /** Checks if the API request was successful. */
    public boolean isSuccess() {
        return success;
    }

    /** Sets the success status of the API response. */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /** Gets the message describing the result of the operation. */
    public String getMessage() {
        return message;
    }

    /** Sets the message describing the result of the operation. */
    public void setMessage(String message) {
        this.message = message;
    }

    /** Gets the response data payload (if any). */
    public T getData() {
        return data;
    }

    /** Sets the response data payload. */
    public void setData(T data) {
        this.data = data;
    }
}
