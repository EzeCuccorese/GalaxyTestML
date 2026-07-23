"""FastAPI application for Solar System Weather Prediction API."""

from contextlib import asynccontextmanager
from typing import AsyncGenerator
from fastapi import FastAPI, Query

from weather_system.application.service import (
    WeatherResponse,
    WeatherService,
    WeatherStatisticsResponse,
)
from weather_system.application.simulation import SimulationJob
from weather_system.domain.service import WeatherPredictor
from weather_system.infrastructure.repository import WeatherRepository


# Global singletons for API instance
repository = WeatherRepository()
predictor = WeatherPredictor()
service = WeatherService(repository=repository, predictor=predictor)


def init_app() -> None:
    """Initialize repository with 10 years (3650 days) batch simulation."""
    if repository.count() == 0:
        job = SimulationJob(predictor=predictor, repository=repository)
        job.run(total_days=3650)


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncGenerator[None, None]:
    """FastAPI lifespan context manager for startup tasks."""
    init_app()
    yield


from fastapi.middleware.cors import CORSMiddleware

app = FastAPI(
    title="Solar System Weather Prediction API",
    description="API for querying 10-year planetary weather forecasts",
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/clima", response_model=WeatherResponse)
def get_clima(dia: int = Query(..., description="Day number")) -> WeatherResponse:
    """GET /clima?dia=566 -> {"dia": 566, "clima": "lluvia"}"""
    forecast = service.get_forecast(day=dia)
    return WeatherResponse(dia=forecast.day, clima=forecast.weather.value)


@app.get("/clima/stat", response_model=WeatherStatisticsResponse)
def get_clima_stat() -> WeatherStatisticsResponse:
    """GET /clima/stat -> 10-year weather summary statistics."""
    # Ensure initialized if called before lifespan
    if repository.count() == 0:
        init_app()
    return service.get_statistics()
