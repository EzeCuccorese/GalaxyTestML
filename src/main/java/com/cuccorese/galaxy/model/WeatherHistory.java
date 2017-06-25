package com.cuccorese.galaxy.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import lombok.Data;

@Entity
@Data
public class WeatherHistory {

    @Id
    @GeneratedValue
    private Long id;

    private Integer day;

    private Integer perimetre;

    private Weather weather;
}
