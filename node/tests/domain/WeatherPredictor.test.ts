import { describe, it, expect } from 'vitest';
import { WeatherPredictor } from '../../src/domain/WeatherPredictor';
import { Planet } from '../../src/domain/Planet';
import { WeatherType } from '../../src/domain/WeatherType';

describe('WeatherPredictor', () => {
  it('should detect SEQUIA when planets and Sun are collinear (Day 0)', () => {
    const predictor = new WeatherPredictor();
    const forecast = predictor.predictDay(0);

    expect(forecast.weatherType).toBe(WeatherType.SEQUIA);
    expect(forecast.perimeter).toBe(0);
    expect(forecast.isPeakRain).toBe(false);
  });

  it('should detect CONDICIONES_OPTIMAS when planets are collinear with each other but not with Sun', () => {
    // Planets on line x = 1000
    const p1 = new Planet('P1', 1000, 0, 0); // (1000, 0)
    const p2 = new Planet('P2', Math.hypot(1000, 500), 0, (Math.atan2(500, 1000) * 180) / Math.PI); // (1000, 500)
    const p3 = new Planet('P3', Math.hypot(1000, -500), 0, (Math.atan2(-500, 1000) * 180) / Math.PI); // (1000, -500)

    const predictor = new WeatherPredictor(p1, p2, p3);
    const forecast = predictor.predictDay(0);

    expect(forecast.weatherType).toBe(WeatherType.CONDICIONES_OPTIMAS);
    expect(forecast.perimeter).toBe(0);
  });

  it('should detect LLUVIA when Sun is inside triangle (counter-clockwise orientation)', () => {
    const p1 = new Planet('P1', 1000, 0, 0); // (1000, 0)
    const p2 = new Planet('P2', 1000, 0, 120); // (-500, 866.02)
    const p3 = new Planet('P3', 1000, 0, 240); // (-500, -866.02)

    const predictor = new WeatherPredictor(p1, p2, p3);
    const forecast = predictor.predictDay(0);

    expect(forecast.weatherType).toBe(WeatherType.LLUVIA);
    expect(forecast.perimeter).toBeGreaterThan(0);
  });

  it('should detect LLUVIA when Sun is inside triangle (clockwise orientation)', () => {
    const p1 = new Planet('P1', 1000, 0, 0); // (1000, 0)
    const p2 = new Planet('P2', 1000, 0, 240); // (-500, -866.02)
    const p3 = new Planet('P3', 1000, 0, 120); // (-500, 866.02)

    const predictor = new WeatherPredictor(p1, p2, p3);
    const forecast = predictor.predictDay(0);

    expect(forecast.weatherType).toBe(WeatherType.LLUVIA);
    expect(forecast.perimeter).toBeGreaterThan(0);
  });

  it('should detect NORMAL when Sun is outside triangle', () => {
    const p1 = new Planet('P1', 1000, 0, 45);
    const p2 = new Planet('P2', 2000, 0, 50);
    const p3 = new Planet('P3', 1500, 0, 60);

    const predictor = new WeatherPredictor(p1, p2, p3);
    const forecast = predictor.predictDay(0);

    expect(forecast.weatherType).toBe(WeatherType.NORMAL);
    expect(forecast.perimeter).toBe(0);
  });
});
