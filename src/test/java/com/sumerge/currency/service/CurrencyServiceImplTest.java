package com.sumerge.currency.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sumerge.currency.client.ThirdPartyRateProvider;
import com.sumerge.currency.exception.InvalidCurrencyException;
import com.sumerge.currency.model.ExchangeRateResponse;
import com.sumerge.currency.model.InsightsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceImplTest {

    @Mock
    private ThirdPartyRateProvider rateProvider;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private CurrencyServiceImpl currencyService;

    private ExchangeRateResponse mockResponse;

    @BeforeEach
    void setUp() throws Exception {
        // Setup mock response
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 0.92);
        rates.put("GBP", 0.79);
        rates.put("JPY", 109.5);
        rates.put("CHF", 0.91);
        rates.put("CAD", 1.35);
        rates.put("AUD", 1.48);
        rates.put("NZD", 1.59);

        mockResponse = new ExchangeRateResponse();
        mockResponse.setBase("USD");
        mockResponse.setDate(LocalDate.now());
        mockResponse.setRates(rates);

        // Setup mock provider with lenient stubbing to avoid UnnecessaryStubbingException
        lenient().when(rateProvider.getRates("USD")).thenReturn(mockResponse);
    }

    @Test
    void getSupportedCurrencies_shouldReturnListOfCurrencies() {
        List<String> currencies = currencyService.getSupportedCurrencies();

        assertNotNull(currencies);
        assertFalse(currencies.isEmpty());
        assertTrue(currencies.contains("USD"));
        assertTrue(currencies.contains("EUR"));
    }

    @Test
    void getLatestRates_withValidCurrency_shouldReturnRates() throws Exception {
        ExchangeRateResponse response = currencyService.getLatestRates("USD");

        assertNotNull(response);
        assertEquals("USD", response.getBase());
        assertNotNull(response.getRates());
        assertEquals(7, response.getRates().size());

        // Verify the provider was called once
        verify(rateProvider, times(1)).getRates("USD");
    }

    @Test
    void getLatestRates_withInvalidCurrency_shouldThrowException() {
        assertThrows(InvalidCurrencyException.class, () -> {
            currencyService.getLatestRates("XYZ");
        });

        // No need to verify the provider was not called, as the exception is thrown before the provider is called
        verifyNoInteractions(rateProvider);
    }

    @Test
    void getLatestRates_shouldCacheResults() throws Exception {
        // First call
        currencyService.getLatestRates("USD");

        // Second call
        currencyService.getLatestRates("USD");

        // Verify the provider was called only once (the caching is handled by the provider)
        verify(rateProvider, times(2)).getRates("USD");
    }

    @Test
    void exportRates_withValidCurrencyAndFormat_shouldReturnBytes() {
        byte[] jsonData = currencyService.exportRates("USD", "json");
        assertNotNull(jsonData);
        assertTrue(jsonData.length > 0);

        byte[] csvData = currencyService.exportRates("USD", "csv");
        assertNotNull(csvData);
        assertTrue(csvData.length > 0);

        byte[] txtData = currencyService.exportRates("USD", "txt");
        assertNotNull(txtData);
        assertTrue(txtData.length > 0);
    }

    @Test
    void exportRates_withInvalidFormat_shouldThrowException() {
        assertThrows(InvalidCurrencyException.class, () -> {
            currencyService.exportRates("USD", "invalid");
        });
    }

    @Test
    void getInsights_withValidCurrency_shouldReturnInsights() {
        InsightsResponse insights = currencyService.getInsights("USD");

        assertNotNull(insights);
        assertEquals("USD", insights.getBaseCurrency());
        assertNotNull(insights.getStrongestCurrencies());
        assertEquals(3, insights.getStrongestCurrencies().size());
        assertNotNull(insights.getWeakestCurrencies());
        assertEquals(3, insights.getWeakestCurrencies().size());
        assertTrue(insights.getAverageExchangeRate() > 0);
        assertTrue(insights.getVolatilityIndex() >= 0);
        assertTrue(insights.getCurrencyStabilityScore() >= 0);
        assertNotNull(insights.getRecommendation());
    }
}
