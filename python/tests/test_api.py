"""Integration tests for FastAPI endpoints."""

from fastapi.testclient import TestClient
import pytest

from weather_system.api.app import app, get_clima_stat, init_app, repository


@pytest.fixture(autouse=True)
def reset_repository() -> None:
    repository.clear()


def test_get_clima_endpoint() -> None:
    with TestClient(app) as client:
        response = client.get("/clima?dia=0")
        assert response.status_code == 200
        data = response.json()
        assert data["dia"] == 0
        assert data["clima"] == "sequia"


def test_get_clima_missing_param() -> None:
    with TestClient(app) as client:
        response = client.get("/clima")
        assert response.status_code == 422


def test_get_clima_stat_endpoint() -> None:
    with TestClient(app) as client:
        response = client.get("/clima/stat")
        assert response.status_code == 200
        data = response.json()
        assert data["total_dias"] == 3650
        assert "dias_sequia" in data
        assert "dias_lluvia" in data
        assert "dias_optimos" in data
        assert "dias_normales" in data
        assert "pico_lluvia_perimetro" in data


def test_get_clima_stat_direct_call_uninitialized() -> None:
    repository.clear()
    stats = get_clima_stat()
    assert stats.total_dias == 3650


def test_init_app_direct_call() -> None:
    repository.clear()
    init_app()
    assert repository.count() == 3650
    # Calling init_app again does not duplicate since repository.count() > 0
    init_app()
    assert repository.count() == 3650
