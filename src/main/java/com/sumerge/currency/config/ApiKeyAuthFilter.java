package com.sumerge.currency.config;

import com.sumerge.currency.exception.AuthenticationException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Filter that authenticates requests using API keys.
 * The API keys are configured via environment variables.
 */
@Component
public class ApiKeyAuthFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(ApiKeyAuthFilter.class);
    private static final String API_KEY_HEADER = "X-API-Key";

    @Value("${currency.api.keys:}")
    private String apiKeysString;

    private List<String> validApiKeys;

    @Override
    public void init(FilterConfig filterConfig) {
        // Parse the comma-separated list of API keys
        validApiKeys = Arrays.asList(apiKeysString.split(","));
        logger.info("Initialized API key authentication with {} keys", validApiKeys.size());
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Skip authentication for actuator endpoints
        String requestURI = httpRequest.getRequestURI();
        if (requestURI != null && requestURI.startsWith("/actuator")) {
            chain.doFilter(request, response);
            return;
        }

        String apiKey = httpRequest.getHeader(API_KEY_HEADER);

        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("Missing API key in request to {}", httpRequest.getRequestURI());
            throw new AuthenticationException("Missing API key");
        }

        if (!validApiKeys.contains(apiKey)) {
            logger.warn("Invalid API key: {} for request to {}", apiKey, httpRequest.getRequestURI());
            throw new AuthenticationException("Invalid API key");
        }

        logger.debug("Authenticated request with API key: {}", apiKey);
        chain.doFilter(request, response);
    }
}
