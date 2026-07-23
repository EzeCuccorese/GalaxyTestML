import { WeatherForecast } from '../domain/WeatherForecast';
import { WeatherType } from '../domain/WeatherType';

export interface WeatherStats {
  totalDays: number;
  droughtDays: number;
  optimalDays: number;
  rainDays: number;
  normalDays: number;
  peakRainDays: number[];
  maxRainPerimeter: number;
}

export interface WeatherRepository {
  save(forecast: WeatherForecast): void;
  saveAll(forecasts: WeatherForecast[]): void;
  findByDay(day: number): WeatherForecast | undefined;
  getStats(): WeatherStats;
  clear(): void;
}
