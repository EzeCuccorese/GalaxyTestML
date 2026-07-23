import { WeatherForecast } from '../domain/WeatherForecast';
import { WeatherType } from '../domain/WeatherType';
import { WeatherRepository, WeatherStats } from './WeatherRepository';

export class InMemoryWeatherRepository implements WeatherRepository {
  private readonly storage = new Map<number, WeatherForecast>();

  public save(forecast: WeatherForecast): void {
    this.storage.set(forecast.day, forecast);
  }

  public saveAll(forecasts: WeatherForecast[]): void {
    for (const forecast of forecasts) {
      this.save(forecast);
    }
  }

  public findByDay(day: number): WeatherForecast | undefined {
    return this.storage.get(day);
  }

  public getStats(): WeatherStats {
    let droughtDays = 0;
    let optimalDays = 0;
    let rainDays = 0;
    let normalDays = 0;
    let maxRainPerimeter = 0;
    const peakRainDays: number[] = [];

    for (const forecast of this.storage.values()) {
      switch (forecast.weatherType) {
        case WeatherType.SEQUIA:
          droughtDays++;
          break;
        case WeatherType.CONDICIONES_OPTIMAS:
          optimalDays++;
          break;
        case WeatherType.LLUVIA:
          rainDays++;
          if (forecast.isPeakRain) {
            peakRainDays.push(forecast.day);
          }
          if (forecast.perimeter > maxRainPerimeter) {
            maxRainPerimeter = forecast.perimeter;
          }
          break;
        case WeatherType.NORMAL:
          normalDays++;
          break;
      }
    }

    return {
      totalDays: this.storage.size,
      droughtDays,
      optimalDays,
      rainDays,
      normalDays,
      peakRainDays,
      maxRainPerimeter,
    };
  }

  public clear(): void {
    this.storage.clear();
  }
}
