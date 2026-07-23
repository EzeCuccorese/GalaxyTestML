import { Position } from './Position';

export class Planet {
  constructor(
    public readonly name: string,
    public readonly distance: number,
    public readonly angularSpeed: number, // degrees / day (positive = counterclockwise, negative = clockwise)
    public readonly initialAngleDeg: number = 0
  ) {}

  public getPosition(day: number): Position {
    const angleDeg = this.initialAngleDeg + this.angularSpeed * day;
    const angleRad = (angleDeg * Math.PI) / 180;
    const x = this.distance * Math.cos(angleRad);
    const y = this.distance * Math.sin(angleRad);
    return new Position(x, y);
  }
}
