package com.weather.solar.infrastructure.rest;

import com.weather.solar.application.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeatherController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    @Test
    void shouldHandleIllegalArgumentException() throws Exception {
        // Arrange
        given(weatherService.getForecastForDay(-1))
                .willThrow(new IllegalArgumentException("El día debe ser mayor o igual a 0."));

        // Act & Assert
        mockMvc.perform(get("/clima").param("dia", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.mensaje").value("El día debe ser mayor o igual a 0."));
    }

    @Test
    void shouldHandleMissingParameterException() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/clima"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.mensaje").value("El parámetro 'dia' es requerido."));
    }

    @Test
    void shouldHandleTypeMismatchException() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/clima").param("dia", "invalid_number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.mensaje").value("El parámetro 'dia' debe ser un número entero válido."));
    }

    @Test
    void shouldHandleGeneralException() throws Exception {
        // Arrange
        given(weatherService.getForecastForDay(566))
                .willThrow(new RuntimeException("Unexpected exception"));

        // Act & Assert
        mockMvc.perform(get("/clima").param("dia", "566"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.mensaje").value("Ha ocurrido un error interno en el servidor."));
    }
}
