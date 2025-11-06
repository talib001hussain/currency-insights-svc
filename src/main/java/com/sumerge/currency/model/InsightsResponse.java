package com.sumerge.currency.model;

import java.util.List;
import java.util.Map;

/**
 * Model class representing the response from the insights API.
 */
public class InsightsResponse {
    private String baseCurrency;
    private List<Map.Entry<String, Double>> strongestCurrencies;
    private List<Map.Entry<String, Double>> weakestCurrencies;
    private double averageExchangeRate;
    private double volatilityIndex;
    private double currencyStabilityScore;
    private String recommendation;

    public InsightsResponse() {
    }

    public InsightsResponse(String baseCurrency, List<Map.Entry<String, Double>> strongestCurrencies,
                           List<Map.Entry<String, Double>> weakestCurrencies, double averageExchangeRate,
                           double volatilityIndex, double currencyStabilityScore, String recommendation) {
        this.baseCurrency = baseCurrency;
        this.strongestCurrencies = strongestCurrencies;
        this.weakestCurrencies = weakestCurrencies;
        this.averageExchangeRate = averageExchangeRate;
        this.volatilityIndex = volatilityIndex;
        this.currencyStabilityScore = currencyStabilityScore;
        this.recommendation = recommendation;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    public List<Map.Entry<String, Double>> getStrongestCurrencies() {
        return strongestCurrencies;
    }

    public void setStrongestCurrencies(List<Map.Entry<String, Double>> strongestCurrencies) {
        this.strongestCurrencies = strongestCurrencies;
    }

    public List<Map.Entry<String, Double>> getWeakestCurrencies() {
        return weakestCurrencies;
    }

    public void setWeakestCurrencies(List<Map.Entry<String, Double>> weakestCurrencies) {
        this.weakestCurrencies = weakestCurrencies;
    }

    public double getAverageExchangeRate() {
        return averageExchangeRate;
    }

    public void setAverageExchangeRate(double averageExchangeRate) {
        this.averageExchangeRate = averageExchangeRate;
    }

    public double getVolatilityIndex() {
        return volatilityIndex;
    }

    public void setVolatilityIndex(double volatilityIndex) {
        this.volatilityIndex = volatilityIndex;
    }

    public double getCurrencyStabilityScore() {
        return currencyStabilityScore;
    }

    public void setCurrencyStabilityScore(double currencyStabilityScore) {
        this.currencyStabilityScore = currencyStabilityScore;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}