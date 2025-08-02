package com.weather.weather_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.weather.weather_service.model.WeatherResponse;

@Service
public class WeatherServiceImpl implements WeatherService {
    
    @Value("${weatherstack.api.url}")
    private String url;

    private final RestTemplate restTemplate;

    public WeatherServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public WeatherResponse fetchWeather() {
        ResponseEntity<JsonNode> response = restTemplate.getForEntity(url, JsonNode.class);
        JsonNode body = response.getBody();
        double temp = body.get("current").get("temperature").asDouble();
        double wind = body.get("current").get("wind_speed").asDouble();
        return new WeatherResponse(temp, wind);
    }
}
