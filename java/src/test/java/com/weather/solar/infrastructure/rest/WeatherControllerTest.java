package com.weather.solar.infrastructure.rest;

import com.weather.solar.application.service.WeatherService;
import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.model.WeatherType;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeatherController.class)
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    @Test
    void shouldReturnWeatherForDay() throws Exception {
        // Arrange
        final int dia = 566;
        given(weatherService.getForecastForDay(dia))
                .willReturn(new WeatherForecast(dia, WeatherType.LLUVIA, 1200.0));

        // Act & Assert
        mockMvc.perform(get("/clima").param("dia", String.valueOf(dia))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dia").value(566))
                .andExpect(jsonPath("$.clima").value("lluvia"));
    }

    @Test
    void shouldReturnWeatherStats() throws Exception {
        // Arrange
        final WeatherStatResponse statResponse = new WeatherStatResponse(
                40, 560, 72, 3500.0, 10, 3040, 3650
        );
        given(weatherService.get10YearStats()).willReturn(statResponse);

        // Act & Assert
        mockMvc.perform(get("/clima/stat")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodosSequia").value(40))
                .andExpect(jsonPath("$.periodosLluvia").value(560))
                .andExpect(jsonPath("$.diaMaximoLluvia").value(72))
                .andExpect(jsonPath("$.maximoPerimetroLluvia").value(3500.0))
                .andExpect(jsonPath("$.periodosOptimos").value(10))
                .andExpect(jsonPath("$.periodosNormales").value(3040))
                .andExpect(jsonPath("$.totalDias").value(3650));
    }
}
