import { describe, it, expect } from 'vitest';
import { SimulationJob } from '../../src/application/SimulationJob';
import { WeatherPredictor } from '../../src/domain/WeatherPredictor';
import { InMemoryWeatherRepository } from '../../src/application/InMemoryWeatherRepository';
import { Planet } from '../../src/domain/Planet';

describe('SimulationJob', () => {
  it('should run a 10-year simulation (3650 days) and populate stats', () => {
    const predictor = new WeatherPredictor();
    const repo = new InMemoryWeatherRepository();
    const job = new SimulationJob(predictor, repo);

    const stats = job.runSimulation(3650);

    expect(stats.totalDays).toBe(3650);
    expect(stats.rainDays).toBeGreaterThan(0);
    expect(stats.peakRainDays.length).toBeGreaterThan(0);
    expect(stats.maxRainPerimeter).toBeGreaterThan(0);
  });

  it('should handle simulation where no rain occurs', () => {
    // 3 static collinear planets
    const p1 = new Planet('P1', 500, 0);
    const p2 = new Planet('P2', 1000, 0);
    const p3 = new Planet('P3', 2000, 0);

    const predictor = new WeatherPredictor(p1, p2, p3);
    const repo = new InMemoryWeatherRepository();
    const job = new SimulationJob(predictor, repo);

    const stats = job.runSimulation(10);

    expect(stats.totalDays).toBe(10);
    expect(stats.rainDays).toBe(0);
    expect(stats.peakRainDays).toEqual([]);
    expect(stats.maxRainPerimeter).toBe(0);
  });
});
