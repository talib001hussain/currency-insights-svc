package com.sumerge.currency.service;

import com.sumerge.currency.model.ExchangeRateResponse;
import com.sumerge.currency.model.InsightsResponse;

import java.util.List;
import java.util.Map;

/**
 * Service interface for currency-related operations.
 */
public interface CurrencyService {
    
    /**
     * Get the list of supported currencies.
     * 
     * @return list of currency codes
     */
    List<String> getSupportedCurrencies();
    
    /**
     * Get the latest exchange rates for the specified base currency.
     * 
     * @param baseCurrency the base currency code
     * @return exchange rate response
     */
    ExchangeRateResponse getLatestRates(String baseCurrency);
    
    /**
     * Export exchange rates in the specified format.
     * 
     * @param baseCurrency the base currency code
     * @param format the export format (json, csv, txt)
     * @return the exported data as a byte array
     */
    byte[] exportRates(String baseCurrency, String format);
    
    /**
     * Get insights for the specified base currency.
     * 
     * @param baseCurrency the base currency code
     * @return insights response
     */
    InsightsResponse getInsights(String baseCurrency);
}