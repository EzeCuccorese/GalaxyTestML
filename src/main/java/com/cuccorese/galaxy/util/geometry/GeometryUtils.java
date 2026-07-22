/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.cuccorese.galaxy.util.geometry;

import com.cuccorese.galaxy.domain.Coordinate;

/**
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 */
public class GeometryUtils {

    public static final double EPSILON = 1e-3;

    /**
     * Calculate the distance from two points.
     *
     * @param p1 the other point.
     * @param p2 the other point.
     *
     * @return the distance.
     */
    private static double distanceBetweenTwoPoints(Coordinate p1, Coordinate p2) {
        return Math.sqrt(Math.pow(p1.getLatitude() - p2.getLatitude(), 2) + Math.pow(p1.getLongitude() - p2.
                getLongitude(), 2));
    }

    /**
     * Check if three points are collinear to each other using triangle area cross product tolerance.
     *
     * @param pA point A
     * @param pB point B
     * @param pC point C
     *
     * @return true/false
     */
    public static Boolean threeCollinearPoints(Coordinate pA, Coordinate pB, Coordinate pC) {
        return Math.abs(orientationTriangle(pA, pB, pC)) < EPSILON;
    }

    /**
     * Calculate the perimeter formed by a triangle of three points.
     *
     * @param p1
     * @param p2
     * @param p3
     *
     * @return the perimeter value.
     */
    public static double calculatePerimeter(Coordinate p1, Coordinate p2, Coordinate p3) {
        return distanceBetweenTwoPoints(p1, p2) + distanceBetweenTwoPoints(p1, p3) + distanceBetweenTwoPoints(p3, p2);
    }

    /**
     * Calculate the orientation (positive / negative) of the triangle.
     *
     * @param pointA
     * @param pointB
     * @param pointC
     *
     * @return the orientation
     */
    private static double orientationTriangle(Coordinate pointA, Coordinate pointB, Coordinate pointC) {
        return (pointA.getLongitude() - pointC.getLongitude()) * (pointB.getLatitude() - pointC.getLatitude()) -
                (pointA.getLatitude() - pointC.getLatitude()) * (pointB.getLongitude() - pointC.getLongitude());
    }

    /**
     * Check if a point is internal or on the boundary of a triangle defined by pointA, pointB and pointC.
     * Uses robust boundary epsilon handling.
     *
     * @param pointA
     * @param pointB
     * @param pointC
     * @param intoPoint
     *
     * @return true/false
     */
    public static Boolean isSunIntoTheTriangle(Coordinate pointA, Coordinate pointB, Coordinate pointC,
            Coordinate intoPoint) {

        double orientationTrianglePlanets = orientationTriangle(pointA, pointB, pointC);
        double orientationABSun = orientationTriangle(pointA, pointB, intoPoint);
        double orientationBCSun = orientationTriangle(pointB, pointC, intoPoint);
        double orientationCASun = orientationTriangle(pointC, pointA, intoPoint);

        return (orientationTrianglePlanets >= -EPSILON && orientationABSun >= -EPSILON && orientationBCSun >= -EPSILON && orientationCASun >= -EPSILON) ||
                (orientationTrianglePlanets <= EPSILON && orientationABSun <= EPSILON && orientationBCSun <= EPSILON && orientationCASun <= EPSILON);
    }

    /**
     * Moves the coordinates of the point of a circle, given its angle, center and its radius.
     *
     * @param planetCoordinate
     * @param radio
     * @param actualAngle
     * @param centralPoint
     */
    public static void moveTheCirclePoint(Coordinate planetCoordinate, Double radio, Double actualAngle,
            Coordinate centralPoint) {
        double radians = Math.toRadians(actualAngle);
        planetCoordinate.setLongitude(centralPoint.getLongitude() + radio * Math.cos(radians));
        planetCoordinate.setLatitude(centralPoint.getLatitude() + radio * Math.sin(radians));
    }
}
