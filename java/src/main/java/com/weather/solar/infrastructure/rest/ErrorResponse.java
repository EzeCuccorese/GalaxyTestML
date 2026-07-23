package com.weather.solar.infrastructure.rest;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ErrorResponse(
        @JsonProperty("error") String error,
        @JsonProperty("mensaje") String mensaje
) {
}
