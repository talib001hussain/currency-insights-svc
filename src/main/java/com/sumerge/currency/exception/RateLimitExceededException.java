package com.sumerge.currency.exception;

/**
 * Exception thrown when a client exceeds the rate limit.
 */
public class RateLimitExceededException extends CurrencyServiceException {
    
    private static final String ERROR_CODE = "EXR_003";
    
    public RateLimitExceededException(String clientId) {
        super("Rate limit exceeded for client: " + clientId, ERROR_CODE);
    }
}