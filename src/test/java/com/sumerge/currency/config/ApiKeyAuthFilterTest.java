package com.sumerge.currency.config;

import com.sumerge.currency.exception.AuthenticationException;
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
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyAuthFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private ApiKeyAuthFilter apiKeyAuthFilter;

    @BeforeEach
    void setUp() {
        // Set up the API keys
        ReflectionTestUtils.setField(apiKeyAuthFilter, "apiKeysString", "test-key-1,test-key-2");
        ReflectionTestUtils.setField(apiKeyAuthFilter, "validApiKeys", Arrays.asList("test-key-1", "test-key-2"));
    }

    @Test
    void doFilter_withValidApiKey_shouldContinueFilterChain() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-API-Key")).thenReturn("test-key-1");
        
        // When
        apiKeyAuthFilter.doFilter(request, response, filterChain);
        
        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_withMissingApiKey_shouldThrowAuthenticationException() {
        // Given
        when(request.getHeader("X-API-Key")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/api/rates/supported");
        
        // When/Then
        assertThrows(AuthenticationException.class, () -> {
            apiKeyAuthFilter.doFilter(request, response, filterChain);
        });
        
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_withInvalidApiKey_shouldThrowAuthenticationException() {
        // Given
        when(request.getHeader("X-API-Key")).thenReturn("invalid-key");
        when(request.getRequestURI()).thenReturn("/api/rates/supported");
        
        // When/Then
        assertThrows(AuthenticationException.class, () -> {
            apiKeyAuthFilter.doFilter(request, response, filterChain);
        });
        
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_withActuatorEndpoint_shouldSkipAuthentication() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/actuator/health");
        
        // When
        apiKeyAuthFilter.doFilter(request, response, filterChain);
        
        // Then
        verify(filterChain).doFilter(request, response);
        verify(request, never()).getHeader("X-API-Key");
    }
}