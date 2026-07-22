package com.cuccorese.galaxy.util.geometry;

import com.cuccorese.galaxy.domain.Coordinate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeometryUtilsTest {

    @Test
    void testConstructor() {
        GeometryUtils utils = new GeometryUtils();
        assertNotNull(utils);
    }

    @Test
    void testThreeCollinearPoints_Case1_BCMax() {
        Coordinate pA = new Coordinate(1.0, 1.0);
        Coordinate pB = new Coordinate(0.0, 0.0);
        Coordinate pC = new Coordinate(2.0, 2.0);

        assertTrue(GeometryUtils.threeCollinearPoints(pA, pB, pC));
    }

    @Test
    void testThreeCollinearPoints_Case2_ACMax() {
        Coordinate pA = new Coordinate(0.0, 0.0);
        Coordinate pB = new Coordinate(1.0, 1.0);
        Coordinate pC = new Coordinate(2.0, 2.0);

        assertTrue(GeometryUtils.threeCollinearPoints(pA, pB, pC));
    }

    @Test
    void testThreeCollinearPoints_Case3_ABMax() {
        Coordinate pA = new Coordinate(2.0, 2.0);
        Coordinate pB = new Coordinate(0.0, 0.0);
        Coordinate pC = new Coordinate(1.0, 1.0);

        assertTrue(GeometryUtils.threeCollinearPoints(pA, pB, pC));
    }

    @Test
    void testThreeCollinearPoints_False_BCMax() {
        Coordinate pA = new Coordinate(0.0, 0.0);
        Coordinate pB = new Coordinate(1.0, 0.0);
        Coordinate pC = new Coordinate(0.0, 1.0);

        assertFalse(GeometryUtils.threeCollinearPoints(pA, pB, pC));
    }

    @Test
    void testThreeCollinearPoints_False_ABMax() {
        Coordinate pA = new Coordinate(0.0, 2.0);
        Coordinate pB = new Coordinate(0.0, 0.0);
        Coordinate pC = new Coordinate(1.0, 1.0);

        assertFalse(GeometryUtils.threeCollinearPoints(pA, pB, pC));
    }

    @Test
    void testThreeCollinearPoints_False_ACMax() {
        Coordinate pA = new Coordinate(0.0, 0.0);
        Coordinate pB = new Coordinate(1.0, 1.0);
        Coordinate pC = new Coordinate(0.0, 2.0);

        assertFalse(GeometryUtils.threeCollinearPoints(pA, pB, pC));
    }

    @Test
    void testCalculatePerimeter() {
        Coordinate p1 = new Coordinate(0.0, 0.0);
        Coordinate p2 = new Coordinate(3.0, 0.0);
        Coordinate p3 = new Coordinate(0.0, 4.0);

        double perimeter = GeometryUtils.calculatePerimeter(p1, p2, p3);
        assertEquals(12.0, perimeter, 0.001);
    }

    @Test
    void testIsSunIntoTheTriangle_InsidePositiveOrientation() {
        Coordinate pA = new Coordinate(-5.0, 10.0);
        Coordinate pB = new Coordinate(-5.0, -10.0);
        Coordinate pC = new Coordinate(10.0, 0.0);
        Coordinate sun = new Coordinate(0.0, 0.0);

        assertTrue(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, sun));
    }

    @Test
    void testIsSunIntoTheTriangle_InsideNegativeOrientation() {
        Coordinate pA = new Coordinate(-5.0, -10.0);
        Coordinate pB = new Coordinate(-5.0, 10.0);
        Coordinate pC = new Coordinate(10.0, 0.0);
        Coordinate sun = new Coordinate(0.0, 0.0);

        assertTrue(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, sun));
    }

    @Test
    void testIsSunIntoTheTriangle_ShortCircuitBranches_PositiveOrientation() {
        Coordinate pA = new Coordinate(-5.0, 10.0);
        Coordinate pB = new Coordinate(-5.0, -10.0);
        Coordinate pC = new Coordinate(10.0, 0.0);

        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(20.0, 0.0)));
        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(-10.0, 20.0)));
        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(-10.0, -20.0)));
        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(5.0, 5.0)));
    }

    @Test
    void testIsSunIntoTheTriangle_ShortCircuitBranches_NegativeOrientation() {
        Coordinate pA = new Coordinate(-5.0, -10.0);
        Coordinate pB = new Coordinate(-5.0, 10.0);
        Coordinate pC = new Coordinate(10.0, 0.0);

        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(20.0, 0.0)));
        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(-10.0, -20.0)));
        assertFalse(GeometryUtils.isSunIntoTheTriangle(pA, pB, pC, new Coordinate(-10.0, 20.0)));
    }

    @Test
    void testMoveTheCirclePoint() {
        Coordinate planetCoord = new Coordinate(0.0, 0.0);
        Coordinate center = new Coordinate(0.0, 0.0);
        Double radio = 100.0;
        Double angle = 0.0;

        GeometryUtils.moveTheCirclePoint(planetCoord, radio, angle, center);
        assertEquals(100.0, planetCoord.getLongitude(), 0.001);
        assertEquals(0.0, planetCoord.getLatitude(), 0.001);
    }
}
