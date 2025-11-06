package com.sumerge.currency.client;

import com.sumerge.currency.model.ExchangeRateResponse;

/**
 * Interface for third-party exchange rate providers.
 * This abstraction allows for easy swapping of providers and mocking in tests.
 */
public interface ThirdPartyRateProvider {
    
    /**
     * Get the latest exchange rates for the specified base currency.
     * 
     * @param baseCurrency the base currency code (e.g., "USD", "EUR")
     * @return ExchangeRateResponse containing the rates
     * @throws Exception if there's an error fetching the rates
     */
    ExchangeRateResponse getRates(String baseCurrency) throws Exception;
}