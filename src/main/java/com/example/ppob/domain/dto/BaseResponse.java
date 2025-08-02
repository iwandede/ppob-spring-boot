package com.example.ppob.domain.dto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.ppob.infrastructure.lib.constants.HTTP;
import com.example.ppob.infrastructure.lib.constants.PPOBMessage;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {
    private int code;
    private String message;
    private T data;
    private ErrorDetails error;

    public BaseResponse(int code, String message, T data, ErrorDetails error) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.error = error;
    }

    // Success methods
    public static <T> ResponseEntity<BaseResponse<T>> success(T data) {
        return ResponseEntity
                .status(HttpStatus.OK.value())
                .body(new BaseResponse<>(HTTP.Codes.OK, PPOBMessage.Msg.REQUEST_SUCCESS, data, null));
    }

    public static <T> ResponseEntity<BaseResponse<T>> success(String message, T data) {
        return ResponseEntity
                .status(HttpStatus.OK.value())
                .body(new BaseResponse<>(HTTP.Codes.OK, message, data, null));
    }

    // Error methods
    public static <T> ResponseEntity<BaseResponse<T>> error(int status, String message, Exception ex) {
        ErrorDetails errorDetails = new ErrorDetails();
        errorDetails.setMessage(ex.getMessage());
        return ResponseEntity
                .status(status)
                .body(new BaseResponse<>(status, message, null, errorDetails));
    }

    public static <T> ResponseEntity<BaseResponse<T>> error(int status, String message, String stackTrace) {
        ErrorDetails errorDetails = new ErrorDetails();
        errorDetails.setMessage(stackTrace);
        return ResponseEntity.status(status).body(new BaseResponse<>(status, message, null, errorDetails));
    }

    public static <T> ResponseEntity<BaseResponse<T>> error(int status, String message) {
        return ResponseEntity.status(status).body(new BaseResponse<>(status, message, null, null));
    }

    // Getters and Setters
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public ErrorDetails getError() {
        return error;
    }

    public void setError(ErrorDetails error) {
        this.error = error;
    }

    // Inner class for error details
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetails {
        private String message;
        private String type;
        private String details;

        public ErrorDetails() {
        }

        public ErrorDetails(String message) {
            this.message = message;
        }

        public ErrorDetails(String message, String type, String details) {
            this.message = message;
            this.type = type;
            this.details = details;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getDetails() {
            return details;
        }

        public void setDetails(String details) {
            this.details = details;
        }
    }
}
