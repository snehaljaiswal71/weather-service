package com.weather.weather_service.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import com.weather.weather_service.model.WeatherResponse;

@Service
public class MockWeatherService implements WeatherService {
    
    @Override
    public WeatherResponse fetchWeather() {
        return new WeatherResponse(25.0, 15.0);
    }
} 