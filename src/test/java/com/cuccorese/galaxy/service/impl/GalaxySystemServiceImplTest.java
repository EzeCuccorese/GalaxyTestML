package com.cuccorese.galaxy.service.impl;

import com.cuccorese.galaxy.domain.*;
import com.cuccorese.galaxy.exceptions.*;
import com.cuccorese.galaxy.repository.ForecastHistoryRepository;
import com.cuccorese.galaxy.repository.GalaxySystemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GalaxySystemServiceImplTest {

    @Mock
    private GalaxySystemRepository galaxySystemRepository;

    @Mock
    private ForecastHistoryRepository forecastRepository;

    @InjectMocks
    private GalaxySystemServiceImpl service;

    private Galaxy sampleGalaxy;
    private Star sampleSun;

    @BeforeEach
    void setUp() {
        sampleSun = new Star("Sun", new Coordinate(0.0, 0.0));
        sampleSun.setId(1L);
        sampleGalaxy = new Galaxy("MilkyWay", sampleSun, new ArrayList<>());
        sampleGalaxy.setId(1L);
    }

    @Test
    void testCreateGalaxy() {
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));

        Galaxy created = service.createGalaxy("MilkyWay", "Sun", new Coordinate(0.0, 0.0));

        assertNotNull(created);
        assertEquals("MilkyWay", created.getName());
        assertEquals("Sun", created.getSun().getName());
        verify(galaxySystemRepository).save(any(Galaxy.class));
    }

    @Test
    void testAddPlanet_GalaxyNotFound_ById() {
        when(galaxySystemRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(GalaxyNotFoundException.class, () ->
                service.addPlanet(100L, "P1", 100.0, 1.0, true));
    }

    @Test
    void testAddPlanet_GalaxyNotFound_DefaultId() {
        when(galaxySystemRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(GalaxyNotFoundException.class, () ->
                service.addPlanet(-1L, "P1", 100.0, 1.0, true));
    }

    @Test
    void testAddPlanet_FullGalaxy() {
        sampleGalaxy.getPlanets().add(new Planet("P1", 100.0, new Coordinate(100.0, 0.0), 1.0, true));
        sampleGalaxy.getPlanets().add(new Planet("P2", 200.0, new Coordinate(200.0, 0.0), 2.0, true));
        sampleGalaxy.getPlanets().add(new Planet("P3", 300.0, new Coordinate(300.0, 0.0), 3.0, true));

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));

        assertThrows(FullGalaxyException.class, () ->
                service.addPlanet(1L, "P4", 400.0, 4.0, true));
    }

    @Test
    void testAddPlanet_SuccessLessThan3Planets() throws Exception {
        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));

        Galaxy result = service.addPlanet(1L, "P1", 500.0, 1.0, true);

        assertEquals(1, result.getPlanets().size());
        assertEquals("P1", result.getPlanets().get(0).getName());
        verify(forecastRepository, never()).save(any());
    }

    @Test
    void testAddPlanet_Reaches3Planets_TriggersSetWeather() throws Exception {
        sampleGalaxy.getPlanets().add(new Planet("P1", 500.0, new Coordinate(500.0, 0.0), 1.0, true));
        sampleGalaxy.getPlanets().add(new Planet("P2", 1000.0, new Coordinate(1000.0, 0.0), 5.0, false));

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));
        when(forecastRepository.save(any(ForecastHistory.class))).thenAnswer(i -> i.getArgument(0));

        Galaxy result = service.addPlanet(1L, "P3", 2000.0, 3.0, true);

        assertEquals(3, result.getPlanets().size());
        assertEquals(Weather.DROUGHT, result.getActualWeather());
        verify(forecastRepository).save(any(ForecastHistory.class));
    }

    @Test
    void testAvanceDay_GalaxyNotFound_ById() {
        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(GalaxyNotFoundException.class, () -> service.avanceDay(1L));
    }

    @Test
    void testAvanceDay_GalaxyNotFound_DefaultId() {
        when(galaxySystemRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(GalaxyNotFoundException.class, () -> service.avanceDay(-1L));
    }

    @Test
    void testAvanceDay_MissingPlanets() {
        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));

        assertThrows(MissingPlanetsException.class, () -> service.avanceDay(1L));
    }

    @Test
    void testAvanceDay_Success_WithRotationBranchCoverage() throws Exception {
        // Planet 1: rotation=true, initial angle 0 -> moves +370 to test while (angle > 360)
        Planet p1 = new Planet("P1", 500.0, new Coordinate(500.0, 0.0), 370.0, true);
        p1.setAnglePosition(0.0);

        // Planet 2: rotation=false, initial angle 0 -> moves -20 to test while (angle < 0)
        Planet p2 = new Planet("P2", 1000.0, new Coordinate(1000.0, 0.0), 20.0, false);
        p2.setAnglePosition(0.0);

        // Planet 3: rotation=true, angle 0 -> moves +10 (while angle > 360 is false initially)
        Planet p3 = new Planet("P3", 2000.0, new Coordinate(2000.0, 0.0), 10.0, true);
        p3.setAnglePosition(0.0);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);
        sampleGalaxy.getPlanets().add(p3);

        when(galaxySystemRepository.findAll()).thenReturn(List.of(sampleGalaxy));

        ForecastHistory forecast = service.avanceDay(-1L);

        assertNotNull(forecast);
        assertEquals(1, sampleGalaxy.getActualDay());
        assertEquals(10.0, p1.getAnglePosition(), 0.001);
        assertEquals(340.0, p2.getAnglePosition(), 0.001);
    }

    @Test
    void testAvanceDay_Success_RotationFalse_NoWrap() throws Exception {
        // Planet with rotation=false, initial angle 100 -> moves -10 to 90 (while angle < 0 is false initially)
        Planet p1 = new Planet("P1", 500.0, new Coordinate(500.0, 0.0), 10.0, false);
        p1.setAnglePosition(100.0);
        Planet p2 = new Planet("P2", 1000.0, new Coordinate(1000.0, 0.0), 10.0, true);
        p2.setAnglePosition(0.0);
        Planet p3 = new Planet("P3", 2000.0, new Coordinate(2000.0, 0.0), 10.0, true);
        p3.setAnglePosition(0.0);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);
        sampleGalaxy.getPlanets().add(p3);

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));

        ForecastHistory forecast = service.avanceDay(1L);

        assertNotNull(forecast);
        assertEquals(90.0, p1.getAnglePosition(), 0.001);
    }

    @Test
    void testFindAll() {
        when(galaxySystemRepository.findAll()).thenReturn(List.of(sampleGalaxy));

        List<Galaxy> list = service.findAll();

        assertEquals(1, list.size());
    }

    @Test
    void testFindForecastHistory_GalaxyNotFound_ById() {
        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(GalaxyNotFoundException.class, () -> service.findForecastHistory(5, 1L));
    }

    @Test
    void testFindForecastHistory_GalaxyNotFound_DefaultId() {
        when(galaxySystemRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(GalaxyNotFoundException.class, () -> service.findForecastHistory(5, -1L));
    }

    @Test
    void testFindForecastHistory_DayNotFound() {
        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(forecastRepository.findByGalaxyIdAndDayNumberEquals(1L, 5)).thenReturn(null);

        assertThrows(DayNotFoundException.class, () -> service.findForecastHistory(5, 1L));
    }

    @Test
    void testFindForecastHistory_Success() throws Exception {
        ForecastHistory fh = new ForecastHistory();
        fh.setDayNumber(5);
        fh.setWeather(Weather.DROUGHT);

        when(galaxySystemRepository.findAll()).thenReturn(List.of(sampleGalaxy));
        when(forecastRepository.findByGalaxyIdAndDayNumberEquals(1L, 5)).thenReturn(fh);

        ForecastHistory result = service.findForecastHistory(5, -1L);

        assertNotNull(result);
        assertEquals(Weather.DROUGHT, result.getWeather());
    }

    @Test
    void testSetWeather_OptimalConditions() throws Exception {
        Planet p1 = new Planet("P1", 5.0, new Coordinate(5.0, 5.0), 0.0, true);
        Planet p2 = new Planet("P2", 5.0, new Coordinate(5.0, -5.0), 0.0, true);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));

        service.addPlanet(1L, "P3", 5.0, 0.0, true);

        assertEquals(Weather.OPTIMAL_CONDITIONS, sampleGalaxy.getActualWeather());
        assertEquals(1, sampleGalaxy.getPeriodsOfOptimalConditions());
    }

    @Test
    void testSetWeather_NoWeatherConditionMet() throws Exception {
        // 3 planets forming triangle that does NOT contain sun
        // p1=(1, 1), p2=(2, 1), p3 added at distance 1.0 -> (1, 0)
        Planet p1 = new Planet("P1", 1.0, new Coordinate(1.0, 1.0), 0.0, true);
        Planet p2 = new Planet("P2", 2.0, new Coordinate(2.0, 1.0), 0.0, true);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));

        service.addPlanet(1L, "P3", 1.0, 0.0, true);

        assertNull(sampleGalaxy.getActualWeather());
    }

    @Test
    void testSetWeather_Rains_NotMaxPerimeter() throws Exception {
        Planet p1 = new Planet("P1", 10.0, new Coordinate(-5.0, 10.0), 0.0, true);
        Planet p2 = new Planet("P2", 10.0, new Coordinate(-5.0, -10.0), 0.0, true);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);

        ForecastHistory higherFh = new ForecastHistory();
        higherFh.setPerimetre(1000.0);

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));
        when(forecastRepository.findMaxPerimetres(eq(1L), anyDouble())).thenReturn(List.of(higherFh));

        service.addPlanet(1L, "P3", 10.0, 0.0, true);

        assertEquals(Weather.RAINS, sampleGalaxy.getActualWeather());
        assertEquals(1, sampleGalaxy.getPeriodsOfRain());
    }

    @Test
    void testSetWeather_HeavyRains_MaxPerimeter_WithMixedForecastList() throws Exception {
        Planet p1 = new Planet("P1", 100.0, new Coordinate(-50.0, 100.0), 0.0, true);
        Planet p2 = new Planet("P2", 100.0, new Coordinate(-50.0, -100.0), 0.0, true);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);

        ForecastHistory oldHeavyRainFh = new ForecastHistory();
        oldHeavyRainFh.setPerimetre(10.0);
        oldHeavyRainFh.setWeather(Weather.HEAVY_RAINS);
        oldHeavyRainFh.setDayNumber(1);

        ForecastHistory oldDroughtFh = new ForecastHistory();
        oldDroughtFh.setPerimetre(10.0);
        oldDroughtFh.setWeather(Weather.DROUGHT);
        oldDroughtFh.setDayNumber(2);

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));
        when(forecastRepository.findMaxPerimetres(eq(1L), anyDouble())).thenReturn(List.of(oldHeavyRainFh, oldDroughtFh));

        service.addPlanet(1L, "P3", 100.0, 0.0, true);

        assertEquals(Weather.HEAVY_RAINS, sampleGalaxy.getActualWeather());
        assertEquals(Weather.RAINS, oldHeavyRainFh.getWeather());
        assertEquals(Weather.DROUGHT, oldDroughtFh.getWeather()); // Unchanged
        verify(forecastRepository).saveAll(anyList());
    }

    @Test
    void testSetWeather_NoPreviousForecasts_DefaultsToHeavyRains() throws Exception {
        Planet p1 = new Planet("P1", 100.0, new Coordinate(-50.0, 100.0), 0.0, true);
        Planet p2 = new Planet("P2", 100.0, new Coordinate(-50.0, -100.0), 0.0, true);

        sampleGalaxy.getPlanets().add(p1);
        sampleGalaxy.getPlanets().add(p2);

        when(galaxySystemRepository.findById(1L)).thenReturn(Optional.of(sampleGalaxy));
        when(galaxySystemRepository.save(any(Galaxy.class))).thenAnswer(i -> i.getArgument(0));
        when(forecastRepository.findMaxPerimetres(eq(1L), anyDouble())).thenReturn(Collections.emptyList());

        service.addPlanet(1L, "P3", 100.0, 0.0, true);

        assertEquals(Weather.HEAVY_RAINS, sampleGalaxy.getActualWeather());
    }
}
