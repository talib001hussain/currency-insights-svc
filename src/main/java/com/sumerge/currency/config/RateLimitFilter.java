package com.sumerge.currency.config;

import com.sumerge.currency.exception.RateLimitExceededException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Filter that implements rate limiting to prevent DOS attacks.
 * It uses a simple token bucket algorithm to limit the number of requests per client.
 */
@Component
public class RateLimitFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);
    private static final String API_KEY_HEADER = "X-API-Key";

    // Map of an API key to request count
    private final Map<String, RequestCounter> requestCounts = new ConcurrentHashMap<>();

    @Value("${currency.rate.limit:100}")
    private int rateLimit;

    @Value("${currency.rate.window.seconds:60}")
    private int windowSeconds;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Skip rate limiting for actuator endpoints
        String requestURI = httpRequest.getRequestURI();
        if (requestURI != null && requestURI.startsWith("/actuator")) {
            chain.doFilter(request, response);
            return;
        }

        String apiKey = httpRequest.getHeader(API_KEY_HEADER);
        if (apiKey == null || apiKey.isEmpty()) {
            // If no API key, the authentication filter will handle it
            chain.doFilter(request, response);
            return;
        }

        // Get or create request counter for this API key
        RequestCounter counter = requestCounts.computeIfAbsent(apiKey, k -> new RequestCounter(windowSeconds * 1000L));

        // Check if rate limit is exceeded
        if (counter.incrementAndGet() > rateLimit) {
            logger.warn("Rate limit exceeded for API key: {}", apiKey);
            throw new RateLimitExceededException(apiKey);
        }

        chain.doFilter(request, response);
    }

    /**
     * Helper class to track request counts with a sliding window.
     */
    private static class RequestCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        private final long windowMillis;
        private long lastResetTime;

        public RequestCounter(long windowMillis) {
            this.windowMillis = windowMillis;
            this.lastResetTime = System.currentTimeMillis();
        }

        public int incrementAndGet() {
            long now = System.currentTimeMillis();

            // Reset counter if window has passed
            if (now - lastResetTime > windowMillis) {
                count.set(0);
                lastResetTime = now;
            }

            return count.incrementAndGet();
        }
    }
}
