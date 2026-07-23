package com.weather.solar.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionTest {

    @Test
    void shouldCalculateDistanceTo() {
        // Arrange
        final Position p1 = new Position(0.0, 0.0);
        final Position p2 = new Position(3.0, 4.0);

        // Act
        final double distance = p1.distanceTo(p2);

        // Assert
        assertEquals(5.0, distance, 1e-6);
    }

    @Test
    void shouldCalculateCrossProduct() {
        // Arrange
        final Position p = new Position(0.0, 0.0);
        final Position a = new Position(1.0, 0.0);
        final Position b = new Position(0.0, 1.0);

        // Act
        final double cp = p.crossProduct(a, b);

        // Assert
        assertEquals(1.0, cp, 1e-6);
    }

    @Test
    void shouldCalculateTriangleArea() {
        // Arrange
        final Position a = new Position(0.0, 0.0);
        final Position b = new Position(4.0, 0.0);
        final Position c = new Position(0.0, 3.0);

        // Act
        final double area = Position.triangleArea(a, b, c);

        // Assert
        assertEquals(6.0, area, 1e-6);
    }

    @Test
    void shouldDetectCollinearPoints() {
        // Arrange
        final Position a = new Position(0.0, 0.0);
        final Position b = new Position(2.0, 2.0);
        final Position c = new Position(4.0, 4.0);

        // Act
        final boolean collinear = Position.areCollinear(a, b, c, 1e-4);

        // Assert
        assertTrue(collinear);
    }

    @Test
    void shouldCalculateTrianglePerimeter() {
        // Arrange
        final Position a = new Position(0.0, 0.0);
        final Position b = new Position(3.0, 0.0);
        final Position c = new Position(0.0, 4.0);

        // Act
        final double perimeter = Position.trianglePerimeter(a, b, c);

        // Assert
        assertEquals(12.0, perimeter, 1e-6);
    }

    @Test
    void shouldDetectPointInsideTriangleCounterClockwise() {
        // Arrange
        final Position p = new Position(0.0, 0.0);
        final Position a = new Position(2.0, -1.0);
        final Position b = new Position(0.0, 2.0);
        final Position c = new Position(-2.0, -1.0);

        // Act
        final boolean inside = Position.isPointInsideTriangle(p, a, b, c, 1e-4);

        // Assert
        assertTrue(inside);
    }

    @Test
    void shouldDetectPointInsideTriangleClockwise() {
        // Arrange
        final Position p = new Position(0.0, 0.0);
        final Position a = new Position(2.0, -1.0);
        final Position b = new Position(-2.0, -1.0);
        final Position c = new Position(0.0, 2.0);

        // Act
        final boolean inside = Position.isPointInsideTriangle(p, a, b, c, 1e-4);

        // Assert
        assertTrue(inside);
    }

    @Test
    void shouldDetectPointOutsideTriangle() {
        // Arrange
        final Position p = new Position(10.0, 10.0);
        final Position a = new Position(1.0, 0.0);
        final Position b = new Position(0.0, 1.0);
        final Position c = new Position(-1.0, -1.0);

        // Act
        final boolean inside = Position.isPointInsideTriangle(p, a, b, c, 1e-4);

        // Assert
        assertFalse(inside);
    }

    @Test
    void shouldDetectPointOnBoundaryAsNotStrictlyInside() {
        // Arrange
        final Position p = new Position(0.0, 0.0);
        final Position a = new Position(0.0, 0.0);
        final Position b = new Position(1.0, 0.0);
        final Position c = new Position(0.0, 1.0);

        // Act
        final boolean inside = Position.isPointInsideTriangle(p, a, b, c, 1e-4);

        // Assert
        assertFalse(inside);
    }
}
