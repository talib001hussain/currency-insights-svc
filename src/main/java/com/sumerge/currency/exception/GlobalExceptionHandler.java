package com.sumerge.currency.exception;

import com.sumerge.currency.model.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.UUID;

/**
 * Global exception handler that converts exceptions to standardized error responses.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(InvalidCurrencyException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCurrencyException(
            InvalidCurrencyException ex, HttpServletRequest request) {
        
        String correlationId = getCorrelationId(request);
        logger.error("Invalid currency exception: {}, correlationId: {}", ex.getMessage(), correlationId, ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
                correlationId,
                ex.getErrorCode(),
                ex.getMessage(),
                "Please provide a valid currency code"
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(RateProviderException.class)
    public ResponseEntity<ErrorResponse> handleRateProviderException(
            RateProviderException ex, HttpServletRequest request) {
        
        String correlationId = getCorrelationId(request);
        logger.error("Rate provider exception: {}, correlationId: {}", ex.getMessage(), correlationId, ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
                correlationId,
                ex.getErrorCode(),
                "Unable to fetch exchange rates at this time",
                "Please try again later"
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.SERVICE_UNAVAILABLE);
    }
    
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleRateLimitExceededException(
            RateLimitExceededException ex, HttpServletRequest request) {
        
        String correlationId = getCorrelationId(request);
        logger.error("Rate limit exceeded: {}, correlationId: {}", ex.getMessage(), correlationId, ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
                correlationId,
                ex.getErrorCode(),
                "Rate limit exceeded",
                "Please try again later"
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.TOO_MANY_REQUESTS);
    }
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {
        
        String correlationId = getCorrelationId(request);
        logger.error("Authentication exception: {}, correlationId: {}", ex.getMessage(), correlationId, ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
                correlationId,
                ex.getErrorCode(),
                "Authentication failed",
                "Please provide valid credentials"
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        String correlationId = getCorrelationId(request);
        logger.error("Unexpected exception: {}, correlationId: {}", ex.getMessage(), correlationId, ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
                correlationId,
                "EXR_999",
                "An unexpected error occurred",
                "Please contact support with the correlation ID"
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    private String getCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        return correlationId;
    }
}