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
public class WeatherProviderServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    private WeatherProviderServiceImpl weatherProviderService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        weatherProviderService = new WeatherProviderServiceImpl(restTemplate);
        ReflectionTestUtils.setField(weatherProviderService, "url", "http://api.openweathermap.org/data/2.5/weather?q=melbourne,AU&appid=test");
    }

    @Test
    void testFetchWeatherSuccess() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 300.0
                },
                "wind": {
                    "speed": 10.2
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class)))
                .thenReturn(responseEntity);
        WeatherResponse result = weatherProviderService.fetchWeather();
        assertNotNull(result);
        assertEquals(26.85, result.getTemperature(), 0.001);
        assertEquals(10.2, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherTemperatureConversion() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 273.15
                },
                "wind": {
                    "speed": 5.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherProviderService.fetchWeather();
        assertNotNull(result);
        assertEquals(0.0, result.getTemperature(), 0.001);
        assertEquals(5.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherNegativeTemperature() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 250.0
                },
                "wind": {
                    "speed": 15.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherProviderService.fetchWeather();
        assertNotNull(result);
        assertEquals(-23.15, result.getTemperature(), 0.001);
        assertEquals(15.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherWithDecimalValues() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 295.67
                },
                "wind": {
                    "speed": 7.89
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherProviderService.fetchWeather();
        assertNotNull(result);
        assertEquals(22.52, result.getTemperature(), 0.001);
        assertEquals(7.89, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherZeroKelvin() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 0.0
                },
                "wind": {
                    "speed": 0.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherProviderService.fetchWeather();
        assertNotNull(result);
        assertEquals(-273.15, result.getTemperature(), 0.001);
        assertEquals(0.0, result.getWindSpeed(), 0.001);
    }

    @Test
    void testFetchWeatherHttpError() {
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED, "Unauthorized"));
        assertThrows(HttpClientErrorException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherNetworkError() {
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class)))
                .thenThrow(new RuntimeException("Network error"));
        assertThrows(RuntimeException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingMainField() throws Exception {
        String jsonResponse = """
            {
                "wind": {
                    "speed": 10.2
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingWindField() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 300.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingTempField() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "pressure": 1013.25
                },
                "wind": {
                    "speed": 10.2
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherMissingSpeedField() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 300.0
                },
                "wind": {
                    "direction": "N"
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class)))
                .thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherNullResponseBody() {
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class)))
                .thenReturn(responseEntity);
        assertThrows(NullPointerException.class, () -> weatherProviderService.fetchWeather());
    }

    @Test
    void testFetchWeatherExtremeHighTemperature() throws Exception {
        String jsonResponse = """
            {
                "main": {
                    "temp": 500.0
                },
                "wind": {
                    "speed": 25.0
                }
            }
            """;
        JsonNode responseBody = objectMapper.readTree(jsonResponse);
        ResponseEntity<JsonNode> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(JsonNode.class))).thenReturn(responseEntity);
        WeatherResponse result = weatherProviderService.fetchWeather();
        assertNotNull(result);
        assertEquals(226.85, result.getTemperature(), 0.001);
        assertEquals(25.0, result.getWindSpeed(), 0.001);
    }
} 