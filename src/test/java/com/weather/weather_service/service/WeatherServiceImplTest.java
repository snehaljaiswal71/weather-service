package com.weather.weather_service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.weather_service.model.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WeatherServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    private WeatherServiceImpl weatherService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        weatherService = new WeatherServiceImpl(restTemplate);
        ReflectionTestUtils.setField(weatherService, "url", "http://api.weatherstack.com/current?access_key=test&query=Melbourne");
    }

    @Test
    void testFetchWeatherSuccess() throws Exception {
        String jsonResponse = """
            {
                "current": {
                    "temperature": 25.5,
                    "wind_speed": 10.2
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherService.fetchWeather();
        assertNotNull(result);
        assertEquals(25.5, result.getTemperature(), 0.001);
        assertEquals(10.2, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherWithDecimalValues() throws Exception {
        String jsonResponse = """
            {
                "current": {
                    "temperature": 18.75,
                    "wind_speed": 7.89
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherService.fetchWeather();
        assertNotNull(result);
        assertEquals(18.75, result.getTemperature(), 0.001);
        assertEquals(7.89, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherWithNegativeValues() throws Exception {
        String jsonResponse = """
            {
                "current": {
                    "temperature": -5.0,
                    "wind_speed": -2.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherService.fetchWeather();
        assertNotNull(result);
        assertEquals(-5.0, result.getTemperature(), 0.001);
        assertEquals(-2.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherWithZeroValues() throws Exception {
        String jsonResponse = """
            {
                "current": {
                    "temperature": 0.0,
                    "wind_speed": 0.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherService.fetchWeather();
        assertNotNull(result);
        assertEquals(0.0, result.getTemperature(), 0.001);
        assertEquals(0.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherHttpError() {
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Bad Request"));
        assertThrows(HttpClientErrorException.class, () -> weatherService.fetchWeather());
    }

    @Test
    void testFetchWeatherNetworkError() {
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class)))
                .thenThrow(new RuntimeException("Network error"));
        assertThrows(RuntimeException.class, () -> weatherService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingTemperatureField() throws Exception {
        String jsonResponse = """
            {
                "current": {
                    "wind_speed": 10.2
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class)))
                .thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingWindSpeedField() throws Exception {
        String jsonResponse = """
            {
                "current": {
                    "temperature": 25.5
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingCurrentField() throws Exception {
        String jsonResponse = """
            {
                "other_field": "value"
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherService.fetchWeather());
    }

    @Test
    void testFetchWeatherNullResponseBody() {
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherService.fetchWeather());
    }
} 