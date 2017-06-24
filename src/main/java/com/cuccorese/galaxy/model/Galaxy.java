package com.cuccorese.galaxy.model;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * This model described a Galaxy system.
 * 
 * @author Ezequiel Cuccorese
 *
 */
@Entity
public class Galaxy {

	@Id
	@GeneratedValue
	@JsonIgnore
	private Long id;
	/**
	 * name of galaxy
	 */
	private String name;

	/**
	 * The galaxy sun.
	 */
	@OneToOne(cascade = { CascadeType.ALL })
	private Star sun;

	/**
	 * List of planets that has galaxy.
	 */
	@OneToMany(cascade = { CascadeType.ALL })
	private List<Planet> planets;

	/**
	 * The actual weather for the galaxy.
	 */
	private Weather actualWeather;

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

	public String getName() {
		return name;
	}

	public List<Planet> getPlanets() {
		return planets;
	}

	public Weather getActualWeather() {
		return actualWeather;
	}

	public void setActualWeather(Weather actualWeather) {
		this.actualWeather = actualWeather;
	}

	public Star getSun() {
		return sun;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getPeriodsOfDrought() {
		return periodsOfDrought;
	}

	public void setPeriodsOfDrought(Integer periodsOfDrought) {
		this.periodsOfDrought = periodsOfDrought;
	}

	public Integer getPeriodsOfRain() {
		return periodsOfRain;
	}

	public void setPeriodsOfRain(Integer periodsOfRain) {
		this.periodsOfRain = periodsOfRain;
	}

	public Integer getPeriodsOfOptimalConditions() {
		return periodsOfOptimalConditions;
	}

	public void setPeriodsOfOptimalConditions(Integer periodsOfOptimalConditions) {
		this.periodsOfOptimalConditions = periodsOfOptimalConditions;
	}
}
