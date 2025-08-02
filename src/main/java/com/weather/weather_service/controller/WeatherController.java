package com.weather.weather_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.weather.weather_service.model.WeatherResponse;
import com.weather.weather_service.service.WeatherCheckService;

@RestController
@RequestMapping("/v1")
public class WeatherController {

    private final WeatherCheckService weatherCheckService;

    public WeatherController(WeatherCheckService weatherCheckService) {
        this.weatherCheckService = weatherCheckService;
    }

    @GetMapping("/weather")
    public ResponseEntity<WeatherResponse> getWeather(@RequestParam(required = false) String city) {
        return ResponseEntity.ok(weatherCheckService.getWeather());
    }
}
