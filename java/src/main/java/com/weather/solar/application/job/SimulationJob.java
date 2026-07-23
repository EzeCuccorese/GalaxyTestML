package com.weather.solar.application.job;

import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.service.WeatherPredictor;
import com.weather.solar.infrastructure.repository.WeatherRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class SimulationJob implements CommandLineRunner {

    private static final int TOTAL_DAYS = 3650;

    private final WeatherPredictor weatherPredictor;
    private final WeatherRepository weatherRepository;

    public SimulationJob(
            final WeatherPredictor weatherPredictor,
            final WeatherRepository weatherRepository
    ) {
        this.weatherPredictor = weatherPredictor;
        this.weatherRepository = weatherRepository;
    }

    @Override
    public void run(final String... args) {
        log.info("Starting weather simulation job for {} days...", TOTAL_DAYS);
        final List<WeatherForecast> forecasts = new ArrayList<>();
        for (int day = 0; day <= TOTAL_DAYS; day++) {
            final WeatherForecast forecast = weatherPredictor.predictWeather(day);
            forecasts.add(forecast);
        }
        weatherRepository.saveAll(forecasts);
        log.info("Successfully completed weather simulation job. Saved {} forecasts.", forecasts.size());
    }
}
