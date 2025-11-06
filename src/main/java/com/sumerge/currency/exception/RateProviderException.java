package com.sumerge.currency.exception;

/**
 * Exception thrown when there's an error fetching rates from the third-party providers.
 */
public class RateProviderException extends CurrencyServiceException {
    
    private static final String ERROR_CODE = "EXR_002";
    
    public RateProviderException(String message) {
        super(message, ERROR_CODE);
    }
    
    public RateProviderException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}