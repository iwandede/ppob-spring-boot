package com.example.ppob.infrastructure.exception;

public class PPOBCustomException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int httpStatusCode;

    public PPOBCustomException(int httpStatusCode, String message) {
        super(message);
        this.httpStatusCode = httpStatusCode;
    }

    public PPOBCustomException(int httpStatusCode, String message, Throwable cause) {
        super(message, cause);
        this.httpStatusCode = httpStatusCode;
    }

    public int getHttpStatusCode() {
        return httpStatusCode;
    }

    @Override
    public String toString() {
        return "PPOBCustomException{" +
                "httpStatusCode=" + httpStatusCode +
                ", message=" + getMessage() +
                '}';
    }
}
