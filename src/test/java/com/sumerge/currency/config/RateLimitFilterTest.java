package com.sumerge.currency.config;

import com.sumerge.currency.exception.RateLimitExceededException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void setUp() {
        // Set a low rate limit for testing
        ReflectionTestUtils.setField(rateLimitFilter, "rateLimit", 2);
        ReflectionTestUtils.setField(rateLimitFilter, "windowSeconds", 60);
    }

    @Test
    void doFilter_withValidRequest_shouldContinueFilterChain() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-API-Key")).thenReturn("test-key-1");
        
        // When
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_withActuatorEndpoint_shouldSkipRateLimiting() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/actuator/health");
        
        // When
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Then
        verify(filterChain).doFilter(request, response);
        verify(request, never()).getHeader("X-API-Key");
    }

    @Test
    void doFilter_withMissingApiKey_shouldContinueFilterChain() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-API-Key")).thenReturn(null);
        
        // When
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_whenRateLimitExceeded_shouldThrowRateLimitExceededException() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-API-Key")).thenReturn("test-key-1");
        when(request.getRequestURI()).thenReturn("/api/rates/supported");
        
        // First request (allowed)
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Second request (allowed)
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Third request (exceeds limit)
        assertThrows(RateLimitExceededException.class, () -> {
            rateLimitFilter.doFilter(request, response, filterChain);
        });
        
        // Verify filter chain was called twice (for the first two requests)
        verify(filterChain, times(2)).doFilter(request, response);
    }

    @Test
    void doFilter_withDifferentApiKeys_shouldTrackSeparately() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/rates/supported");
        
        // First client (2 requests)
        when(request.getHeader("X-API-Key")).thenReturn("test-key-1");
        rateLimitFilter.doFilter(request, response, filterChain);
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Second client (2 requests)
        when(request.getHeader("X-API-Key")).thenReturn("test-key-2");
        rateLimitFilter.doFilter(request, response, filterChain);
        rateLimitFilter.doFilter(request, response, filterChain);
        
        // Verify filter chain was called 4 times (2 for each client)
        verify(filterChain, times(4)).doFilter(request, response);
        
        // Third request for first client (exceeds limit)
        when(request.getHeader("X-API-Key")).thenReturn("test-key-1");
        assertThrows(RateLimitExceededException.class, () -> {
            rateLimitFilter.doFilter(request, response, filterChain);
        });
    }
}