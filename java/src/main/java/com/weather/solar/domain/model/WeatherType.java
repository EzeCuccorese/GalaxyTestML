package com.weather.solar.domain.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum WeatherType {
    SEQUIA("sequia"),
    OPTIMO("optimo"),
    LLUVIA("lluvia"),
    NORMAL("normal");

    private final String value;

    WeatherType(final String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
