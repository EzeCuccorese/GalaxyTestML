import { WeatherPredictor } from '../domain/WeatherPredictor';
import { WeatherType } from '../domain/WeatherType';
import { WeatherForecast } from '../domain/WeatherForecast';
import { WeatherRepository, WeatherStats } from './WeatherRepository';

export class SimulationJob {
  constructor(
    private readonly predictor: WeatherPredictor,
    private readonly repository: WeatherRepository
  ) {}

  public runSimulation(days: number = 3650): WeatherStats {
    this.repository.clear();
    const forecasts: WeatherForecast[] = [];
    let maxPerimeter = 0;

    for (let day = 0; day < days; day++) {
      const forecast = this.predictor.predictDay(day);
      forecasts.push(forecast);

      if (forecast.weatherType === WeatherType.LLUVIA && forecast.perimeter > maxPerimeter) {
        maxPerimeter = forecast.perimeter;
      }
    }

    if (maxPerimeter > 0) {
      for (const forecast of forecasts) {
        if (
          forecast.weatherType === WeatherType.LLUVIA &&
          Math.abs(forecast.perimeter - maxPerimeter) < 1e-4
        ) {
          forecast.isPeakRain = true;
        }
      }
    }

    this.repository.saveAll(forecasts);
    return this.repository.getStats();
  }
}
