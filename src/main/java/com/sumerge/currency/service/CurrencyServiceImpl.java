package com.sumerge.currency.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sumerge.currency.client.ThirdPartyRateProvider;
import com.sumerge.currency.exception.InvalidCurrencyException;
import com.sumerge.currency.exception.RateProviderException;
import com.sumerge.currency.model.ExchangeRateResponse;
import com.sumerge.currency.model.InsightsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of the CurrencyService interface.
 */
@Service
public class CurrencyServiceImpl implements CurrencyService {

    private static final Logger logger = LoggerFactory.getLogger(CurrencyServiceImpl.class);
    private static final List<String> SUPPORTED_CURRENCIES = Arrays.asList("USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD", "NZD");
    private static final List<String> SUPPORTED_FORMATS = Arrays.asList("json", "csv", "txt");

    @Autowired
    @Qualifier("cachingRateProvider")
    private ThirdPartyRateProvider rateProvider;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public List<String> getSupportedCurrencies() {
        return SUPPORTED_CURRENCIES;
    }

    @Override
    public ExchangeRateResponse getLatestRates(String baseCurrency) {
        validateCurrency(baseCurrency);

        try {
            logger.info("Getting latest rates for base currency: {}", baseCurrency);
            return rateProvider.getRates(baseCurrency);
        } catch (Exception e) {
            logger.error("Error getting latest rates for base currency: {}", baseCurrency, e);
            throw new RateProviderException("Failed to get latest rates", e);
        }
    }

    @Override
    public byte[] exportRates(String baseCurrency, String format) {
        validateCurrency(baseCurrency);
        validateFormat(format);

        ExchangeRateResponse response = getLatestRates(baseCurrency);
        Map<String, Double> rates = response.getRates();

        try {
            switch (format.toLowerCase()) {
                case "json":
                    return objectMapper.writeValueAsBytes(rates);
                case "csv":
                    StringBuilder csvBuilder = new StringBuilder();
                    csvBuilder.append("Currency,Rate\n");
                    for (Map.Entry<String, Double> entry : rates.entrySet()) {
                        csvBuilder.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
                    }
                    return csvBuilder.toString().getBytes();
                case "txt":
                default:
                    StringBuilder txtBuilder = new StringBuilder();
                    for (Map.Entry<String, Double> entry : rates.entrySet()) {
                        txtBuilder.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
                    }
                    return txtBuilder.toString().getBytes();
            }
        } catch (Exception e) {
            logger.error("Error exporting rates for base currency: {} in format: {}", baseCurrency, format, e);
            throw new RateProviderException("Failed to export rates", e);
        }
    }

    @Override
    public InsightsResponse getInsights(String baseCurrency) {
        validateCurrency(baseCurrency);

        ExchangeRateResponse response = getLatestRates(baseCurrency);
        Map<String, Double> rates = response.getRates();

        // top 3 strongest currencies (lowest rates)
        List<Map.Entry<String, Double>> strongestCurrencies = rates.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(3)
                .collect(Collectors.toList());

        // top 3 weakest currencies (highest rates)
        List<Map.Entry<String, Double>> weakestCurrencies = rates.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .collect(Collectors.toList());

        // average exchange rate
        double sum = rates.values().stream().mapToDouble(Double::doubleValue).sum();
        double avgRate = sum / rates.size();

        // min and max rates
        double minRate = rates.values().stream().min(Double::compare).orElse(0.0);
        double maxRate = rates.values().stream().max(Double::compare).orElse(0.0);

        // volatility index
        double volatilityIndex = (maxRate - minRate) / avgRate;

        // currency stability score
        double currencyStabilityScore = Math.max(0, 100 - (volatilityIndex * 100));

        // recommendation
        String recommendation;
        if (currencyStabilityScore > 85) {
            recommendation = "Very stable currency base.";
        } else if (currencyStabilityScore >= 60) {
            recommendation = "Moderately stable base currency.";
        } else {
            recommendation = "Volatile base currency, exercise caution.";
        }

        return new InsightsResponse(
                baseCurrency,
                strongestCurrencies,
                weakestCurrencies,
                avgRate,
                volatilityIndex,
                currencyStabilityScore,
                recommendation
        );
    }

    private void validateCurrency(String currency) {
        if (currency == null || !SUPPORTED_CURRENCIES.contains(currency.toUpperCase())) {
            throw new InvalidCurrencyException(currency);
        }
    }

    private void validateFormat(String format) {
        if (format == null || !SUPPORTED_FORMATS.contains(format.toLowerCase())) {
            throw new InvalidCurrencyException("Invalid format: " + format);
        }
    }
}
