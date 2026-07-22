package com.cuccorese.galaxy.dto;

import com.cuccorese.galaxy.domain.Galaxy;
import com.cuccorese.galaxy.domain.Planet;
import com.cuccorese.galaxy.domain.Star;
import com.cuccorese.galaxy.domain.Weather;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GalaxyDto {
    private Long id;
    private String name;
    private Star sun;
    private List<Planet> planets;
    private Weather actualWeather;
    private Integer actualDay;
    private Integer periodsOfDrought;
    private Integer periodsOfRain;
    private Integer periodsOfOptimalConditions;

    public static GalaxyDto fromEntity(Galaxy galaxy) {
        if (galaxy == null) {
            return null;
        }
        GalaxyDto dto = new GalaxyDto();
        dto.setId(galaxy.getId());
        dto.setName(galaxy.getName());
        dto.setSun(galaxy.getSun());
        dto.setPlanets(galaxy.getPlanets());
        dto.setActualWeather(galaxy.getActualWeather());
        dto.setActualDay(galaxy.getActualDay());
        dto.setPeriodsOfDrought(galaxy.getPeriodsOfDrought());
        dto.setPeriodsOfRain(galaxy.getPeriodsOfRain());
        dto.setPeriodsOfOptimalConditions(galaxy.getPeriodsOfOptimalConditions());
        return dto;
    }
}
