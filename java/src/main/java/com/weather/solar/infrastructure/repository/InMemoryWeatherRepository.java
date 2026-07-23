package com.weather.solar.infrastructure.repository;

import com.weather.solar.domain.model.WeatherForecast;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryWeatherRepository implements WeatherRepository {

    private final Map<Integer, WeatherForecast> storage = new ConcurrentHashMap<>();

    @Override
    public void save(final WeatherForecast forecast) {
        storage.put(forecast.day(), forecast);
    }

    @Override
    public void saveAll(final List<WeatherForecast> forecasts) {
        for (final WeatherForecast forecast : forecasts) {
            save(forecast);
        }
    }

    @Override
    public Optional<WeatherForecast> findByDay(final int day) {
        return Optional.ofNullable(storage.get(day));
    }

    @Override
    public List<WeatherForecast> findAll() {
        return new ArrayList<>(storage.values());
    }
}
