package com.cuccorese.galaxy.web;

import com.cuccorese.galaxy.domain.Coordinate;
import com.cuccorese.galaxy.domain.ForecastHistory;
import com.cuccorese.galaxy.domain.Galaxy;
import com.cuccorese.galaxy.domain.Weather;
import com.cuccorese.galaxy.service.GalaxySystemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GalaxySystemControllerTest {

    private MockMvc mockMvc;
    private GalaxySystemService galaxySystemService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        galaxySystemService = mock(GalaxySystemService.class);
        GalaxySystemController controller = new GalaxySystemController();
        ReflectionTestUtils.setField(controller, "galaxySystemService", galaxySystemService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testCreateGalaxy() throws Exception {
        Coordinate coords = new Coordinate(0.0, 0.0);
        Galaxy g = new Galaxy("Andromeda", null, null);

        when(galaxySystemService.createGalaxy(eq("Andromeda"), eq("Sun"), any(Coordinate.class))).thenReturn(g);

        mockMvc.perform(put("/api/galaxySystem/create")
                        .param("galaxyName", "Andromeda")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(coords)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Andromeda"));
    }

    @Test
    void testFindAll() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.findAll()).thenReturn(List.of(g));

        mockMvc.perform(get("/api/galaxySystem/findAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("MilkyWay"));
    }

    @Test
    void testAddPlanetToGalaxy() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.addPlanet(eq(1L), eq("Ferengi"), eq(500.0), eq(1.0), eq(true)))
                .thenReturn(g);

        mockMvc.perform(put("/api/galaxySystem/addPlanet")
                        .param("name", "Ferengi")
                        .param("galaxyId", "1")
                        .param("distanceToSun", "500.0")
                        .param("angularVelocity", "1.0")
                        .param("rotationOrientation", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("MilkyWay"));
    }

    @Test
    void testWeather() throws Exception {
        ForecastHistory fh = new ForecastHistory();
        fh.setDayNumber(5);
        fh.setWeather(Weather.DROUGHT);

        when(galaxySystemService.findForecastHistory(5, -1L)).thenReturn(fh);

        mockMvc.perform(get("/api/galaxySystem/clima")
                        .param("dia", "5")
                        .param("galaxyId", "-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dia").value(5))
                .andExpect(jsonPath("$.clima").value(Weather.DROUGHT.getWeather()));
    }
}
