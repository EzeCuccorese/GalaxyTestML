import express, { Request, Response } from 'express';
import { climaQuerySchema } from './schemas';
import { WeatherPredictor } from '../../domain/WeatherPredictor';
import { InMemoryWeatherRepository } from '../../application/InMemoryWeatherRepository';
import { SimulationJob } from '../../application/SimulationJob';

export function createApp(
  repository = new InMemoryWeatherRepository(),
  predictor = new WeatherPredictor()
) {
  const app = express();
  app.use(express.json());

  app.use((_req, res, next) => {
    res.header('Access-Control-Allow-Origin', '*');
    res.header('Access-Control-Allow-Headers', '*');
    next();
  });

  // Run simulation on initialization if repository is empty
  const job = new SimulationJob(predictor, repository);
  job.runSimulation(3650);

  app.get('/clima', (req: Request, res: Response) => {
    const parseResult = climaQuerySchema.safeParse(req.query);

    if (!parseResult.success) {
      return res.status(400).json({
        error: 'Parametros invalidos',
        details: parseResult.error.errors.map((e) => e.message),
      });
    }

    const { dia } = parseResult.data;
    let forecast = repository.findByDay(dia);

    if (!forecast) {
      forecast = predictor.predictDay(dia);
    }

    return res.json({
      dia: forecast.day,
      clima: forecast.weatherType,
    });
  });

  app.get('/clima/stat', (_req: Request, res: Response) => {
    const stats = repository.getStats();
    return res.json({
      totalDays: stats.totalDays,
      droughtDays: stats.droughtDays,
      optimalDays: stats.optimalDays,
      rainDays: stats.rainDays,
      normalDays: stats.normalDays,
      peakRainDays: stats.peakRainDays,
      maxRainPerimeter: stats.maxRainPerimeter,
    });
  });

  return app;
}
