package com.poketeambuilder.Exceptions;

import java.time.LocalDateTime;

public class ErrorResponse {

    private String errorCode;
    private String message;
    private String timestamp;

    public ErrorResponse(String errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = LocalDateTime.now().toString();
    }

    public String getErrorCode() {
        return this.errorCode;
    }

    public String getMessage() {
        return this.message;
    }

    public String getTimestamp() {
        return this.timestamp;
    }
    
}
