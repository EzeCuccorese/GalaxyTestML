package com.weather.solar.infrastructure.repository;

import com.weather.solar.domain.model.WeatherForecast;
import java.util.List;
import java.util.Optional;

public interface WeatherRepository {
    void save(final WeatherForecast forecast);
    void saveAll(final List<WeatherForecast> forecasts);
    Optional<WeatherForecast> findByDay(final int day);
    List<WeatherForecast> findAll();
}
