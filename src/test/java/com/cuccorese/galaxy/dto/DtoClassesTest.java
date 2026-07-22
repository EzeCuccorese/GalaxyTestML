package com.cuccorese.galaxy.dto;

import com.cuccorese.galaxy.domain.Coordinate;
import com.cuccorese.galaxy.domain.ForecastHistory;
import com.cuccorese.galaxy.domain.Galaxy;
import com.cuccorese.galaxy.domain.Planet;
import com.cuccorese.galaxy.domain.Star;
import com.cuccorese.galaxy.domain.Weather;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DtoClassesTest {

    @Test
    void testCreateGalaxyRequestDto() {
        Coordinate coords = new Coordinate(0.0, 0.0);
        CreateGalaxyRequestDto dto1 = new CreateGalaxyRequestDto();
        dto1.setGalaxyName("MilkyWay");
        dto1.setName("MilkyWay");
        dto1.setSunName("Sun");
        dto1.setSunCoordinates(coords);

        assertEquals("MilkyWay", dto1.getGalaxyName());
        assertEquals("MilkyWay", dto1.getName());
        assertEquals("Sun", dto1.getSunName());
        assertEquals(coords, dto1.getSunCoordinates());

        CreateGalaxyRequestDto dto2 = new CreateGalaxyRequestDto("MilkyWay", "MilkyWay", "Sun", coords);
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotNull(dto1.toString());
    }

    @Test
    void testAddPlanetRequestDto() {
        AddPlanetRequestDto dto1 = new AddPlanetRequestDto();
        dto1.setGalaxyId(1L);
        dto1.setName("Ferengi");
        dto1.setDistanceToSun(500.0);
        dto1.setAngularVelocity(1.0);
        dto1.setRotationOrientation(true);
        dto1.setRotation(true);

        assertEquals(1L, dto1.getGalaxyId());
        assertEquals("Ferengi", dto1.getName());
        assertEquals(500.0, dto1.getDistanceToSun());
        assertEquals(1.0, dto1.getAngularVelocity());
        assertTrue(dto1.getRotationOrientation());
        assertTrue(dto1.getRotation());

        AddPlanetRequestDto dto2 = new AddPlanetRequestDto(1L, "Ferengi", 500.0, 1.0, true, true);
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotNull(dto1.toString());
    }

    @Test
    void testGalaxyDto() {
        assertNull(GalaxyDto.fromEntity(null));

        Star sun = new Star("Sun", new Coordinate(0.0, 0.0));
        Galaxy g = new Galaxy("MilkyWay", sun, List.of());
        g.setId(1L);
        g.setActualWeather(Weather.DROUGHT);
        g.setActualDay(5);
        g.setPeriodsOfDrought(1);
        g.setPeriodsOfRain(2);
        g.setPeriodsOfOptimalConditions(3);

        GalaxyDto dto1 = GalaxyDto.fromEntity(g);
        assertNotNull(dto1);
        assertEquals(1L, dto1.getId());
        assertEquals("MilkyWay", dto1.getName());
        assertEquals(sun, dto1.getSun());
        assertNotNull(dto1.getPlanets());
        assertEquals(Weather.DROUGHT, dto1.getActualWeather());
        assertEquals(5, dto1.getActualDay());
        assertEquals(1, dto1.getPeriodsOfDrought());
        assertEquals(2, dto1.getPeriodsOfRain());
        assertEquals(3, dto1.getPeriodsOfOptimalConditions());

        GalaxyDto dto2 = new GalaxyDto();
        dto2.setId(1L);
        dto2.setName("MilkyWay");
        dto2.setSun(sun);
        dto2.setPlanets(List.of());
        dto2.setActualWeather(Weather.DROUGHT);
        dto2.setActualDay(5);
        dto2.setPeriodsOfDrought(1);
        dto2.setPeriodsOfRain(2);
        dto2.setPeriodsOfOptimalConditions(3);

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotNull(dto1.toString());
    }

    @Test
    void testForecastHistoryDto() {
        assertNull(ForecastHistoryDto.fromEntity(null));

        ForecastHistory fh = new ForecastHistory();
        fh.setDayNumber(10);
        fh.setWeather(Weather.RAINS);

        ForecastHistoryDto dto1 = ForecastHistoryDto.fromEntity(fh);
        assertNotNull(dto1);
        assertEquals(10, dto1.getDayNumber());
        assertEquals(Weather.RAINS, dto1.getWeather());

        ForecastHistoryDto dto2 = new ForecastHistoryDto(10, Weather.RAINS);
        dto2.setDayNumber(10);
        dto2.setWeather(Weather.RAINS);

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotNull(dto1.toString());
    }
}
