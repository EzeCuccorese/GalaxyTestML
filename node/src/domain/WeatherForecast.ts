import { WeatherType } from './WeatherType';

export class WeatherForecast {
  constructor(
    public readonly day: number,
    public weatherType: WeatherType,
    public readonly perimeter: number = 0,
    public isPeakRain: boolean = false
  ) {}
}
