package com.weather.weather_service.service;

import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import com.weather.weather_service.model.WeatherResponse;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class WeatherCheckService {

    private final WeatherServiceImpl primary;
    private final WeatherProviderServiceImpl fallback;

    private final Map<String, CachedWeatherData> weatherCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_SECONDS = 3;
    private static final String CACHE_KEY = "melbourne_weather";

    public WeatherCheckService(WeatherServiceImpl primary, WeatherProviderServiceImpl fallback) {
        this.primary = primary;
        this.fallback = fallback;
    }
    
    public WeatherResponse getWeather() {
        CachedWeatherData cachedData = weatherCache.get(CACHE_KEY);
        if (cachedData != null && !cachedData.isExpired()) {
            return cachedData.getWeatherResponse();
        }
        try {
            WeatherResponse freshData = fetchFromProviders();
            weatherCache.put(CACHE_KEY, new CachedWeatherData(freshData, Instant.now()));
            return freshData;
        } catch (Exception e) {
            if (cachedData != null) {
                return cachedData.getWeatherResponse();
            }
            throw new RuntimeException("All weather providers failed and no cached data available");
        }
    }
    
    private WeatherResponse fetchFromProviders() {
        try {
            return primary.fetchWeather();
        } catch (Exception e1) {
            try {
                return fallback.fetchWeather();
            } catch (Exception e2) {
                throw new RuntimeException("All weather providers failed");
            }
        }
    }

    private static class CachedWeatherData {
        private final WeatherResponse weatherResponse;
        private final Instant timestamp;
        
        public CachedWeatherData(WeatherResponse weatherResponse, Instant timestamp) {
            this.weatherResponse = weatherResponse;
            this.timestamp = timestamp;
        }
        
        public WeatherResponse getWeatherResponse() {
            return weatherResponse;
        }
        
        public boolean isExpired() {
            return Instant.now().isAfter(timestamp.plusSeconds(CACHE_TTL_SECONDS));
        }
    }
}
