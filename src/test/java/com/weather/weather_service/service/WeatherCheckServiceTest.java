package com.weather.weather_service.service;

import com.weather.weather_service.model.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WeatherCheckServiceTest {

    @Mock
    private WeatherServiceImpl primary;

    @Mock
    private WeatherProviderServiceImpl fallback;

    @InjectMocks
    private WeatherCheckService weatherCheckService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testPrimaryServiceSuccess() {
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(primary.fetchWeather()).thenReturn(expectedResponse);
        WeatherResponse result = weatherCheckService.getWeather();
        assertNotNull(result);
        assertEquals(expectedResponse, result);
        verify(primary, times(1)).fetchWeather();
        verify(fallback, never()).fetchWeather();
    }

    @Test
    void testPrimaryServiceFails_FallbackSuccess() {
        WeatherResponse fallbackResponse = new WeatherResponse(22.0, 8.5);
        when(primary.fetchWeather()).thenThrow(new RuntimeException("Primary service failed"));
        when(fallback.fetchWeather()).thenReturn(fallbackResponse);
        WeatherResponse result = weatherCheckService.getWeather();
        assertNotNull(result);
        assertEquals(fallbackResponse, result);
        verify(primary, times(1)).fetchWeather();
        verify(fallback, times(1)).fetchWeather();
    }

    @Test
    void testBothServicesFail_NoPreviousResponse() {
        when(primary.fetchWeather()).thenThrow(new RuntimeException("Primary service failed"));
        when(fallback.fetchWeather()).thenThrow(new RuntimeException("Fallback service failed"));
        RuntimeException exception = assertThrows(RuntimeException.class, () -> weatherCheckService.getWeather());
        assertTrue(exception.getMessage().contains("All weather providers failed"));
        verify(primary, times(1)).fetchWeather();
        verify(fallback, times(1)).fetchWeather();
    }

    @Test
    void testPrimaryServiceFailsWithSpecificException() {
        WeatherResponse fallbackResponse = new WeatherResponse(18.5, 12.0);
        when(primary.fetchWeather()).thenThrow(new IllegalArgumentException("Invalid API key"));
        when(fallback.fetchWeather()).thenReturn(fallbackResponse);
        WeatherResponse result = weatherCheckService.getWeather();
        assertNotNull(result);
        assertEquals(fallbackResponse, result);
        verify(primary, times(1)).fetchWeather();
        verify(fallback, times(1)).fetchWeather();
    }

    @Test
    void testWithNegativeValues() {
        WeatherResponse expectedResponse = new WeatherResponse(-5.0, -2.0);
        when(primary.fetchWeather()).thenReturn(expectedResponse);
        WeatherResponse result = weatherCheckService.getWeather();
        assertNotNull(result);
        assertEquals(expectedResponse, result);
        assertEquals(-5.0, result.getTemperature(), 0.001);
        assertEquals(-2.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testWithZeroValues() {
        WeatherResponse expectedResponse = new WeatherResponse(0.0, 0.0);
        when(primary.fetchWeather()).thenReturn(expectedResponse);
        WeatherResponse result = weatherCheckService.getWeather();
        assertNotNull(result);
        assertEquals(expectedResponse, result);
        assertEquals(0.0, result.getTemperature(), 0.001);
        assertEquals(0.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testWithLargeValues() {
        WeatherResponse expectedResponse = new WeatherResponse(100.0, 50.0);
        when(primary.fetchWeather()).thenReturn(expectedResponse);
        WeatherResponse result = weatherCheckService.getWeather();
        assertNotNull(result);
        assertEquals(expectedResponse, result);
        assertEquals(100.0, result.getTemperature(), 0.001);
        assertEquals(50.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testMultipleCallsWithSameResult() {
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(primary.fetchWeather()).thenReturn(expectedResponse);
        WeatherResponse result1 = weatherCheckService.getWeather();
        WeatherResponse result2 = weatherCheckService.getWeather();
        WeatherResponse result3 = weatherCheckService.getWeather();
        assertEquals(expectedResponse, result1);
        assertEquals(expectedResponse, result2);
        assertEquals(expectedResponse, result3);
        verify(primary, times(1)).fetchWeather();
        verify(fallback, never()).fetchWeather();
    }

    @Test
    void testServiceRecovery() {
        WeatherResponse fallbackResponse = new WeatherResponse(22.0, 8.5);
        WeatherResponse primaryResponse = new WeatherResponse(25.5, 10.2);
        when(primary.fetchWeather())
                .thenThrow(new RuntimeException("Primary service failed"))
                .thenReturn(primaryResponse);
        when(fallback.fetchWeather()).thenReturn(fallbackResponse);
        WeatherResponse result1 = weatherCheckService.getWeather();
        assertEquals(fallbackResponse, result1);
        WeatherResponse result2 = weatherCheckService.getWeather();
        assertEquals(fallbackResponse, result2);
        verify(primary, times(1)).fetchWeather();
        verify(fallback, times(1)).fetchWeather();
    }

    @Test
    void testCacheExpiration() throws InterruptedException {
        WeatherResponse firstResponse = new WeatherResponse(25.5, 10.2);
        WeatherResponse secondResponse = new WeatherResponse(30.0, 15.0);
        when(primary.fetchWeather()).thenReturn(firstResponse).thenReturn(secondResponse);
        WeatherResponse result1 = weatherCheckService.getWeather();
        assertEquals(firstResponse, result1);
        Thread.sleep(3500);
        WeatherResponse result2 = weatherCheckService.getWeather();
        assertEquals(secondResponse, result2);
        verify(primary, times(2)).fetchWeather();
    }

    @Test
    void testStaleDataServedWhenAllProvidersFail() {
        WeatherResponse cachedResponse = new WeatherResponse(20.0, 5.0);
        when(primary.fetchWeather()).thenReturn(cachedResponse);
        WeatherResponse result1 = weatherCheckService.getWeather();
        assertEquals(cachedResponse, result1);
        WeatherResponse result2 = weatherCheckService.getWeather();
        assertEquals(cachedResponse, result2);
        verify(primary, times(1)).fetchWeather();
        verify(fallback, never()).fetchWeather();
    }

    @Test
    void testStaleDataServedAfterCacheExpiration() throws InterruptedException {
        WeatherResponse cachedResponse = new WeatherResponse(20.0, 5.0);
        when(primary.fetchWeather()).thenReturn(cachedResponse);
        WeatherResponse result1 = weatherCheckService.getWeather();
        assertEquals(cachedResponse, result1);
        Thread.sleep(3500);
        when(primary.fetchWeather()).thenThrow(new RuntimeException("Primary failed"));
        when(fallback.fetchWeather()).thenThrow(new RuntimeException("Fallback failed"));
        WeatherResponse result2 = weatherCheckService.getWeather();
        assertEquals(cachedResponse, result2);
        verify(primary, times(2)).fetchWeather();
        verify(fallback, times(1)).fetchWeather();
    }
} 