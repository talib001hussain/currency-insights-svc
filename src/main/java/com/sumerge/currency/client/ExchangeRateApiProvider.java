package com.sumerge.currency.client;

import com.sumerge.currency.model.ExchangeRateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

/**
 * Implementation of ThirdPartyRateProvider that uses the ExchangeRateApiClient.
 */
@Component
public class ExchangeRateApiProvider implements ThirdPartyRateProvider {

    private static final Logger logger = LoggerFactory.getLogger(ExchangeRateApiProvider.class);

    @Autowired
    private ExchangeRateApiClient exchangeRateApiClient;

    @Override
    public ExchangeRateResponse getRates(String baseCurrency) throws Exception {
        logger.info("Fetching rates from ExchangeRateApi for base currency: {}", baseCurrency);
        try {
            Map<String, Object> response = exchangeRateApiClient.getRates(baseCurrency);

            ExchangeRateResponse result = new ExchangeRateResponse();
            result.setBase(baseCurrency);
            result.setDate(LocalDate.now()); // ExchangeRateApi doesn't provide date in response

            @SuppressWarnings("unchecked")
            Map<String, Object> rawRates = (Map<String, Object>) response.get("rates");
            Map<String, Double> rates = convertToDoubleMap(rawRates);
            result.setRates(rates);

            logger.info("Successfully fetched rates from ExchangeRateApi for base currency: {}", baseCurrency);
            return result;
        } catch (Exception e) {
            logger.error("Error fetching rates from ExchangeRateApi for base currency: {}", baseCurrency, e);
            throw e;
        }
    }

    /**
     * Converts a map with numeric values of various types (Integer, Double, etc.) to a map with Double values.
     * 
     * @param rawMap the map with mixed numeric types
     * @return a new map with all numeric values converted to Double
     */
    private Map<String, Double> convertToDoubleMap(Map<String, Object> rawMap) {
        Map<String, Double> result = new java.util.HashMap<>();
        for (Map.Entry<String, Object> entry : rawMap.entrySet()) {
            if (entry.getValue() != null) {
                // Convert any numeric value to Double
                if (entry.getValue() instanceof Number) {
                    result.put(entry.getKey(), ((Number) entry.getValue()).doubleValue());
                }
            }
        }
        return result;
    }
}
