package com.sumerge.currency.exception;

/**
 * Base exception class for all currency service exceptions.
 */
public class CurrencyServiceException extends RuntimeException {
    
    private final String errorCode;
    
    public CurrencyServiceException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public CurrencyServiceException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}