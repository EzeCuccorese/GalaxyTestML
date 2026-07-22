package com.cuccorese.galaxy.web;

import com.cuccorese.galaxy.domain.Coordinate;
import com.cuccorese.galaxy.domain.ForecastHistory;
import com.cuccorese.galaxy.domain.Galaxy;
import com.cuccorese.galaxy.domain.Weather;
import com.cuccorese.galaxy.dto.AddPlanetRequestDto;
import com.cuccorese.galaxy.dto.CreateGalaxyRequestDto;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

        CreateGalaxyRequestDto request = new CreateGalaxyRequestDto("Andromeda", null, "Sun", coords);

        mockMvc.perform(post("/api/galaxy-system/galaxies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Andromeda"));
    }

    @Test
    void testCreateGalaxy_FallbackName() throws Exception {
        Coordinate coords = new Coordinate(0.0, 0.0);
        Galaxy g = new Galaxy("Andromeda", null, null);

        when(galaxySystemService.createGalaxy(eq("Andromeda"), eq("Sun"), any(Coordinate.class))).thenReturn(g);

        CreateGalaxyRequestDto request = new CreateGalaxyRequestDto(null, "Andromeda", null, coords);

        mockMvc.perform(post("/api/galaxy-system/galaxies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Andromeda"));
    }

    @Test
    void testFindAll() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.findAll()).thenReturn(List.of(g));

        mockMvc.perform(get("/api/galaxy-system/galaxies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("MilkyWay"));
    }

    @Test
    void testAddPlanetToGalaxy() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.addPlanet(eq(1L), eq("Ferengi"), eq(500.0), eq(1.0), eq(true)))
                .thenReturn(g);

        AddPlanetRequestDto request = new AddPlanetRequestDto(1L, "Ferengi", 500.0, 1.0, true, null);

        mockMvc.perform(post("/api/galaxy-system/galaxies/planets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("MilkyWay"));
    }

    @Test
    void testAddPlanetToGalaxy_DefaultGalaxyIdAndFallbackRotation() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.addPlanet(eq(-1L), eq("Ferengi"), eq(500.0), eq(1.0), eq(true)))
                .thenReturn(g);

        AddPlanetRequestDto request = new AddPlanetRequestDto(null, "Ferengi", 500.0, 1.0, null, true);

        mockMvc.perform(post("/api/galaxy-system/galaxies/planets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("MilkyWay"));
    }

    @Test
    void testAddPlanetToGalaxyWithId() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.addPlanet(eq(1L), eq("Ferengi"), eq(500.0), eq(1.0), eq(true)))
                .thenReturn(g);

        AddPlanetRequestDto request = new AddPlanetRequestDto(null, "Ferengi", 500.0, 1.0, true, null);

        mockMvc.perform(post("/api/galaxy-system/galaxies/1/planets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("MilkyWay"));
    }

    @Test
    void testAddPlanetToGalaxyWithId_FallbackRotation() throws Exception {
        Galaxy g = new Galaxy("MilkyWay", null, null);
        when(galaxySystemService.addPlanet(eq(1L), eq("Ferengi"), eq(500.0), eq(1.0), eq(true)))
                .thenReturn(g);

        AddPlanetRequestDto request = new AddPlanetRequestDto(null, "Ferengi", 500.0, 1.0, null, true);

        mockMvc.perform(post("/api/galaxy-system/galaxies/1/planets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("MilkyWay"));
    }

    @Test
    void testWeather_WithDayParam() throws Exception {
        ForecastHistory fh = new ForecastHistory();
        fh.setDayNumber(5);
        fh.setWeather(Weather.DROUGHT);

        when(galaxySystemService.findForecastHistory(5, -1L)).thenReturn(fh);

        mockMvc.perform(get("/api/galaxy-system/weather")
                        .param("day", "5")
                        .param("galaxyId", "-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dia").value(5))
                .andExpect(jsonPath("$.clima").value(Weather.DROUGHT.getWeather()));
    }

    @Test
    void testWeather_WithDiaParam() throws Exception {
        ForecastHistory fh = new ForecastHistory();
        fh.setDayNumber(10);
        fh.setWeather(Weather.HEAVY_RAINS);

        when(galaxySystemService.findForecastHistory(10, 1L)).thenReturn(fh);

        mockMvc.perform(get("/api/galaxy-system/weather")
                        .param("dia", "10")
                        .param("galaxyId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dia").value(10))
                .andExpect(jsonPath("$.clima").value(Weather.HEAVY_RAINS.getWeather()));
    }
}
