package com.weather.solar.application.service;

import com.weather.solar.application.job.SimulationJob;
import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.model.WeatherType;
import com.weather.solar.domain.service.WeatherPredictor;
import com.weather.solar.infrastructure.repository.InMemoryWeatherRepository;
import com.weather.solar.infrastructure.repository.WeatherRepository;
import com.weather.solar.infrastructure.rest.WeatherStatResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherServiceTest {

    @Test
    void shouldReturnForecastFromRepositoryWhenPresent() {
        // Arrange
        final WeatherRepository repository = new InMemoryWeatherRepository();
        final WeatherPredictor predictor = new WeatherPredictor();
        final WeatherForecast existing = new WeatherForecast(5, WeatherType.LLUVIA, 500.0);
        repository.save(existing);

        final WeatherService service = new WeatherService(repository, predictor);

        // Act
        final WeatherForecast forecast = service.getForecastForDay(5);

        // Assert
        assertEquals(5, forecast.day());
        assertEquals(WeatherType.LLUVIA, forecast.weather());
    }

    @Test
    void shouldPredictAndSaveWhenDayNotPresentInRepository() {
        // Arrange
        final WeatherRepository repository = new InMemoryWeatherRepository();
        final WeatherPredictor predictor = new WeatherPredictor();
        final WeatherService service = new WeatherService(repository, predictor);

        // Act
        final WeatherForecast forecast = service.getForecastForDay(0);

        // Assert
        assertEquals(0, forecast.day());
        assertEquals(WeatherType.SEQUIA, forecast.weather());
        assertEquals(WeatherType.SEQUIA, repository.findByDay(0).orElseThrow().weather());
    }

    @Test
    void shouldThrowExceptionWhenDayIsNegative() {
        // Arrange
        final WeatherRepository repository = new InMemoryWeatherRepository();
        final WeatherPredictor predictor = new WeatherPredictor();
        final WeatherService service = new WeatherService(repository, predictor);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.getForecastForDay(-1));
    }

    @Test
    void shouldCalculate10YearStatsCorrectly() {
        // Arrange
        final WeatherRepository repository = new InMemoryWeatherRepository();
        final WeatherPredictor predictor = new WeatherPredictor();

        final WeatherForecast f0 = new WeatherForecast(0, WeatherType.SEQUIA, 0.0);
        final WeatherForecast f1 = new WeatherForecast(1, WeatherType.OPTIMO, 0.0);
        final WeatherForecast f2 = new WeatherForecast(2, WeatherType.LLUVIA, 1000.0);
        final WeatherForecast f3 = new WeatherForecast(3, WeatherType.LLUVIA, 2500.0);
        final WeatherForecast f4 = new WeatherForecast(4, WeatherType.LLUVIA, 500.0); // smaller perimeter
        final WeatherForecast f5 = new WeatherForecast(5, WeatherType.NORMAL, 0.0);

        repository.saveAll(List.of(f0, f1, f2, f3, f4, f5));

        final WeatherService service = new WeatherService(repository, predictor);

        // Act
        final WeatherStatResponse stats = service.get10YearStats();

        // Assert
        assertEquals(1, stats.periodosSequia());
        assertEquals(1, stats.periodosOptimos());
        assertEquals(3, stats.periodosLluvia());
        assertEquals(3, stats.diaMaximoLluvia());
        assertEquals(2500.0, stats.maximoPerimetroLluvia(), 1e-6);
        assertEquals(1, stats.periodosNormales());
        assertEquals(3650, stats.totalDias());
    }

    @Test
    void shouldCalculateStatsForFullSimulated10Years() {
        // Arrange
        final WeatherRepository repository = new InMemoryWeatherRepository();
        final WeatherPredictor predictor = new WeatherPredictor();
        final SimulationJob job = new SimulationJob(predictor, repository);
        job.run();

        final WeatherService service = new WeatherService(repository, predictor);

        // Act
        final WeatherStatResponse stats = service.get10YearStats();

        // Assert
        assertEquals(3650, stats.totalDias());
        assertTrue(stats.periodosSequia() > 0);
        assertTrue(stats.periodosLluvia() > 0);
        assertTrue(stats.diaMaximoLluvia() >= 0);
        assertTrue(stats.maximoPerimetroLluvia() > 0.0);
    }
}
