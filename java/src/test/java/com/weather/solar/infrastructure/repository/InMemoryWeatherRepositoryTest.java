package com.weather.solar.infrastructure.repository;

import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.model.WeatherType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryWeatherRepositoryTest {

    @Test
    void shouldSaveAndFindByDay() {
        // Arrange
        final InMemoryWeatherRepository repo = new InMemoryWeatherRepository();
        final WeatherForecast forecast = new WeatherForecast(10, WeatherType.SEQUIA, 0.0);

        // Act
        repo.save(forecast);
        final Optional<WeatherForecast> result = repo.findByDay(10);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(WeatherType.SEQUIA, result.get().weather());
    }

    @Test
    void shouldSaveAllAndFindAll() {
        // Arrange
        final InMemoryWeatherRepository repo = new InMemoryWeatherRepository();
        final WeatherForecast f1 = new WeatherForecast(1, WeatherType.NORMAL, 0.0);
        final WeatherForecast f2 = new WeatherForecast(2, WeatherType.LLUVIA, 100.0);

        // Act
        repo.saveAll(List.of(f1, f2));
        final List<WeatherForecast> all = repo.findAll();

        // Assert
        assertEquals(2, all.size());
    }
}
