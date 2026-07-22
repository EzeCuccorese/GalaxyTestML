package com.cuccorese.galaxy.dto;

import com.cuccorese.galaxy.domain.Coordinate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateGalaxyRequestDto {
    private String galaxyName;
    private String name;
    private String sunName;
    private Coordinate sunCoordinates;
}
