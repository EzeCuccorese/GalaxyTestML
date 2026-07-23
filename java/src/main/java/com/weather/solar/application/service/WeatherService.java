package com.weather.solar.application.service;

import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.model.WeatherType;
import com.weather.solar.domain.service.WeatherPredictor;
import com.weather.solar.infrastructure.repository.WeatherRepository;
import com.weather.solar.infrastructure.rest.WeatherStatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class WeatherService {

    private final WeatherRepository weatherRepository;
    private final WeatherPredictor weatherPredictor;

    public WeatherService(
            final WeatherRepository weatherRepository,
            final WeatherPredictor weatherPredictor
    ) {
        this.weatherRepository = weatherRepository;
        this.weatherPredictor = weatherPredictor;
    }

    public WeatherForecast getForecastForDay(final int day) {
        if (day < 0) {
            throw new IllegalArgumentException("El día debe ser mayor o igual a 0.");
        }
        return weatherRepository.findByDay(day)
                .orElseGet(() -> {
                    log.info("Day {} not found in repository, predicting on demand", day);
                    final WeatherForecast forecast = weatherPredictor.predictWeather(day);
                    weatherRepository.save(forecast);
                    return forecast;
                });
    }

    public WeatherStatResponse get10YearStats() {
        final List<WeatherForecast> allForecasts = weatherRepository.findAll();

        int sequiaCount = 0;
        int lluviaCount = 0;
        int optimoCount = 0;
        int normalCount = 0;

        int maxLluviaDia = -1;
        double maxPerimetro = 0.0;

        for (final WeatherForecast forecast : allForecasts) {
            if (forecast.day() < 3650) {
                if (forecast.weather() == WeatherType.SEQUIA) {
                    sequiaCount++;
                } else if (forecast.weather() == WeatherType.OPTIMO) {
                    optimoCount++;
                } else if (forecast.weather() == WeatherType.LLUVIA) {
                    lluviaCount++;
                    if (forecast.perimeter() > maxPerimetro) {
                        maxPerimetro = forecast.perimeter();
                        maxLluviaDia = forecast.day();
                    }
                } else {
                    normalCount++;
                }
            }
        }

        return new WeatherStatResponse(
                sequiaCount,
                lluviaCount,
                maxLluviaDia,
                maxPerimetro,
                optimoCount,
                normalCount,
                3650
        );
    }
}
