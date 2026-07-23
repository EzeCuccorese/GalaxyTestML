"""Domain models for Solar System Weather Prediction."""

from dataclasses import dataclass
from enum import Enum
import math


class WeatherType(str, Enum):
    """Weather condition enum."""

    SEQUIA = "sequia"
    OPTIMO = "condiciones optimas de presion y temperatura"
    LLUVIA = "lluvia"
    NORMAL = "normal"


@dataclass(frozen=True)
class Position:
    """2D Cartesian position (x, y)."""

    x: float
    y: float

    def distance_to(self, other: "Position") -> float:
        """Calculate Euclidean distance to another position."""
        return math.hypot(self.x - other.x, self.y - other.y)

    def cross_product(self, other: "Position") -> float:
        """Calculate 2D cross product of vectors from origin to self and other (x1*y2 - y1*x2)."""
        return self.x * other.y - self.y * other.x


@dataclass(frozen=True)
class Planet:
    """Planetary body with circular orbit parameters."""

    name: str
    distance: float  # Distance from Sun (origin)
    angular_speed_deg: float  # Degrees per day (positive = counterclockwise, negative = clockwise)

    def get_position(self, day: int) -> Position:
        """Calculate 2D position at a specific day."""
        angle_deg = (self.angular_speed_deg * day) % 360.0
        angle_rad = math.radians(angle_deg)
        x = self.distance * math.cos(angle_rad)
        y = self.distance * math.sin(angle_rad)
        return Position(x=x, y=y)


@dataclass(frozen=True)
class WeatherForecast:
    """Weather prediction result for a specific day."""

    day: int
    weather: WeatherType
    perimeter: float = 0.0


class SolarSystem:
    """Solar system containing planets in orbit around the Sun at (0,0)."""

    def __init__(self, planets: list[Planet] | None = None) -> None:
        if planets is None:
            self.planets = [
                Planet(name="Ferengi", distance=500.0, angular_speed_deg=-1.0),
                Planet(name="Betasoide", distance=2000.0, angular_speed_deg=-3.0),
                Planet(name="Vulcano", distance=1000.0, angular_speed_deg=5.0),
            ]
        else:
            self.planets = planets

    def get_positions(self, day: int) -> list[Position]:
        """Get positions of all planets on a given day."""
        return [planet.get_position(day) for planet in self.planets]
