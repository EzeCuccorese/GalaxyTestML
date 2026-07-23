package com.weather.solar.infrastructure.rest;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WeatherStatResponse(
        @JsonProperty("periodosSequia") int periodosSequia,
        @JsonProperty("periodosLluvia") int periodosLluvia,
        @JsonProperty("diaMaximoLluvia") int diaMaximoLluvia,
        @JsonProperty("maximoPerimetroLluvia") double maximoPerimetroLluvia,
        @JsonProperty("periodosOptimos") int periodosOptimos,
        @JsonProperty("periodosNormales") int periodosNormales,
        @JsonProperty("totalDias") int totalDias
) {
}
