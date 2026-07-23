"""Unit tests for infrastructure repository."""

from weather_system.domain.models import WeatherForecast, WeatherType
from weather_system.infrastructure.repository import WeatherRepository


def test_repository_crud_operations() -> None:
    repo = WeatherRepository()
    assert repo.count() == 0
    assert repo.get_all() == []
    assert repo.get_by_day(10) is None

    f1 = WeatherForecast(day=10, weather=WeatherType.LLUVIA, perimeter=100.0)
    f2 = WeatherForecast(day=5, weather=WeatherType.SEQUIA, perimeter=0.0)

    repo.save(f1)
    assert repo.count() == 1
    assert repo.get_by_day(10) == f1

    repo.save_all([f2])
    assert repo.count() == 2

    # Verify get_all returns sorted by day
    all_items = repo.get_all()
    assert len(all_items) == 2
    assert all_items[0].day == 5
    assert all_items[1].day == 10

    repo.clear()
    assert repo.count() == 0
    assert repo.get_all() == []
