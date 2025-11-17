package com.luv2code.springboot.todos.Exception;

import lombok.Data;

public class ExceptionResponse {

    private String message;

    private int Status;

    private long timestamp;

    public ExceptionResponse() {
    }

    public ExceptionResponse(String message, int status, long timestamp) {
        this.message = message;
        Status = status;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return Status;
    }

    public void setStatus(int status) {
        Status = status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
