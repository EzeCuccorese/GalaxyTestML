package com.weather.solar.domain.service;

import com.weather.solar.domain.model.Planet;
import com.weather.solar.domain.model.Position;
import com.weather.solar.domain.model.WeatherForecast;
import com.weather.solar.domain.model.WeatherType;
import org.springframework.stereotype.Service;

@Service
public class WeatherPredictor {

    private static final double EPSILON = 1e-3;
    private static final Position SUN = new Position(0.0, 0.0);

    private final Planet ferengi;
    private final Planet betasoide;
    private final Planet vulcano;

    public WeatherPredictor() {
        this.ferengi = new Planet("Ferengi", 500.0, 1.0, true);
        this.betasoide = new Planet("Betasoide", 2000.0, 3.0, true);
        this.vulcano = new Planet("Vulcano", 1000.0, 5.0, false);
    }

    public WeatherPredictor(final Planet ferengi, final Planet betasoide, final Planet vulcano) {
        this.ferengi = ferengi;
        this.betasoide = betasoide;
        this.vulcano = vulcano;
    }

    public WeatherForecast predictWeather(final int day) {
        final Position fPos = ferengi.getPositionAtDay(day);
        final Position bPos = betasoide.getPositionAtDay(day);
        final Position vPos = vulcano.getPositionAtDay(day);

        final boolean fbSunCollinear = Position.areCollinear(fPos, bPos, SUN, EPSILON);
        final boolean fvSunCollinear = Position.areCollinear(fPos, vPos, SUN, EPSILON);

        if (fbSunCollinear && fvSunCollinear) {
            return new WeatherForecast(day, WeatherType.SEQUIA, 0.0);
        }

        final boolean planetsCollinear = Position.areCollinear(fPos, bPos, vPos, EPSILON);
        if (planetsCollinear) {
            return new WeatherForecast(day, WeatherType.OPTIMO, 0.0);
        }

        final boolean sunInside = Position.isPointInsideTriangle(SUN, fPos, bPos, vPos, EPSILON);
        if (sunInside) {
            final double perimeter = Position.trianglePerimeter(fPos, bPos, vPos);
            return new WeatherForecast(day, WeatherType.LLUVIA, perimeter);
        }

        return new WeatherForecast(day, WeatherType.NORMAL, 0.0);
    }
}
