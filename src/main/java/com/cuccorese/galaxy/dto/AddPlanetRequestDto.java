package com.cuccorese.galaxy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddPlanetRequestDto {
    private Long galaxyId;
    private String name;
    private Double distanceToSun;
    private Double angularVelocity;
    private Boolean rotationOrientation;
    private Boolean rotation;
}
