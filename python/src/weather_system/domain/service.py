"""Domain service for weather prediction logic."""

from weather_system.domain.models import (
    Position,
    SolarSystem,
    WeatherForecast,
    WeatherType,
)


class WeatherPredictor:
    """Domain service that computes weather forecast for a given day."""

    def __init__(
        self,
        solar_system: SolarSystem | None = None,
        collinear_tolerance: float = 1e-3,
    ) -> None:
        self.solar_system = solar_system or SolarSystem()
        self.collinear_tolerance = collinear_tolerance

    def predict(self, day: int) -> WeatherForecast:
        """Predict weather forecast for a specific day."""
        positions = self.solar_system.get_positions(day)
        if len(positions) < 3:
            return WeatherForecast(day=day, weather=WeatherType.NORMAL, perimeter=0.0)

        p1, p2, p3 = positions[0], positions[1], positions[2]

        # 1. Check if planets are collinear with each other
        cross_planets = (p2.x - p1.x) * (p3.y - p1.y) - (p2.y - p1.y) * (p3.x - p1.x)
        is_collinear_planets = abs(cross_planets) <= self.collinear_tolerance

        if is_collinear_planets:
            # Check if collinear with Sun at (0,0)
            cross_sun = p1.cross_product(p2)
            is_collinear_sun = abs(cross_sun) <= self.collinear_tolerance

            if is_collinear_sun:
                return WeatherForecast(day=day, weather=WeatherType.SEQUIA, perimeter=0.0)
            return WeatherForecast(day=day, weather=WeatherType.OPTIMO, perimeter=0.0)

        # 2. Planets form a non-degenerate triangle
        perimeter = p1.distance_to(p2) + p2.distance_to(p3) + p3.distance_to(p1)

        # Check if Sun (0,0) is inside the triangle
        c1 = p1.cross_product(p2)
        c2 = p2.cross_product(p3)
        c3 = p3.cross_product(p1)

        tol = self.collinear_tolerance
        all_non_negative = c1 >= -tol and c2 >= -tol and c3 >= -tol
        all_non_positive = c1 <= tol and c2 <= tol and c3 <= tol

        if all_non_negative or all_non_positive:
            return WeatherForecast(day=day, weather=WeatherType.LLUVIA, perimeter=perimeter)

        return WeatherForecast(day=day, weather=WeatherType.NORMAL, perimeter=0.0)
