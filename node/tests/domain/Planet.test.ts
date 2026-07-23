import { describe, it, expect } from 'vitest';
import { Planet } from '../../src/domain/Planet';

describe('Planet', () => {
  it('should compute initial position at day 0 correctly', () => {
    const ferengi = new Planet('Ferengi', 500, -1);
    const pos = ferengi.getPosition(0);

    expect(pos.x).toBeCloseTo(500);
    expect(pos.y).toBeCloseTo(0);
  });

  it('should compute position after 90 degrees movement', () => {
    const planet = new Planet('Test', 100, 90);
    const pos = planet.getPosition(1);

    expect(pos.x).toBeCloseTo(0);
    expect(pos.y).toBeCloseTo(100);
  });

  it('should respect custom initial angle', () => {
    const planet = new Planet('Test', 100, 0, 180);
    const pos = planet.getPosition(0);

    expect(pos.x).toBeCloseTo(-100);
    expect(pos.y).toBeCloseTo(0);
  });
});
