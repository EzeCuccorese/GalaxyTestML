package com.cuccorese.galaxy.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/**
 * This model describe a coordinate point. X and Y in the Cartesian plane.
 * 
 * @author Ezequiel Cuccorese
 *
 */
@Entity
public class Coordinate {

	@Id
	@GeneratedValue
	private Long id;
	/**
	 * Abscissa
	 */
	private Double x;
	/**
	 * Ordinates
	 */
	private Double y;

	public Coordinate() {
	}

	public Coordinate(Double x, Double y) {
		this.setX(x);
		this.setY(y);
	}

	/**
	 * Calculate the distance from this to p2
	 * 
	 * @param p2
	 *            the other point.
	 * @return the double distance.
	 */
	public Double distanceFromAnotherPoint(Coordinate p2) {
		return Math.sqrt(Math.pow(this.x - p2.getX(), 2) + Math.pow(this.y - p2.getY(), 2));
	}

	/**
	 * Calculate the slope between this point and p2
	 * 
	 * @param p2
	 *            the other point.
	 * @return the slope.
	 */
	public Double slopeBetweenPoints(Coordinate p2) {
		return (this.getY() - p2.getY()) / (this.getX() - p2.getX());
	}

	public Double getY() {
		return y;
	}

	public void setY(Double y) {
		this.y = y;
	}

	public Double getX() {
		return x;
	}

	public void setX(Double x) {
		this.x = x;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
}
