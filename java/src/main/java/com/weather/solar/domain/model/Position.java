package com.weather.solar.domain.model;

public record Position(double x, double y) {

    public double distanceTo(final Position other) {
        final double dx = this.x - other.x;
        final double dy = this.y - other.y;
        return Math.hypot(dx, dy);
    }

    public double crossProduct(final Position b, final Position c) {
        return (b.x - this.x) * (c.y - this.y) - (b.y - this.y) * (c.x - this.x);
    }

    public static double triangleArea(final Position a, final Position b, final Position c) {
        return 0.5 * Math.abs(a.crossProduct(b, c));
    }

    public static boolean areCollinear(final Position a, final Position b, final Position c, final double epsilon) {
        return triangleArea(a, b, c) <= epsilon;
    }

    public static double trianglePerimeter(final Position a, final Position b, final Position c) {
        return a.distanceTo(b) + b.distanceTo(c) + c.distanceTo(a);
    }

    public static boolean isPointInsideTriangle(
            final Position p,
            final Position a,
            final Position b,
            final Position c,
            final double epsilon
    ) {
        final double cp1 = p.crossProduct(a, b);
        final double cp2 = p.crossProduct(b, c);
        final double cp3 = p.crossProduct(c, a);

        final boolean allPositive = cp1 > epsilon && cp2 > epsilon && cp3 > epsilon;
        final boolean allNegative = cp1 < -epsilon && cp2 < -epsilon && cp3 < -epsilon;

        return allPositive || allNegative;
    }
}
