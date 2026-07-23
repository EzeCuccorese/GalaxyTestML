import { describe, it, expect } from 'vitest';
import { Position } from '../../src/domain/Position';

describe('Position', () => {
  it('should calculate distance to another position correctly', () => {
    const p1 = new Position(0, 0);
    const p2 = new Position(3, 4);

    expect(p1.distanceTo(p2)).toBeCloseTo(5);
    expect(p2.distanceTo(p1)).toBeCloseTo(5);
  });
});
