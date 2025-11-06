package com.sumerge.currency.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter that ensures all requests have a correlation ID for tracing.
 * If a request doesn't have a correlation ID header, one is generated.
 * The correlation ID is added to the MDC for logging and to the response headers.
 */
@Component
public class CorrelationIdFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(CorrelationIdFilter.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
            logger.debug("No correlation ID found in request, generated: {}", correlationId);
        } else {
            logger.debug("Found correlation ID in request: {}", correlationId);
        }

        // Add to MDC for logging
        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);

        // Add to response headers
        httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            // Log the request
            logger.info("Request: {} {}, correlationId: {}", 
                    httpRequest.getMethod(), httpRequest.getRequestURI(), correlationId);

            // Continue with the request
            chain.doFilter(request, response);

            // Log the response
            logger.info("Response: {} {}, status: {}, correlationId: {}", 
                    httpRequest.getMethod(), httpRequest.getRequestURI(), 
                    httpResponse.getStatus(), correlationId);
        } finally {
            // Clean up MDC
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }
}
