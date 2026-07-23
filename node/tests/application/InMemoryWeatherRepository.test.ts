import { describe, it, expect, beforeEach } from 'vitest';
import { InMemoryWeatherRepository } from '../../src/application/InMemoryWeatherRepository';
import { WeatherForecast } from '../../src/domain/WeatherForecast';
import { WeatherType } from '../../src/domain/WeatherType';

describe('InMemoryWeatherRepository', () => {
  let repo: InMemoryWeatherRepository;

  beforeEach(() => {
    repo = new InMemoryWeatherRepository();
  });

  it('should save and find forecast by day', () => {
    const forecast = new WeatherForecast(5, WeatherType.LLUVIA, 3500, true);
    repo.save(forecast);

    expect(repo.findByDay(5)).toEqual(forecast);
    expect(repo.findByDay(99)).toBeUndefined();
  });

  it('should save multiple forecasts with saveAll', () => {
    const f1 = new WeatherForecast(1, WeatherType.SEQUIA);
    const f2 = new WeatherForecast(2, WeatherType.CONDICIONES_OPTIMAS);
    repo.saveAll([f1, f2]);

    expect(repo.findByDay(1)).toEqual(f1);
    expect(repo.findByDay(2)).toEqual(f2);
  });

  it('should calculate stats correctly for all weather types and peak rain', () => {
    repo.saveAll([
      new WeatherForecast(0, WeatherType.SEQUIA),
      new WeatherForecast(1, WeatherType.CONDICIONES_OPTIMAS),
      new WeatherForecast(2, WeatherType.LLUVIA, 5000, true),
      new WeatherForecast(3, WeatherType.LLUVIA, 3000, false),
      new WeatherForecast(4, WeatherType.NORMAL),
    ]);

    const stats = repo.getStats();
    expect(stats.totalDays).toBe(5);
    expect(stats.droughtDays).toBe(1);
    expect(stats.optimalDays).toBe(1);
    expect(stats.rainDays).toBe(2);
    expect(stats.normalDays).toBe(1);
    expect(stats.peakRainDays).toEqual([2]);
    expect(stats.maxRainPerimeter).toBe(5000);
  });

  it('should clear repository storage', () => {
    repo.save(new WeatherForecast(1, WeatherType.SEQUIA));
    expect(repo.findByDay(1)).toBeDefined();

    repo.clear();
    expect(repo.findByDay(1)).toBeUndefined();
    expect(repo.getStats().totalDays).toBe(0);
  });
});
