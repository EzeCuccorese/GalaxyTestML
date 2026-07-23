import { describe, it, expect } from 'vitest';
import request from 'supertest';
import { createApp } from '../../../src/infrastructure/api/app';

describe('API Routes', () => {
  const app = createApp();

  describe('GET /clima', () => {
    it('should return weather forecast for a valid day (e.g. 566)', async () => {
      const response = await request(app).get('/clima?dia=566');

      expect(response.status).toBe(200);
      expect(response.body).toHaveProperty('dia', 566);
      expect(response.body).toHaveProperty('clima');
      expect(typeof response.body.clima).toBe('string');
    });

    it('should return SEQUIA for day 0', async () => {
      const response = await request(app).get('/clima?dia=0');

      expect(response.status).toBe(200);
      expect(response.body).toEqual({
        dia: 0,
        clima: 'sequia',
      });
    });

    it('should calculate forecast dynamically if day is beyond pre-simulated range', async () => {
      const response = await request(app).get('/clima?dia=5000');

      expect(response.status).toBe(200);
      expect(response.body).toHaveProperty('dia', 5000);
      expect(response.body).toHaveProperty('clima');
    });

    it('should return 400 for missing dia parameter', async () => {
      const response = await request(app).get('/clima');

      expect(response.status).toBe(400);
      expect(response.body).toHaveProperty('error', 'Parametros invalidos');
      expect(response.body.details).toBeDefined();
    });

    it('should return 400 for non-numeric dia parameter', async () => {
      const response = await request(app).get('/clima?dia=invalid');

      expect(response.status).toBe(400);
      expect(response.body).toHaveProperty('error', 'Parametros invalidos');
    });

    it('should return 400 for negative dia parameter', async () => {
      const response = await request(app).get('/clima?dia=-10');

      expect(response.status).toBe(400);
      expect(response.body).toHaveProperty('error', 'Parametros invalidos');
    });

    it('should return 400 for float dia parameter', async () => {
      const response = await request(app).get('/clima?dia=5.5');

      expect(response.status).toBe(400);
      expect(response.body).toHaveProperty('error', 'Parametros invalidos');
    });
  });

  describe('GET /clima/stat', () => {
    it('should return 10-year simulation summary statistics', async () => {
      const response = await request(app).get('/clima/stat');

      expect(response.status).toBe(200);
      expect(response.body).toMatchObject({
        totalDays: 3650,
      });
      expect(response.body.droughtDays).toBeGreaterThanOrEqual(0);
      expect(response.body.optimalDays).toBeGreaterThanOrEqual(0);
      expect(response.body.rainDays).toBeGreaterThanOrEqual(0);
      expect(response.body.normalDays).toBeGreaterThanOrEqual(0);
      expect(Array.isArray(response.body.peakRainDays)).toBe(true);
      expect(typeof response.body.maxRainPerimeter).toBe('number');
    });
  });
});
