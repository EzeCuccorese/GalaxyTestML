"""Simulation job for precalculating weather forecasts."""

from weather_system.domain.service import WeatherPredictor
from weather_system.infrastructure.repository import WeatherRepository


class SimulationJob:
    """Batch job that precalculates weather forecasts for a period of days."""

    def __init__(
        self,
        predictor: WeatherPredictor | None = None,
        repository: WeatherRepository | None = None,
    ) -> None:
        self.predictor = predictor or WeatherPredictor()
        self.repository = repository or WeatherRepository()

    def run(self, total_days: int = 3650) -> None:
        """Execute batch simulation for total_days (default 3650 = 10 years)."""
        forecasts = [self.predictor.predict(day) for day in range(total_days)]
        self.repository.save_all(forecasts)
