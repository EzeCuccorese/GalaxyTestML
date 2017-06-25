package com.cuccorese.galaxy.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

import lombok.Data;

/**
 * This model describe a coordinate point. X and Y in the Cartesian plane.
 *
 * @author Ezequiel Cuccorese
 *
 */
@Entity
@Data
public class Coordinate {

    @Id
    @GeneratedValue
    private Long id;

    private Double latitude;
    private Double longitude;

    public Coordinate() {
    }

    public Coordinate(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Calculate the distance from this to p2
     *
     * @param p2 the other point.
     * @return the double distance.
     */
    public Double distanceFromAnotherPoint(Coordinate p2) {
        return Math.sqrt(Math.pow(this.latitude - p2.getLatitude(), 2) + Math.pow(this.longitude - p2.getLongitude(), 2));
    }

    /**
     * Calculate the slope between this point and p2
     *
     * @param p2 the other point.
     * @return the slope.
     */
    public Double slopeBetweenPoints(Coordinate p2) {
        return (this.getLongitude() - p2.getLatitude()) / (this.getLatitude() - p2.getLatitude());
    }
}
