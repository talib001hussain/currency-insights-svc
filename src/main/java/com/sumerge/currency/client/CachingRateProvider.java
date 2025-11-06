package com.sumerge.currency.client;

import com.sumerge.currency.model.ExchangeRateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Caching implementation of ThirdPartyRateProvider that reduces the number of calls to the expensive third-party APIs.
 * It caches exchange rates for each base currency and refreshes them once per day.
 */
@Component
@Qualifier("cachingRateProvider")
public class CachingRateProvider implements ThirdPartyRateProvider {
    
    private static final Logger logger = LoggerFactory.getLogger(CachingRateProvider.class);
    
    private final Map<String, ExchangeRateResponse> cache = new ConcurrentHashMap<>();
    private final Map<String, LocalDate> lastUpdated = new ConcurrentHashMap<>();
    
    @Autowired
    private ExchangeRateApiProvider exchangeRateApiProvider;
    
    @Autowired
    private FrankfurterApiProvider frankfurterApiProvider;
    
    @Value("${currency.cache.ttl.hours:24}")
    private int cacheTtlHours;
    
    @Override
    public ExchangeRateResponse getRates(String baseCurrency) throws Exception {
        logger.info("Getting rates for base currency: {} (cache: {})", baseCurrency, cache.containsKey(baseCurrency) ? "HIT" : "MISS");
        
        // Check if we have a cached response for this base currency
        if (cache.containsKey(baseCurrency)) {
            LocalDate lastUpdate = lastUpdated.get(baseCurrency);
            LocalDate now = LocalDate.now();
            
            // If the cache is still valid (less than cacheTtlHours old), return it
            if (lastUpdate != null && lastUpdate.equals(now)) {
                logger.info("Cache hit for base currency: {}", baseCurrency);
                return cache.get(baseCurrency);
            }
        }
        
        // Cache miss or expired, fetch from providers
        logger.info("Cache miss or expired for base currency: {}, fetching from providers", baseCurrency);
        ExchangeRateResponse response = fetchFromProviders(baseCurrency);
        
        // Update cache
        cache.put(baseCurrency, response);
        lastUpdated.put(baseCurrency, LocalDate.now());
        
        return response;
    }
    
    /**
     * Scheduled task to refresh the cache daily.
     * This ensures we have fresh data even if no one requests it.
     */
    @Scheduled(cron = "${currency.cache.refresh.cron:0 0 0 * * ?}") // Default: midnight every day
    public void refreshCache() {
        logger.info("Refreshing exchange rate cache");
        
        for (String baseCurrency : cache.keySet()) {
            try {
                ExchangeRateResponse response = fetchFromProviders(baseCurrency);
                cache.put(baseCurrency, response);
                lastUpdated.put(baseCurrency, LocalDate.now());
                logger.info("Refreshed cache for base currency: {}", baseCurrency);
            } catch (Exception e) {
                logger.error("Failed to refresh cache for base currency: {}", baseCurrency, e);
                // Continue with other currencies even if one fails
            }
        }
    }
    
    private ExchangeRateResponse fetchFromProviders(String baseCurrency) throws Exception {
        try {
            return exchangeRateApiProvider.getRates(baseCurrency);
        } catch (Exception e) {
            logger.warn("Failed to fetch rates from ExchangeRateApi, trying FrankfurterApi", e);
            try {
                return frankfurterApiProvider.getRates(baseCurrency);
            } catch (Exception ex) {
                logger.error("Failed to fetch rates from both providers", ex);
                throw new Exception("Failed to fetch exchange rates from any provider", ex);
            }
        }
    }
}