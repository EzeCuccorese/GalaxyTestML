package com.weather.solar.domain.model;

public record WeatherForecast(
        int day,
        WeatherType weather,
        double perimeter
) {
}
