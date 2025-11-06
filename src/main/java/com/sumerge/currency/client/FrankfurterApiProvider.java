package com.sumerge.currency.client;

import com.sumerge.currency.model.ExchangeRateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

/**
 * Implementation of ThirdPartyRateProvider that uses the FrankfurterApiClient.
 */
@Component
public class FrankfurterApiProvider implements ThirdPartyRateProvider {

    private static final Logger logger = LoggerFactory.getLogger(FrankfurterApiProvider.class);

    @Autowired
    private FrankfurterApiClient frankfurterApiClient;

    @Override
    public ExchangeRateResponse getRates(String baseCurrency) throws Exception {
        logger.info("Fetching rates from FrankfurterApi for base currency: {}", baseCurrency);
        try {
            Map<String, Object> response = frankfurterApiClient.getRates(baseCurrency);

            ExchangeRateResponse result = new ExchangeRateResponse();
            result.setBase(baseCurrency);

            // Frankfurter API provides date in response
            String dateStr = (String) response.get("date");
            if (dateStr != null) {
                result.setDate(LocalDate.parse(dateStr));
            } else {
                result.setDate(LocalDate.now());
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> rawRates = (Map<String, Object>) response.get("rates");
            Map<String, Double> rates = convertToDoubleMap(rawRates);
            result.setRates(rates);

            logger.info("Successfully fetched rates from FrankfurterApi for base currency: {}", baseCurrency);
            return result;
        } catch (Exception e) {
            logger.error("Error fetching rates from FrankfurterApi for base currency: {}", baseCurrency, e);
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
