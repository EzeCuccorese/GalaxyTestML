package com.cuccorese.galaxy.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import lombok.Data;

/**
 * This model described a Galaxy system.
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 *
 */
@Entity
@Data
public class Galaxy implements Serializable {

    @Id
    @GeneratedValue
    private Long id;
    /**
     * name of galaxy
     */
    private String name;

    /**
     * The galaxy sun.
     */
    @OneToOne(cascade = {CascadeType.ALL})
    private Star sun;

    /**
     * List of planets that has galaxy.
     */
    @OneToMany(cascade = {CascadeType.ALL})
    private List<Planet> planets;

    /**
     * The actual weather for the galaxy.
     */
    private Weather actualWeather;

    @OneToMany(cascade = {CascadeType.ALL})
    private List<ForecastHistory> forecastHistory = new ArrayList<>();

    private Integer actualDay = 0;
    private Integer periodsOfDrought = 0;
    private Integer periodsOfRain = 0;
    private Integer periodsOfOptimalConditions = 0;

    public Galaxy() {
    }

    public Galaxy(String Name, Star sun, List<Planet> planets) {
        this.name = Name;
        this.sun = sun;
        this.planets = planets;

    }
}
