package com.weather.weather_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.weather.weather_service.model.WeatherResponse;

@Service
public class WeatherProviderServiceImpl implements WeatherService {
    
    @Value("${openweathermap.api.url}")
    private String url;

    private final RestTemplate restTemplate;

    public WeatherProviderServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public WeatherResponse fetchWeather() {
        ResponseEntity<JsonNode> response = restTemplate.getForEntity(url, JsonNode.class);
        JsonNode body = response.getBody();
        double tempKelvin = body.get("main").get("temp").asDouble();
        double tempCelsius = tempKelvin - 273.15;
        double wind = body.get("wind").get("speed").asDouble();
        return new WeatherResponse(tempCelsius, wind);
    }
}
