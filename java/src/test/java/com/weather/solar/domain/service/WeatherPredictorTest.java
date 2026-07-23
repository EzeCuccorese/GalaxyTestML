package com.weather.solar.domain.service;

import com.weather.solar.domain.model.Planet;
import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.model.WeatherType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherPredictorTest {

    @Test
    void shouldPredictDroughtWhenCollinearWithSun() {
        // Arrange
        final WeatherPredictor predictor = new WeatherPredictor();

        // Act
        final WeatherForecast forecast = predictor.predictWeather(0);

        // Assert
        assertEquals(WeatherType.SEQUIA, forecast.weather());
        assertEquals(0.0, forecast.perimeter(), 1e-6);
    }

    @Test
    void shouldPredictOptimalWhenPlanetsCollinearNotWithSun() {
        // Arrange
        // Three planets lying on the line x = 1000 (y = -500, 0, 500)
        // Day 1: angle = 1 * speed.
        // P1: (1000, -500) -> distance hypot(1000, -500), angle atan2(-500, 1000)
        // We can set speed = 0, and position them on line x = 1000:
        // Planet 1: distance = 1000, angle = 0 -> (1000, 0)
        // Planet 2: distance = sqrt(1000^2 + 500^2), angle = atan2(500, 1000) -> (1000, 500)
        // Planet 3: distance = sqrt(1000^2 + 500^2), angle = atan2(-500, 1000) -> (1000, -500)
        final double dist2 = Math.hypot(1000.0, 500.0);
        final double angle2Deg = Math.toDegrees(Math.atan2(500.0, 1000.0));
        final double angle3Deg = Math.toDegrees(Math.atan2(-500.0, 1000.0));

        final WeatherPredictor customPredictor = new WeatherPredictor(
                new Planet("P1", 1000.0, 0.0, false),
                new Planet("P2", dist2, angle2Deg, false),
                new Planet("P3", dist2, angle3Deg, false)
        );

        // Act
        final WeatherForecast forecast = customPredictor.predictWeather(1);

        // Assert
        assertEquals(WeatherType.OPTIMO, forecast.weather());
    }

    @Test
    void shouldPredictRainForDay566() {
        // Arrange
        final WeatherPredictor predictor = new WeatherPredictor();

        // Act
        final WeatherForecast forecast = predictor.predictWeather(566);

        // Assert
        assertEquals(WeatherType.LLUVIA, forecast.weather());
        assertTrue(forecast.perimeter() > 0.0);
    }

    @Test
    void shouldPredictNormalWhenSunIsOutsideTriangle() {
        // Arrange
        final WeatherPredictor customPredictor = new WeatherPredictor(
                new Planet("F", 500.0, 0.0, false),  // (500, 0)
                new Planet("B", 1000.0, 0.0, false), // (1000, 0)
                new Planet("V", 2000.0, 90.0, false)  // (0, 2000)
        );

        // Act
        final WeatherForecast forecast = customPredictor.predictWeather(1);

        // Assert
        assertEquals(WeatherType.NORMAL, forecast.weather());
        assertEquals(0.0, forecast.perimeter(), 1e-6);
    }
}
