package com.weather.solar.domain.model;

public record Planet(
        String name,
        double distance,
        double angularSpeedDegPerDay,
        boolean clockwise
) {
    public Position getPositionAtDay(final double day) {
        final double speed = clockwise ? -angularSpeedDegPerDay : angularSpeedDegPerDay;
        final double angleDeg = speed * day;
        final double angleRad = Math.toRadians(angleDeg);
        final double x = distance * Math.cos(angleRad);
        final double y = distance * Math.sin(angleRad);
        return new Position(x, y);
    }
}
