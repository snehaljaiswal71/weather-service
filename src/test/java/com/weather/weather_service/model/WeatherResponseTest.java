package com.weather.weather_service.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WeatherResponseTest {

    @Test
    void testConstructorAndGetters() {
        double temperature = 25.5;
        double windSpeed = 10.2;
        WeatherResponse response = new WeatherResponse(temperature, windSpeed);
        assertEquals(temperature, response.getTemperature(), 0.001);
        assertEquals(windSpeed, response.getWindSpeed(), 0.001);
    }

    @Test
    void testSetters() {
        WeatherResponse response = new WeatherResponse(20.0, 5.0);
        response.setTemperature(30.0);
        response.setWindSpeed(15.0);
        assertEquals(30.0, response.getTemperature(), 0.001);
        assertEquals(15.0, response.getWindSpeed(), 0.001);
    }

    @Test
    void testToString() {
        WeatherResponse response = new WeatherResponse(25.5, 10.2);
        String expected = "WeatherResponse{temperature=25.5, windSpeed=10.2}";
        assertEquals(expected, response.toString());
    }

    @Test
    void testNegativeValues() {
        WeatherResponse response = new WeatherResponse(-5.0, -2.0);
        assertEquals(-5.0, response.getTemperature(), 0.001);
        assertEquals(-2.0, response.getWindSpeed(), 0.001);
    }

    @Test
    void testZeroValues() {
        WeatherResponse response = new WeatherResponse(0.0, 0.0);
        assertEquals(0.0, response.getTemperature(), 0.001);
        assertEquals(0.0, response.getWindSpeed(), 0.001);
    }

    @Test
    void testLargeValues() {
        WeatherResponse response = new WeatherResponse(100.0, 50.0);
        assertEquals(100.0, response.getTemperature(), 0.001);
        assertEquals(50.0, response.getWindSpeed(), 0.001);
    }
} 