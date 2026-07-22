package com.cuccorese.galaxy.domain;

import com.cuccorese.galaxy.exceptions.*;
import com.cuccorese.galaxy.util.errors.*;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DomainClassesTest {

    @Test
    void testCoordinate() {
        Coordinate c1 = new Coordinate();
        c1.setId(1L);
        c1.setLongitude(10.0);
        c1.setLatitude(20.0);

        assertEquals(1L, c1.getId());
        assertEquals(10.0, c1.getLongitude());
        assertEquals(20.0, c1.getLatitude());

        Coordinate c2 = new Coordinate(10.0, 20.0);
        c2.setId(1L);

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertNotNull(c1.toString());
    }

    @Test
    void testStar() {
        Coordinate coords = new Coordinate(0.0, 0.0);
        Star s1 = new Star();
        s1.setId(1L);
        s1.setName("Sol");
        s1.setCoordinate(coords);

        assertEquals(1L, s1.getId());
        assertEquals("Sol", s1.getName());
        assertEquals(coords, s1.getCoordinate());

        Star s2 = new Star("Sol", coords);
        s2.setId(1L);

        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotNull(s1.toString());
    }

    @Test
    void testPlanet() {
        Coordinate coords = new Coordinate(500.0, 0.0);
        Planet p1 = new Planet();
        p1.setName("Ferengi");
        p1.setDistanceToSun(500.0);
        p1.setAngularVelocity(1.0);
        p1.setRotation(true);
        p1.setAnglePosition(0.0);

        assertEquals("Ferengi", p1.getName());
        assertEquals(500.0, p1.getDistanceToSun());
        assertEquals(1.0, p1.getAngularVelocity());
        assertTrue(p1.getRotation());
        assertEquals(0.0, p1.getAnglePosition());

        Planet p2 = new Planet("Ferengi", 500.0, coords, 1.0, true);
        assertEquals(0.0, p2.getAnglePosition());

        Planet p3 = new Planet("Vulcano", 1000.0, coords, 5.0, false);
        assertEquals(365.0, p3.getAnglePosition());

        assertNotNull(p1.toString());
    }

    @Test
    void testGalaxy() {
        Star sun = new Star("Sun", new Coordinate(0.0, 0.0));
        Galaxy g1 = new Galaxy();
        g1.setId(1L);
        g1.setName("MilkyWay");
        g1.setSun(sun);
        g1.setPlanets(new ArrayList<>());
        g1.setActualWeather(Weather.DROUGHT);
        g1.setActualDay(5);
        g1.setPeriodsOfDrought(1);
        g1.setPeriodsOfRain(2);
        g1.setPeriodsOfOptimalConditions(3);

        assertEquals(1L, g1.getId());
        assertEquals("MilkyWay", g1.getName());
        assertEquals(sun, g1.getSun());
        assertNotNull(g1.getPlanets());
        assertEquals(Weather.DROUGHT, g1.getActualWeather());
        assertEquals(5, g1.getActualDay());
        assertEquals(1, g1.getPeriodsOfDrought());
        assertEquals(2, g1.getPeriodsOfRain());
        assertEquals(3, g1.getPeriodsOfOptimalConditions());

        Galaxy g2 = new Galaxy("MilkyWay", sun, new ArrayList<>());
        g2.setId(1L);

        assertEquals(g1.getName(), g2.getName());
        assertNotNull(g1.toString());
    }

    @Test
    void testForecastHistory() {
        Galaxy g = new Galaxy();
        g.setId(1L);

        ForecastHistory fh1 = new ForecastHistory();
        fh1.setId(10L);
        fh1.setGalaxy(g);
        fh1.setDayNumber(1);
        fh1.setPerimetre(100.0);
        fh1.setWeather(Weather.RAINS);

        assertEquals(10L, fh1.getId());
        assertEquals(g, fh1.getGalaxy());
        assertEquals(1, fh1.getDayNumber());
        assertEquals(100.0, fh1.getPerimetre());
        assertEquals(Weather.RAINS, fh1.getWeather());

        ForecastHistory fh2 = new ForecastHistory();
        fh2.setId(10L);
        fh2.setGalaxy(g);
        fh2.setDayNumber(1);
        fh2.setPerimetre(100.0);
        fh2.setWeather(Weather.RAINS);

        assertEquals(fh1, fh2);
        assertEquals(fh1.hashCode(), fh2.hashCode());
        assertNotNull(fh1.toString());
    }

    @Test
    void testWeatherEnum() {
        for (Weather w : Weather.values()) {
            assertNotNull(w.getWeather());
            assertNotNull(w.getDescription());
        }
        assertEquals(Weather.DROUGHT, Weather.valueOf("DROUGHT"));
    }

    @Test
    void testErrorTypeEnum() {
        for (ErrorType et : ErrorType.values()) {
            assertNotNull(et.name());
        }
        assertEquals(ErrorType.GENERAL_ERROR, ErrorType.valueOf("GENERAL_ERROR"));
    }

    @Test
    void testGeneralErrorsEnum() {
        for (GeneralErrors ge : GeneralErrors.values()) {
            assertNotNull(ge.getCodeMessage());
            assertNotNull(ge.getErrorType());
        }
        assertEquals(GeneralErrors.UNSPECTED_ERROR, GeneralErrors.valueOf("UNSPECTED_ERROR"));
    }

    @Test
    void testRestError() {
        Date now = new Date();
        // Test with non-empty exception description
        RestError re1 = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, "ExDesc", "ApiDesc", now, "/path");
        assertEquals(HttpStatus.BAD_REQUEST, re1.getStatus());
        assertEquals(ErrorType.GENERAL_ERROR, re1.getErrorType());
        assertEquals("/path", re1.getPath());
        assertEquals(now, re1.getTime());
        assertEquals("ExDesc - ApiDesc", re1.getDescription());

        // Test with empty exception description
        RestError re2 = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, "", "ApiDesc", now, "/path");
        assertEquals("ApiDesc", re2.getDescription());

        // Setters & equals
        re2.setStatus(HttpStatus.BAD_REQUEST);
        re2.setErrorType(ErrorType.GENERAL_ERROR);
        re2.setPath("/path");
        re2.setTime(now);
        re2.setDescription("Test");

        assertEquals(re1, re2);
        assertEquals(re1.hashCode(), re2.hashCode());
        assertNotNull(re1.toString());
    }

    @Test
    void testHttpStatusCodeSerializer() throws IOException {
        HttpStatusCodeSerializer serializer = new HttpStatusCodeSerializer();
        JsonGenerator generator = mock(JsonGenerator.class);
        SerializerProvider provider = mock(SerializerProvider.class);

        serializer.serialize(HttpStatus.NOT_FOUND, generator, provider);

        verify(generator).writeNumber(404);
    }

    @Test
    void testExceptions() {
        Throwable cause = new RuntimeException("Cause");
        ApiException apiEx = new ApiException(GeneralErrors.SYSTEM_ERROR, cause);
        assertEquals(GeneralErrors.SYSTEM_ERROR, apiEx.getErrorType());
        assertEquals(GeneralErrors.SYSTEM_ERROR.getCodeMessage(), apiEx.getDescription());

        DayNotFoundException dnf = new DayNotFoundException();
        assertEquals(GeneralErrors.NOTFOUND_DAY, dnf.getErrorType());

        FullGalaxyException fg = new FullGalaxyException();
        assertEquals(GeneralErrors.FULL_GALAXY, fg.getErrorType());

        GalaxyNotFoundException gnf = new GalaxyNotFoundException();
        assertEquals(GeneralErrors.MISSING_GALAXY, gnf.getErrorType());

        MissingPlanetsException mp = new MissingPlanetsException();
        assertEquals(GeneralErrors.MISSING_PLANETS, mp.getErrorType());
    }
}
