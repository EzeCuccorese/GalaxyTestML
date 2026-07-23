"""In-memory weather repository implementation."""

from weather_system.domain.models import WeatherForecast


class WeatherRepository:
    """In-memory repository for storing and querying weather forecasts."""

    def __init__(self) -> None:
        self._store: dict[int, WeatherForecast] = {}

    def save(self, forecast: WeatherForecast) -> None:
        """Save or update a weather forecast."""
        self._store[forecast.day] = forecast

    def save_all(self, forecasts: list[WeatherForecast]) -> None:
        """Save a list of weather forecasts."""
        for forecast in forecasts:
            self.save(forecast)

    def get_by_day(self, day: int) -> WeatherForecast | None:
        """Retrieve forecast for a given day."""
        return self._store.get(day)

    def get_all(self) -> list[WeatherForecast]:
        """Get all stored forecasts sorted by day."""
        return [self._store[d] for d in sorted(self._store.keys())]

    def count(self) -> int:
        """Return total stored forecasts count."""
        return len(self._store)

    def clear(self) -> None:
        """Clear all stored forecasts."""
        self._store.clear()
