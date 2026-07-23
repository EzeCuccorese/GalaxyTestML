"""Unit tests for domain models and services."""

import math
import pytest

from weather_system.domain.models import (
    Planet,
    Position,
    SolarSystem,
    WeatherForecast,
    WeatherType,
)
from weather_system.domain.service import WeatherPredictor


def test_weather_type_values() -> None:
    assert WeatherType.SEQUIA.value == "sequia"
    assert WeatherType.OPTIMO.value == "condiciones optimas de presion y temperatura"
    assert WeatherType.LLUVIA.value == "lluvia"
    assert WeatherType.NORMAL.value == "normal"


def test_position_distance_and_cross_product() -> None:
    p1 = Position(0.0, 0.0)
    p2 = Position(3.0, 4.0)
    assert p1.distance_to(p2) == pytest.approx(5.0)

    p3 = Position(1.0, 2.0)
    p4 = Position(3.0, 4.0)
    # 1*4 - 2*3 = -2
    assert p3.cross_product(p4) == pytest.approx(-2.0)


def test_planet_get_position() -> None:
    planet_ccw = Planet(name="TestCCW", distance=100.0, angular_speed_deg=90.0)
    pos_day0 = planet_ccw.get_position(0)
    assert pos_day0.x == pytest.approx(100.0)
    assert pos_day0.y == pytest.approx(0.0)

    pos_day1 = planet_ccw.get_position(1)
    assert pos_day1.x == pytest.approx(0.0)
    assert pos_day1.y == pytest.approx(100.0)

    planet_cw = Planet(name="TestCW", distance=100.0, angular_speed_deg=-90.0)
    pos_day1_cw = planet_cw.get_position(1)
    assert pos_day1_cw.x == pytest.approx(0.0)
    assert pos_day1_cw.y == pytest.approx(-100.0)


def test_solar_system_default_and_custom() -> None:
    ss_default = SolarSystem()
    assert len(ss_default.planets) == 3
    assert ss_default.planets[0].name == "Ferengi"
    assert ss_default.planets[1].name == "Betasoide"
    assert ss_default.planets[2].name == "Vulcano"

    positions = ss_default.get_positions(0)
    assert len(positions) == 3
    assert positions[0].x == pytest.approx(500.0)
    assert positions[1].x == pytest.approx(2000.0)
    assert positions[2].x == pytest.approx(1000.0)

    custom_planets = [Planet(name="P1", distance=10.0, angular_speed_deg=1.0)]
    ss_custom = SolarSystem(planets=custom_planets)
    assert len(ss_custom.planets) == 1


def test_weather_predictor_day0_sequia() -> None:
    predictor = WeatherPredictor()
    forecast = predictor.predict(0)
    assert forecast.weather == WeatherType.SEQUIA
    assert forecast.perimeter == pytest.approx(0.0)


def test_weather_predictor_fewer_than_3_planets() -> None:
    ss_small = SolarSystem(planets=[
        Planet(name="P1", distance=10.0, angular_speed_deg=1.0),
        Planet(name="P2", distance=20.0, angular_speed_deg=2.0),
    ])
    predictor = WeatherPredictor(solar_system=ss_small)
    forecast = predictor.predict(0)
    assert forecast.weather == WeatherType.NORMAL
    assert forecast.perimeter == pytest.approx(0.0)


def test_weather_predictor_optimo_collinear_planets_not_sun() -> None:
    # 3 planets collinear with each other on line y = 10 (not passing through origin)
    class MockSolarSystem(SolarSystem):
        def get_positions(self, day: int) -> list[Position]:
            return [
                Position(0.0, 10.0),
                Position(5.0, 10.0),
                Position(10.0, 10.0),
            ]

    predictor = WeatherPredictor(solar_system=MockSolarSystem())
    forecast = predictor.predict(1)
    assert forecast.weather == WeatherType.OPTIMO
    assert forecast.perimeter == pytest.approx(0.0)


def test_weather_predictor_lluvia_clockwise_and_counterclockwise() -> None:
    # Vertices forming triangle around Sun (0,0) in CCW order
    class MockSolarSystemCCW(SolarSystem):
        def get_positions(self, day: int) -> list[Position]:
            return [
                Position(10.0, 10.0),
                Position(-10.0, 10.0),
                Position(0.0, -10.0),
            ]

    predictor_ccw = WeatherPredictor(solar_system=MockSolarSystemCCW())
    forecast_ccw = predictor_ccw.predict(1)
    assert forecast_ccw.weather == WeatherType.LLUVIA
    assert forecast_ccw.perimeter > 0.0

    # Vertices forming triangle around Sun (0,0) in CW order
    class MockSolarSystemCW(SolarSystem):
        def get_positions(self, day: int) -> list[Position]:
            return [
                Position(10.0, 10.0),
                Position(0.0, -10.0),
                Position(-10.0, 10.0),
            ]

    predictor_cw = WeatherPredictor(solar_system=MockSolarSystemCW())
    forecast_cw = predictor_cw.predict(1)
    assert forecast_cw.weather == WeatherType.LLUVIA
    assert forecast_cw.perimeter > 0.0


def test_weather_predictor_normal_sun_outside() -> None:
    # Vertices forming triangle that does NOT contain Sun (0,0)
    class MockSolarSystemOutside(SolarSystem):
        def get_positions(self, day: int) -> list[Position]:
            return [
                Position(10.0, 10.0),
                Position(20.0, 10.0),
                Position(15.0, 20.0),
            ]

    predictor = WeatherPredictor(solar_system=MockSolarSystemOutside())
    forecast = predictor.predict(1)
    assert forecast.weather == WeatherType.NORMAL
    assert forecast.perimeter == pytest.approx(0.0)
