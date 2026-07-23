package com.weather.solar.infrastructure.rest;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WeatherResponse(
        @JsonProperty("dia") int dia,
        @JsonProperty("clima") String clima
) {
}
