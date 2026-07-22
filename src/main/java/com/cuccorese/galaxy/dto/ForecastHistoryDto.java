package com.cuccorese.galaxy.dto;

import com.cuccorese.galaxy.domain.ForecastHistory;
import com.cuccorese.galaxy.domain.Weather;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ForecastHistoryDto {

    @JsonProperty("dia")
    private Integer dayNumber;

    @JsonProperty("clima")
    private Weather weather;

    public static ForecastHistoryDto fromEntity(ForecastHistory forecastHistory) {
        if (forecastHistory == null) {
            return null;
        }
        ForecastHistoryDto dto = new ForecastHistoryDto();
        dto.setDayNumber(forecastHistory.getDayNumber());
        dto.setWeather(forecastHistory.getWeather());
        return dto;
    }
}
