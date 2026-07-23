import { Planet } from './Planet';

import { Position } from './Position';
import { WeatherForecast } from './WeatherForecast';
import { WeatherType } from './WeatherType';

export class WeatherPredictor {
  constructor(
    public readonly ferengi: Planet = new Planet('Ferengi', 500, -1),
    public readonly betasoide: Planet = new Planet('Betasoide', 2000, -3),
    public readonly vulcano: Planet = new Planet('Vulcano', 1000, 5)
  ) {}

  public predictDay(day: number): WeatherForecast {
    const p1 = this.ferengi.getPosition(day);
    const p2 = this.betasoide.getPosition(day);
    const p3 = this.vulcano.getPosition(day);
    const sun = new Position(0, 0);

    const tolerance = 1.0;

    const cpPlanets = this.crossProduct(p1, p2, p3);
    const planetsCollinear = Math.abs(cpPlanets) < tolerance;

    if (planetsCollinear) {
      const cpSun = this.crossProduct(sun, p1, p2);
      const sunCollinear = Math.abs(cpSun) < tolerance;

      if (sunCollinear) {
        return new WeatherForecast(day, WeatherType.SEQUIA, 0, false);
      } else {
        return new WeatherForecast(day, WeatherType.CONDICIONES_OPTIMAS, 0, false);
      }
    }

    const cp1 = this.crossProduct(p1, p2, sun);
    const cp2 = this.crossProduct(p2, p3, sun);
    const cp3 = this.crossProduct(p3, p1, sun);

    const isSunInside =
      (cp1 > tolerance && cp2 > tolerance && cp3 > tolerance) ||
      (cp1 < -tolerance && cp2 < -tolerance && cp3 < -tolerance);

    if (isSunInside) {
      const perimeter = p1.distanceTo(p2) + p2.distanceTo(p3) + p3.distanceTo(p1);
      return new WeatherForecast(day, WeatherType.LLUVIA, perimeter, false);
    }

    return new WeatherForecast(day, WeatherType.NORMAL, 0, false);
  }

  public crossProduct(p1: Position, p2: Position, p3: Position): number {
    return (p2.x - p1.x) * (p3.y - p1.y) - (p2.y - p1.y) * (p3.x - p1.x);
  }
}
