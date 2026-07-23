package com.weather.solar.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanetTest {

    @Test
    void shouldCalculateClockwisePositionAtDayZero() {
        // Arrange
        final Planet ferengi = new Planet("Ferengi", 500.0, 1.0, true);

        // Act
        final Position pos = ferengi.getPositionAtDay(0);

        // Assert
        assertEquals(500.0, pos.x(), 1e-6);
        assertEquals(0.0, pos.y(), 1e-6);
    }

    @Test
    void shouldCalculateClockwisePositionAt90Days() {
        // Arrange
        final Planet ferengi = new Planet("Ferengi", 500.0, 1.0, true);

        // Act
        final Position pos = ferengi.getPositionAtDay(90);

        // Assert
        assertEquals(0.0, pos.x(), 1e-5);
        assertEquals(-500.0, pos.y(), 1e-5);
    }

    @Test
    void shouldCalculateCounterClockwisePositionAt90Days() {
        // Arrange
        final Planet vulcano = new Planet("Vulcano", 1000.0, 5.0, false);

        // Act
        final Position pos = vulcano.getPositionAtDay(90);

        // Assert
        // 5 * 90 = 450 deg = 90 deg
        assertEquals(0.0, pos.x(), 1e-5);
        assertEquals(1000.0, pos.y(), 1e-5);
    }
}
