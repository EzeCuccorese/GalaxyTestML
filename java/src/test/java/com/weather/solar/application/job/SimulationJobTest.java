package com.weather.solar.application.job;

import com.weather.solar.domain.service.WeatherPredictor;
import com.weather.solar.infrastructure.repository.InMemoryWeatherRepository;
import com.weather.solar.infrastructure.repository.WeatherRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimulationJobTest {

    @Test
    void shouldSeedWeatherForecastsOnRun() {
        // Arrange
        final WeatherPredictor predictor = new WeatherPredictor();
        final WeatherRepository repository = new InMemoryWeatherRepository();
        final SimulationJob job = new SimulationJob(predictor, repository);

        // Act
        job.run();

        // Assert
        assertEquals(3651, repository.findAll().size());
    }
}
