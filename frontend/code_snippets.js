const CODE_SNIPPETS = {
  java: {
    domainModel: `// Domain Models in Java 21 (Records & Enums)
package com.weather.solar.domain.model;

import java.util.List;

public record Position(double x, double y) {
    public double distanceTo(final Position other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    public double crossProduct(final Position other) {
        return this.x * other.y - this.y * other.x;
    }
}

public record Planet(String name, double distance, double angularSpeedDeg) {
    public Position getPosition(final int day) {
        final double angleDeg = (angularSpeedDeg * day) % 360.0;
        final double angleRad = Math.toRadians(angleDeg);
        final double x = distance * Math.cos(angleRad);
        final double y = distance * Math.sin(angleRad);
        return new Position(x, y);
    }
}

public enum WeatherType {
    SEQUIA("sequia"),
    OPTIMO("condiciones optimas de presion y temperatura"),
    LLUVIA("lluvia"),
    NORMAL("normal");

    private final String value;
    WeatherType(final String value) { this.value = value; }
    public String getValue() { return value; }
}

public record WeatherForecast(int day, WeatherType weather, double perimeter) {}`,

    domainService: `// Domain Service in Java 21 (WeatherPredictor)
package com.weather.solar.domain.service;

import com.weather.solar.domain.model.*;
import java.util.List;

public class WeatherPredictor {
    private final SolarSystem solarSystem;
    private final double collinearTolerance;

    public WeatherPredictor(final SolarSystem solarSystem, final double collinearTolerance) {
        this.solarSystem = solarSystem;
        this.collinearTolerance = collinearTolerance;
    }

    public WeatherForecast predict(final int day) {
        final List<Position> pos = solarSystem.getPositions(day);
        final Position p1 = pos.get(0), p2 = pos.get(1), p3 = pos.get(2);

        final double crossPlanets = (p2.x() - p1.x()) * (p3.y() - p1.y()) - (p2.y() - p1.y()) * (p3.x() - p1.x());
        final boolean isCollinearPlanets = Math.abs(crossPlanets) <= collinearTolerance;

        if (isCollinearPlanets) {
            final double crossSun = p1.crossProduct(p2);
            if (Math.abs(crossSun) <= collinearTolerance) {
                return new WeatherForecast(day, WeatherType.SEQUIA, 0.0);
            }
            return new WeatherForecast(day, WeatherType.OPTIMO, 0.0);
        }

        final double perimeter = p1.distanceTo(p2) + p2.distanceTo(p3) + p3.distanceTo(p1);
        final double c1 = p1.crossProduct(p2);
        final double c2 = p2.crossProduct(p3);
        final double c3 = p3.crossProduct(p1);

        final boolean sunInside = (c1 >= -collinearTolerance && c2 >= -collinearTolerance && c3 >= -collinearTolerance)
                               || (c1 <= collinearTolerance && c2 <= collinearTolerance && c3 <= collinearTolerance);

        if (sunInside) {
            return new WeatherForecast(day, WeatherType.LLUVIA, perimeter);
        }

        return new WeatherForecast(day, WeatherType.NORMAL, 0.0);
    }
}`,

    batchJob: `// Batch Simulation Job in Java 21
package com.weather.solar.application.service;

import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.service.WeatherPredictor;
import com.weather.solar.domain.port.WeatherRepositoryPort;

import java.util.ArrayList;
import java.util.List;

public class SimulationJob {
    private final WeatherPredictor predictor;
    private final WeatherRepositoryPort repository;

    public SimulationJob(final WeatherPredictor predictor, final WeatherRepositoryPort repository) {
        this.predictor = predictor;
        this.repository = repository;
    }

    public void run10YearSimulation(final int totalDays) {
        final List<WeatherForecast> forecasts = new ArrayList<>();
        for (int day = 0; day < totalDays; day++) {
            forecasts.add(predictor.predict(day));
        }
        repository.saveAll(forecasts);
    }
}`,

    restController: `// REST Controller in Java 21 (Spring Boot 3)
package com.weather.solar.infrastructure.rest;

import com.weather.solar.application.usecase.GetWeatherUseCase;
import com.weather.solar.application.usecase.GetWeatherStatUseCase;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clima")
public class WeatherController {
    private final GetWeatherUseCase getWeatherUseCase;
    private final GetWeatherStatUseCase getWeatherStatUseCase;

    public WeatherController(final GetWeatherUseCase getWeatherUseCase,
                             final GetWeatherStatUseCase getWeatherStatUseCase) {
        this.getWeatherUseCase = getWeatherUseCase;
        this.getWeatherStatUseCase = getWeatherStatUseCase;
    }

    @GetMapping
    public WeatherResponse getWeather(@RequestParam("dia") final int day) {
        return getWeatherUseCase.execute(day);
    }

    @GetMapping("/stat")
    public WeatherStatResponse getStatistics() {
        return getWeatherStatUseCase.execute();
    }
}`
  },

  python: {
    domainModel: `# Domain Models in Python 3.9 (Dataclasses & Enums)
from dataclasses import dataclass
from enum import Enum
import math

class WeatherType(str, Enum):
    SEQUIA = "sequia"
    OPTIMO = "condiciones optimas de presion y temperatura"
    LLUVIA = "lluvia"
    NORMAL = "normal"

@dataclass(frozen=True)
class Position:
    x: float
    y: float

    def distance_to(self, other: "Position") -> float:
        return math.hypot(self.x - other.x, self.y - other.y)

    def cross_product(self, other: "Position") -> float:
        return self.x * other.y - self.y * other.x

@dataclass(frozen=True)
class Planet:
    name: str
    distance: float
    angular_speed_deg: float

    def get_position(self, day: int) -> Position:
        angle_deg = (self.angular_speed_deg * day) % 360.0
        angle_rad = math.radians(angle_deg)
        return Position(
            x=self.distance * math.cos(angle_rad),
            y=self.distance * math.sin(angle_rad)
        )

@dataclass(frozen=True)
class WeatherForecast:
    day: int
    weather: WeatherType
    perimeter: float = 0.0`,

    domainService: `# Domain Service in Python 3.9 (WeatherPredictor)
from weather_system.domain.models import Position, SolarSystem, WeatherForecast, WeatherType

class WeatherPredictor:
    def __init__(self, solar_system: SolarSystem = None, collinear_tolerance: float = 1e-3):
        self.solar_system = solar_system or SolarSystem()
        self.collinear_tolerance = collinear_tolerance

    def predict(self, day: int) -> WeatherForecast:
        positions = self.solar_system.get_positions(day)
        p1, p2, p3 = positions[0], positions[1], positions[2]

        cross_planets = (p2.x - p1.x) * (p3.y - p1.y) - (p2.y - p1.y) * (p3.x - p1.x)
        if abs(cross_planets) <= self.collinear_tolerance:
            cross_sun = p1.cross_product(p2)
            if abs(cross_sun) <= self.collinear_tolerance:
                return WeatherForecast(day=day, weather=WeatherType.SEQUIA, perimeter=0.0)
            return WeatherForecast(day=day, weather=WeatherType.OPTIMO, perimeter=0.0)

        perimeter = p1.distance_to(p2) + p2.distance_to(p3) + p3.distance_to(p1)
        c1, c2, c3 = p1.cross_product(p2), p2.cross_product(p3), p3.cross_product(p1)

        tol = self.collinear_tolerance
        if (c1 >= -tol and c2 >= -tol and c3 >= -tol) or (c1 <= tol and c2 <= tol and c3 <= tol):
            return WeatherForecast(day=day, weather=WeatherType.LLUVIA, perimeter=perimeter)

        return WeatherForecast(day=day, weather=WeatherType.NORMAL, perimeter=0.0)`,

    batchJob: `# Batch Simulation Job in Python 3.9
from weather_system.domain.service import WeatherPredictor
from weather_system.domain.ports import WeatherRepositoryPort

class SimulationJob:
    def __init__(self, predictor: WeatherPredictor, repository: WeatherRepositoryPort):
        self.predictor = predictor
        self.repository = repository

    def run_10_year_simulation(self, total_days: int = 3650) -> None:
        forecasts = [self.predictor.predict(day) for day in range(total_days)]
        self.repository.save_all(forecasts)`,

    restController: `# REST API Controller in Python 3.9 (FastAPI)
from fastapi import APIRouter, Query
from weather_system.application.use_cases import GetWeatherUseCase, GetWeatherStatUseCase

router = APIRouter(prefix="/clima", tags=["Weather"])

@router.get("")
def get_weather(dia: int = Query(..., description="Day number")):
    return get_weather_use_case.execute(dia)

@router.get("/stat")
def get_weather_stats():
    return get_weather_stat_use_case.execute()`
  },

  typescript: {
    domainModel: `// Domain Models in TypeScript
export enum WeatherType {
  SEQUIA = "sequia",
  OPTIMO = "condiciones optimas de presion y temperatura",
  LLUVIA = "lluvia",
  NORMAL = "normal"
}

export class Position {
  constructor(public readonly x: number, public readonly y: number) {}

  distanceTo(other: Position): number {
    return Math.hypot(this.x - other.x, this.y - other.y);
  }

  crossProduct(other: Position): number {
    return this.x * other.y - this.y * other.x;
  }
}

export class Planet {
  constructor(
    public readonly name: string,
    public readonly distance: number,
    public readonly angularSpeedDeg: number
  ) {}

  getPosition(day: number): Position {
    const angleDeg = (this.angularSpeedDeg * day) % 360.0;
    const angleRad = (angleDeg * Math.PI) / 180.0;
    return new Position(
      this.distance * Math.cos(angleRad),
      this.distance * Math.sin(angleRad)
    );
  }
}

export interface WeatherForecast {
  day: number;
  weather: WeatherType;
  perimeter: number;
}`,

    domainService: `// Domain Service in TypeScript (WeatherPredictor)
import { Position, SolarSystem, WeatherForecast, WeatherType } from "./models";

export class WeatherPredictor {
  constructor(
    private readonly solarSystem: SolarSystem = new SolarSystem(),
    private readonly collinearTolerance: number = 1e-3
  ) {}

  predict(day: number): WeatherForecast {
    const [p1, p2, p3] = this.solarSystem.getPositions(day);

    const crossPlanets = (p2.x - p1.x) * (p3.y - p1.y) - (p2.y - p1.y) * (p3.x - p1.x);
    if (Math.abs(crossPlanets) <= this.collinearTolerance) {
      const crossSun = p1.crossProduct(p2);
      if (Math.abs(crossSun) <= this.collinearTolerance) {
        return { day, weather: WeatherType.SEQUIA, perimeter: 0 };
      }
      return { day, weather: WeatherType.OPTIMO, perimeter: 0 };
    }

    const perimeter = p1.distanceTo(p2) + p2.distanceTo(p3) + p3.distanceTo(p1);
    const c1 = p1.crossProduct(p2);
    const c2 = p2.crossProduct(p3);
    const c3 = p3.crossProduct(p1);

    const tol = this.collinearTolerance;
    const sunInside = (c1 >= -tol && c2 >= -tol && c3 >= -tol)
                   || (c1 <= tol && c2 <= tol && c3 <= tol);

    if (sunInside) {
      return { day, weather: WeatherType.LLUVIA, perimeter };
    }

    return { day, weather: WeatherType.NORMAL, perimeter: 0 };
  }
}`,

    batchJob: `// Batch Simulation Job in TypeScript
import { WeatherPredictor } from "../domain/WeatherPredictor";
import { WeatherRepositoryPort } from "../domain/WeatherRepositoryPort";

export class SimulationJob {
  constructor(
    private readonly predictor: WeatherPredictor,
    private readonly repository: WeatherRepositoryPort
  ) {}

  async run10YearSimulation(totalDays: number = 3650): Promise<void> {
    const forecasts = [];
    for (let day = 0; day < totalDays; day++) {
      forecasts.push(this.predictor.predict(day));
    }
    await this.repository.saveAll(forecasts);
  }
}`,

    restController: `// REST Controller in TypeScript (Express)
import { Router, Request, Response } from "express";
import { GetWeatherUseCase } from "../application/GetWeatherUseCase";
import { GetWeatherStatUseCase } from "../application/GetWeatherStatUseCase";

export const router = Router();

router.get("/clima", (req: Request, res: Response) => {
  const day = parseInt(req.query.dia as string, 10);
  const result = getWeatherUseCase.execute(day);
  res.json(result);
});

router.get("/clima/stat", (req: Request, res: Response) => {
  const stats = getWeatherStatUseCase.execute();
  res.json(stats);
});`
  }
};
