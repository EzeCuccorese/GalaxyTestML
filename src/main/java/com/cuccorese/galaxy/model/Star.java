package com.cuccorese.galaxy.model;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToOne;

/**
 * This model defined a general Star for the galaxy.
 * 
 * @author Ezequiel Cuccorese
 *
 */
@Entity
public class Star {
	@Id
	@GeneratedValue
	private Long id;
	/**
	 * Name of {@link Star}.
	 */
	private String name;

	/**
	 * Coordinate point of position the {@link Star}.
	 */
	@OneToOne(cascade = { CascadeType.ALL })
	private Coordinate coordinate;

	public Star() {
	}

	public Star(String name, Coordinate coordinate) {
		this.name = name;
		this.coordinate = coordinate;
	}

	public String getName() {
		return name;
	}

	public Coordinate getCoordinate() {
		return coordinate;
	}

	public void setCoordinate(Coordinate coordinate) {
		this.coordinate = coordinate;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
}
