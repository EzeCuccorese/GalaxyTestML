package com.weather.solar.infrastructure.rest;

import com.weather.solar.application.service.WeatherService;
import com.weather.solar.domain.model.WeatherForecast;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/clima")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(final WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<WeatherResponse> getWeatherForDay(@RequestParam("dia") final int dia) {
        final WeatherForecast forecast = weatherService.getForecastForDay(dia);
        final WeatherResponse response = new WeatherResponse(forecast.day(), forecast.weather().getValue());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stat")
    public ResponseEntity<WeatherStatResponse> getWeatherStats() {
        final WeatherStatResponse stats = weatherService.get10YearStats();
        return ResponseEntity.ok(stats);
    }
}
