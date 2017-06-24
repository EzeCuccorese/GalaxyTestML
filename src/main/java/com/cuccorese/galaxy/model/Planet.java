package com.cuccorese.galaxy.model;

import javax.persistence.Entity;

/**
 * This moldel described a planet
 * 
 * @author Ezequiel Cuccorese
 *
 */
@Entity
public class Planet extends Star {

	/**
	 * It is used to measure the distance of the planet to the sun (radio of orbit). This distance is set at the
	 * creation of the planet and can not be modified.
	 */
	private Double distanceToSun;

	/**
	 * Constant angular velocity with which the planet moves by day. It does not vary in this sunar system.
	 */
	private Double angularVelocity;

	/**
	 * Direction of rotation of the planet. True: Schedule, False: Counterclockwise.
	 */
	private Boolean rotation;

	/**
	 * Actual position in degree.
	 */
	private Double actualPosition;

	public Planet() {
	}

	public Planet(String name, Double distanceToSun, Coordinate coordinates, Double angularVelocity, Boolean rotation) {
		super(name, coordinates);
		this.setDistanceToSun(distanceToSun);
		this.setAngularVelocity(angularVelocity);
		this.setRotation(rotation);
		this.setActualPosition(0.0);
		if (!this.getRotation()) {
			this.setActualPosition(365.0);
		}
	}

	public void incrementPositionByDays(Integer days) {
		if (this.getRotation()) {
			this.setActualPosition(this.getActualPosition() + (getAngularVelocity() * days));
			while (this.getActualPosition() > 360) {
				this.setActualPosition(this.getActualPosition() - 360);
			}
		} else {
			this.setActualPosition(this.getActualPosition() - (getAngularVelocity() * days));
			while (this.getActualPosition() < 0) {
				this.setActualPosition(this.getActualPosition() + 360);
			}
		}
	}

	public Double getDistanceToSun() {
		return distanceToSun;
	}

	public void setDistanceToSun(Double distanceToSun) {
		this.distanceToSun = distanceToSun;
	}

	public Double getAngularVelocity() {
		return angularVelocity;
	}

	public void setAngularVelocity(Double angularVelocity) {
		this.angularVelocity = angularVelocity;
	}

	public Boolean getRotation() {
		return rotation;
	}

	public void setRotation(Boolean rotation) {
		this.rotation = rotation;
	}

	public Double getActualPosition() {
		return actualPosition;
	}

	public void setActualPosition(Double actualPosition) {
		this.actualPosition = actualPosition;
	}

}
