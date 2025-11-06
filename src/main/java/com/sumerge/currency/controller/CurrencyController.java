package com.sumerge.currency.controller;

import com.sumerge.currency.model.ExchangeRateResponse;
import com.sumerge.currency.model.InsightsResponse;
import com.sumerge.currency.service.CurrencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for currency-related endpoints.
 */
@RestController
@RequestMapping("/api/rates")
public class CurrencyController {
    
    private static final Logger logger = LoggerFactory.getLogger(CurrencyController.class);
    
    @Autowired
    private CurrencyService currencyService;
    
    /**
     * Get the list of supported currencies.
     * 
     * @return list of currency codes
     */
    @GetMapping("/supported")
    public ResponseEntity<List<String>> getSupportedCurrencies() {
        logger.info("Getting supported currencies");
        return ResponseEntity.ok(currencyService.getSupportedCurrencies());
    }
    
    /**
     * Get the latest exchange rates for the specified base currency.
     * 
     * @param baseCurrency the base currency code
     * @return exchange rate response
     */
    @GetMapping("/latest/{baseCurrency}")
    public ResponseEntity<ExchangeRateResponse> getLatestRates(@PathVariable String baseCurrency) {
        logger.info("Getting latest rates for base currency: {}", baseCurrency);
        ExchangeRateResponse response = currencyService.getLatestRates(baseCurrency);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Export exchange rates in the specified format.
     * 
     * @param baseCurrency the base currency code
     * @param format the export format (json, csv, txt)
     * @return the exported data
     */
    @GetMapping("/export/{baseCurrency}")
    public ResponseEntity<byte[]> exportRates(
            @PathVariable String baseCurrency,
            @RequestParam(defaultValue = "txt") String format) {
        
        logger.info("Exporting rates for base currency: {} in format: {}", baseCurrency, format);
        byte[] data = currencyService.exportRates(baseCurrency, format);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + baseCurrency + "_rates." + format);
        
        MediaType mediaType = switch (format.toLowerCase()) {
            case "json" -> MediaType.APPLICATION_JSON;
            case "csv" -> MediaType.parseMediaType("text/csv");
            default -> MediaType.TEXT_PLAIN;
        };

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(mediaType)
                .body(data);
    }
    
    /**
     * Get insights for the specified base currency.
     * 
     * @param baseCurrency the base currency code
     * @return insights response
     */
    @GetMapping("/insights/{baseCurrency}")
    public ResponseEntity<InsightsResponse> getInsights(@PathVariable String baseCurrency) {
        logger.info("Getting insights for base currency: {}", baseCurrency);
        InsightsResponse response = currencyService.getInsights(baseCurrency);
        return ResponseEntity.ok(response);
    }
}