package com.thomasgreg.ecommerce.domain.common.entities;

import java.time.Instant;

public class ResponseBase<T> {

    private String message = "";
    private int statusCode = 200;
    private T response;
    private boolean success;
    private Instant timestamp = Instant.now();

    public ResponseBase() {
    }

    public ResponseBase(String message, int statusCode, T response, boolean success) {
        this.message = message;
        this.statusCode = statusCode;
        this.response = response;
        this.success = success;
    }

    public static <T> ResponseBase<T> ok(T response) {
        return new ResponseBase<>("OK", 200, response, true);
    }

    public static <T> ResponseBase<T> ok(T response, String message) {
        return new ResponseBase<>(message, 200, response, true);
    }

    public static <T> ResponseBase<T> fail(String message, int statusCode) {
        return new ResponseBase<>(message, statusCode, null, false);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public T getResponse() {
        return response;
    }

    public void setResponse(T response) {
        this.response = response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}