package com.sumerge.currency.model;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model class representing standardized error responses.
 */
public class ErrorResponse {
    private String timestamp;
    private String correlationId;
    private String errorCode;
    private String message;
    private String details;

    public ErrorResponse() {
        this.timestamp = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public ErrorResponse(String correlationId, String errorCode, String message, String details) {
        this();
        this.correlationId = correlationId;
        this.errorCode = errorCode;
        this.message = message;
        this.details = details;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}