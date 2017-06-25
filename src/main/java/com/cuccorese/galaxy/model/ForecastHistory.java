package com.cuccorese.galaxy.model;

import java.io.Serializable;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import lombok.Data;

@Entity
@Data
public class ForecastHistory implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    private Integer dayNumber;

    private Double perimetre = 0.0;

    private Weather weather;
}
