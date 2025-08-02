package com.weather.weather_service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.weather_service.model.WeatherResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "weatherstack.api.url=http://test.weatherstack.com/current?access_key=test&query=Melbourne",
    "openweathermap.api.url=http://test.openweathermap.org/data/2.5/weather?q=melbourne,AU&appid=test"
})
class WeatherServiceIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private com.weather.weather_service.service.WeatherCheckService weatherCheckService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
        assertNotNull(webApplicationContext);
    }

    @Test
    void testWeatherEndpointDefaultCity() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(25.5))
                .andExpect(jsonPath("$.wind_speed").value(10.2));
    }

    @Test
    void testWeatherEndpointWithoutCityParameter() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(22.0, 8.5);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(22.0))
                .andExpect(jsonPath("$.wind_speed").value(8.5));
    }

    @Test
    void testWeatherEndpointWithDifferentCity() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(30.0, 15.0);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "sydney")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(30.0))
                .andExpect(jsonPath("$.wind_speed").value(15.0));
    }

    @Test
    void testWeatherEndpointWithNegativeValues() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(-5.0, -2.0);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(-5.0))
                .andExpect(jsonPath("$.wind_speed").value(-2.0));
    }

    @Test
    void testWeatherEndpointWithZeroValues() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(0.0, 0.0);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(0.0))
                .andExpect(jsonPath("$.wind_speed").value(0.0));
    }

    @Test
    void testWeatherEndpointWithDecimalValues() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(18.75, 7.89);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(18.75))
                .andExpect(jsonPath("$.wind_speed").value(7.89));
    }

    @Test
    void testWeatherEndpointWithLargeValues() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(100.0, 50.0);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(100.0))
                .andExpect(jsonPath("$.wind_speed").value(50.0));
    }

    @Test
    void testWeatherEndpointWithSpecialCharacters() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "new-york")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(25.5))
                .andExpect(jsonPath("$.wind_speed").value(10.2));
    }

    @Test
    void testWeatherEndpointWithUpperCaseCity() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "LONDON")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(25.5))
                .andExpect(jsonPath("$.wind_speed").value(10.2));
    }

    @Test
    void testWeatherEndpointWithEmptyCity() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(25.5))
                .andExpect(jsonPath("$.wind_speed").value(10.2));
    }

    @Test
    void testWeatherEndpointWithNullCity() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", (String) null)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.temperature_degrees").value(25.5))
                .andExpect(jsonPath("$.wind_speed").value(10.2));
    }

    @Test
    void testWeatherEndpointResponseStructure() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isMap())
                .andExpect(jsonPath("$.temperature_degrees").exists())
                .andExpect(jsonPath("$.wind_speed").exists())
                .andExpect(jsonPath("$.temperature_degrees").isNumber())
                .andExpect(jsonPath("$.wind_speed").isNumber());
    }

    @Test
    void testWeatherEndpointHeaders() throws Exception {
        setupMockMvc();
        WeatherResponse expectedResponse = new WeatherResponse(25.5, 10.2);
        when(weatherCheckService.getWeather()).thenReturn(expectedResponse);
        mockMvc.perform(get("/v1/weather")
                .param("city", "melbourne")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"));
    }

    @Test
    void testWeatherEndpointMultipleRequests() throws Exception {
        setupMockMvc();
        WeatherResponse response1 = new WeatherResponse(25.5, 10.2);
        WeatherResponse response2 = new WeatherResponse(30.0, 15.0);
        when(weatherCheckService.getWeather()).thenReturn(response1).thenReturn(response2);
        mockMvc.perform(get("/v1/weather").param("city", "melbourne").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperature_degrees").value(25.5)).andExpect(jsonPath("$.wind_speed").value(10.2));
        mockMvc.perform(get("/v1/weather").param("city", "sydney").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
                .andExpect(jsonPath("$.temperature_degrees").value(30.0))
                .andExpect(jsonPath("$.wind_speed").value(15.0));
    }

    private void setupMockMvc() {
        if (mockMvc == null) {
            mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
            objectMapper = new ObjectMapper();
        }
    }
} 