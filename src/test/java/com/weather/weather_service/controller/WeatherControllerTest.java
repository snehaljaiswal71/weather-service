package com.weather.weather_service.controller;

import com.weather.weather_service.model.WeatherResponse;
import com.weather.weather_service.service.WeatherCheckService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public
class WeatherControllerTest {

    @Mock
    private WeatherCheckService weatherCheckService;

    @InjectMocks
    private WeatherController weatherController;

    private WeatherResponse mockWeatherResponse;

    @BeforeEach
    void setUp() {
        mockWeatherResponse = new WeatherResponse(25.5, 10.2);
    }

    @Test
    void test_DefaultCity() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockWeatherResponse, response.getBody());
        assertEquals(25.5, response.getBody().getTemperature(), 0.001);
        assertEquals(10.2, response.getBody().getWindSpeed(), 0.001);
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithDifferentCity() {
        WeatherResponse customResponse = new WeatherResponse(30.0, 15.0);
        when(weatherCheckService.getWeather()).thenReturn(customResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("sydney");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(customResponse, response.getBody());
        assertEquals(30.0, response.getBody().getTemperature(), 0.001);
        assertEquals(15.0, response.getBody().getWindSpeed(), 0.001);
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithNullCity() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather(null);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockWeatherResponse, response.getBody());
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithEmptyCity() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockWeatherResponse, response.getBody());
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithSpecialCharacters() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("new-york");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockWeatherResponse, response.getBody());
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithUpperCaseCity() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("LONDON");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockWeatherResponse, response.getBody());
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithNegativeValues() {
        WeatherResponse negativeResponse = new WeatherResponse(-5.0, -2.0);
        when(weatherCheckService.getWeather()).thenReturn(negativeResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(negativeResponse, response.getBody());
        assertEquals(-5.0, response.getBody().getTemperature(), 0.001);
        assertEquals(-2.0, response.getBody().getWindSpeed(), 0.001);
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithZeroValues() {
        WeatherResponse zeroResponse = new WeatherResponse(0.0, 0.0);
        when(weatherCheckService.getWeather()).thenReturn(zeroResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(zeroResponse, response.getBody());
        assertEquals(0.0, response.getBody().getTemperature(), 0.001);
        assertEquals(0.0, response.getBody().getWindSpeed(), 0.001);
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithLargeValues() {
        WeatherResponse largeResponse = new WeatherResponse(100.0, 50.0);
        when(weatherCheckService.getWeather()).thenReturn(largeResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(largeResponse, response.getBody());
        assertEquals(100.0, response.getBody().getTemperature(), 0.001);
        assertEquals(50.0, response.getBody().getWindSpeed(), 0.001);
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_WithDecimalValues() {
        WeatherResponse decimalResponse = new WeatherResponse(18.75, 7.89);
        when(weatherCheckService.getWeather()).thenReturn(decimalResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(decimalResponse, response.getBody());
        assertEquals(18.75, response.getBody().getTemperature(), 0.001);
        assertEquals(7.89, response.getBody().getWindSpeed(), 0.001);
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_MultipleCalls() {
        WeatherResponse response1 = new WeatherResponse(25.5, 10.2);
        WeatherResponse response2 = new WeatherResponse(30.0, 15.0);
        when(weatherCheckService.getWeather()).thenReturn(response1).thenReturn(response2);
        ResponseEntity<WeatherResponse> result1 = weatherController.getWeather("melbourne");
        ResponseEntity<WeatherResponse> result2 = weatherController.getWeather("sydney");
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(HttpStatus.OK, result1.getStatusCode());
        assertEquals(HttpStatus.OK, result2.getStatusCode());
        assertEquals(response1, result1.getBody());
        assertEquals(response2, result2.getBody());
        verify(weatherCheckService, times(2)).getWeather();
    }

    @Test
    void test_ServiceThrowsException() {
        when(weatherCheckService.getWeather()).thenThrow(new RuntimeException("Service unavailable"));
        assertThrows(RuntimeException.class, () -> weatherController.getWeather("melbourne"));
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_ResponseBodyNotNull() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTemperature());
        assertNotNull(response.getBody().getWindSpeed());
        verify(weatherCheckService, times(1)).getWeather();
    }

    @Test
    void test_ResponseHeaders() {
        when(weatherCheckService.getWeather()).thenReturn(mockWeatherResponse);
        ResponseEntity<WeatherResponse> response = weatherController.getWeather("melbourne");
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(weatherCheckService, times(1)).getWeather();
    }
} 