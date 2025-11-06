package com.sumerge.currency.exception;

/**
 * Exception thrown when an invalid currency code is provided.
 */
public class InvalidCurrencyException extends CurrencyServiceException {
    
    private static final String ERROR_CODE = "EXR_001";
    
    public InvalidCurrencyException(String currency) {
        super("Invalid currency code: " + currency, ERROR_CODE);
    }
}