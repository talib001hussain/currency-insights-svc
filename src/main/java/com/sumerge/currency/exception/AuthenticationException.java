package com.sumerge.currency.exception;

/**
 * Exception thrown when authentication fails.
 */
public class AuthenticationException extends CurrencyServiceException {
    
    private static final String ERROR_CODE = "EXR_004";
    
    public AuthenticationException() {
        super("Authentication failed", ERROR_CODE);
    }
    
    public AuthenticationException(String message) {
        super(message, ERROR_CODE);
    }
}