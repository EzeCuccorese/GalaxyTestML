"""Application service for weather queries and statistics."""

from typing import Any
from pydantic import BaseModel, Field

from weather_system.domain.models import WeatherForecast, WeatherType
from weather_system.domain.service import WeatherPredictor
from weather_system.infrastructure.repository import WeatherRepository


class WeatherResponse(BaseModel):
    """API response model for weather by day endpoint."""

    dia: int
    clima: str


class WeatherStatisticsResponse(BaseModel):
    """API response model for statistics endpoint."""

    total_dias: int = Field(..., description="Total days analyzed")
    periodos_sequia: int = Field(..., description="Count of drought periods")
    periodos_lluvia: int = Field(..., description="Count of rain periods")
    periodos_optimos: int = Field(..., description="Count of optimal pressure/temp periods")
    periodos_normales: int = Field(..., description="Count of normal weather periods")
    dias_sequia: int = Field(..., description="Total drought days")
    dias_lluvia: int = Field(..., description="Total rain days")
    dias_optimos: int = Field(..., description="Total optimal days")
    dias_normales: int = Field(..., description="Total normal days")
    dia_pico_lluvia: int | None = Field(None, description="Primary peak rain day index")
    dias_pico_lluvia: list[int] = Field(default_factory=list, description="All peak rain day indices")
    pico_lluvia_perimetro: float = Field(0.0, description="Maximum triangle perimeter during rain")


class WeatherService:
    """Service providing weather predictions and statistical analysis."""

    def __init__(
        self,
        repository: WeatherRepository,
        predictor: WeatherPredictor | None = None,
    ) -> None:
        self.repository = repository
        self.predictor = predictor or WeatherPredictor()

    def get_forecast(self, day: int) -> WeatherForecast:
        """Retrieve weather forecast for a given day, computing on demand if missing."""
        forecast = self.repository.get_by_day(day)
        if forecast is None:
            forecast = self.predictor.predict(day)
        return forecast

    def get_statistics(self) -> WeatherStatisticsResponse:
        """Compute summary statistics for all stored weather forecasts."""
        forecasts = self.repository.get_all()
        if not forecasts:
            return WeatherStatisticsResponse(
                total_dias=0,
                periodos_sequia=0,
                periodos_lluvia=0,
                periodos_optimos=0,
                periodos_normales=0,
                dias_sequia=0,
                dias_lluvia=0,
                dias_optimos=0,
                dias_normales=0,
                dia_pico_lluvia=None,
                dias_pico_lluvia=[],
                pico_lluvia_perimetro=0.0,
            )

        total_dias = len(forecasts)
        dias_sequia = 0
        dias_lluvia = 0
        dias_optimos = 0
        dias_normales = 0

        periodos_sequia = 0
        periodos_lluvia = 0
        periodos_optimos = 0
        periodos_normales = 0

        max_perimeter = 0.0
        peak_rain_days: list[int] = []

        current_weather: WeatherType | None = None

        for forecast in forecasts:
            # Count days by type
            if forecast.weather == WeatherType.SEQUIA:
                dias_sequia += 1
            elif forecast.weather == WeatherType.LLUVIA:
                dias_lluvia += 1
                if forecast.perimeter > max_perimeter + 1e-6:
                    max_perimeter = forecast.perimeter
                    peak_rain_days = [forecast.day]
                elif abs(forecast.perimeter - max_perimeter) <= 1e-6 and max_perimeter > 0:
                    peak_rain_days.append(forecast.day)
            elif forecast.weather == WeatherType.OPTIMO:
                dias_optimos += 1
            else:
                dias_normales += 1

            # Count contiguous periods
            if forecast.weather != current_weather:
                current_weather = forecast.weather
                if forecast.weather == WeatherType.SEQUIA:
                    periodos_sequia += 1
                elif forecast.weather == WeatherType.LLUVIA:
                    periodos_lluvia += 1
                elif forecast.weather == WeatherType.OPTIMO:
                    periodos_optimos += 1
                else:
                    periodos_normales += 1

        primary_peak = peak_rain_days[0] if peak_rain_days else None

        return WeatherStatisticsResponse(
            total_dias=total_dias,
            periodos_sequia=periodos_sequia,
            periodos_lluvia=periodos_lluvia,
            periodos_optimos=periodos_optimos,
            periodos_normales=periodos_normales,
            dias_sequia=dias_sequia,
            dias_lluvia=dias_lluvia,
            dias_optimos=dias_optimos,
            dias_normales=dias_normales,
            dia_pico_lluvia=primary_peak,
            dias_pico_lluvia=peak_rain_days,
            pico_lluvia_perimetro=round(max_perimeter, 4),
        )
