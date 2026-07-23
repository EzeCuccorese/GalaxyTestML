"""Unit tests for application service and simulation job."""

import pytest

from weather_system.application.service import WeatherService
from weather_system.application.simulation import SimulationJob
from weather_system.domain.models import WeatherForecast, WeatherType
from weather_system.infrastructure.repository import WeatherRepository


def test_simulation_job_execution() -> None:
    repo = WeatherRepository()
    job = SimulationJob(repository=repo)
    job.run(total_days=100)
    assert repo.count() == 100
    assert repo.get_by_day(0) is not None


def test_weather_service_forecast_and_stats() -> None:
    repo = WeatherRepository()
    service = WeatherService(repository=repo)

    # Empty stats test
    empty_stats = service.get_statistics()
    assert empty_stats.total_dias == 0
    assert empty_stats.dia_pico_lluvia is None
    assert empty_stats.pico_lluvia_perimetro == 0.0

    # Test on-demand forecast fetch when missing from repo
    forecast_on_demand = service.get_forecast(day=0)
    assert forecast_on_demand.day == 0
    assert forecast_on_demand.weather == WeatherType.SEQUIA

    # Populate repo with controlled forecasts
    forecasts = [
        WeatherForecast(day=0, weather=WeatherType.SEQUIA, perimeter=0.0),
        WeatherForecast(day=1, weather=WeatherType.SEQUIA, perimeter=0.0),
        WeatherForecast(day=2, weather=WeatherType.LLUVIA, perimeter=500.0),
        WeatherForecast(day=3, weather=WeatherType.LLUVIA, perimeter=800.0),
        WeatherForecast(day=4, weather=WeatherType.OPTIMO, perimeter=0.0),
        WeatherForecast(day=5, weather=WeatherType.NORMAL, perimeter=0.0),
        WeatherForecast(day=6, weather=WeatherType.LLUVIA, perimeter=800.0),  # Tied max perimeter
    ]
    repo.save_all(forecasts)

    # Get stored forecast
    f2 = service.get_forecast(day=2)
    assert f2.day == 2
    assert f2.weather == WeatherType.LLUVIA

    # Compute statistics
    stats = service.get_statistics()
    assert stats.total_dias == 7
    assert stats.dias_sequia == 2
    assert stats.dias_lluvia == 3
    assert stats.dias_optimos == 1
    assert stats.dias_normales == 1

    # Periods check:
    # Day 0-1: SEQUIA (period 1)
    # Day 2-3: LLUVIA (period 1)
    # Day 4: OPTIMO (period 1)
    # Day 5: NORMAL (period 1)
    # Day 6: LLUVIA (period 2)
    assert stats.periodos_sequia == 1
    assert stats.periodos_lluvia == 2
    assert stats.periodos_optimos == 1
    assert stats.periodos_normales == 1

    # Tied max rain peak check (days 3 and 6)
    assert stats.dia_pico_lluvia == 3
    assert stats.dias_pico_lluvia == [3, 6]
    assert stats.pico_lluvia_perimetro == pytest.approx(800.0)
