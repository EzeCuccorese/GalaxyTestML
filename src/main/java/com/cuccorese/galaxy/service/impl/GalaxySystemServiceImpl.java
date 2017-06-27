package com.cuccorese.galaxy.service.impl;

import com.cuccorese.galaxy.exceptions.ApiException;
import com.cuccorese.galaxy.exceptions.DayMissingException;
import com.cuccorese.galaxy.exceptions.FullGalaxyException;
import com.cuccorese.galaxy.exceptions.GalaxyMissingException;
import com.cuccorese.galaxy.exceptions.MissingPlanetsException;
import com.cuccorese.galaxy.model.Coordinate;
import com.cuccorese.galaxy.model.Galaxy;
import com.cuccorese.galaxy.model.Planet;
import com.cuccorese.galaxy.model.Star;
import com.cuccorese.galaxy.model.Weather;
import com.cuccorese.galaxy.model.ForecastHistory;
import com.cuccorese.galaxy.repository.ForecastHistoryRepository;
import com.cuccorese.galaxy.repository.GalaxySystemRepository;
import com.cuccorese.galaxy.service.GalaxySystemService;
import com.cuccorese.galaxy.util.geometry.GeometryUtils;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementation for galaxys operation. CRUD and weather calculate.
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 */
@Service
public class GalaxySystemServiceImpl implements GalaxySystemService {

    @Autowired
    GalaxySystemRepository galaxySystemRepository;

    @Autowired
    ForecastHistoryRepository forecastRepository;

    /*
     * (non-Javadoc)
     *
     * @see com.cuccorese.galaxy.service.SistemaPlanetriosBO#crearGalaxia(java.lang.String, java.lang.String,
     * com.cuccorese.galaxy.model.Coordinate)
     */
    @Override
    public Galaxy createGalaxy(String nameGalaxy, String nameSun, Coordinate coordinatesSun) {
        Star sun = new Star(nameSun, coordinatesSun);
        Galaxy galaxy = new Galaxy(nameGalaxy, sun, new ArrayList<>());
        return galaxySystemRepository.save(galaxy);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.cuccorese.galaxy.service.SistemaPlanetriosBO#agregarPlanet(com.cuccorese.sitemaSunar.
     * sistemaSunar.models.Galaxia, java.lang.String, java.lang.Double, java.lang.Double, java.lang.Boolean)
     */
    @Override
    public Galaxy addPlanetToGalaxy(Long galaxyId, String namePlanet, Double distanceToSun, Double angularVelocity,
            Boolean rotation) throws ApiException {
        Galaxy galaxy = galaxyId.equals(-1L) ? this.findAll().get(0) : galaxySystemRepository.findOne(galaxyId);
        if (galaxy == null) {
            throw new GalaxyMissingException();
        }
        if (galaxy.getPlanets().size() == 3) {
            throw new FullGalaxyException();
        }
        Double coordX = distanceToSun * Math.cos(0) + galaxy.getSun().getCoordinate().getLongitude();

        Double coordY = distanceToSun * Math.sin(0) + galaxy.getSun().getCoordinate().getLatitude();

        Coordinate coordinates = new Coordinate(coordX, coordY);

        Planet planet = new Planet(namePlanet, distanceToSun, coordinates, angularVelocity, rotation);
        galaxy.getPlanets().add(planet);

        if (galaxy.getPlanets().size() == 3) {
            forecastRepository.save(this.setWeather(galaxy));
        }
        return galaxySystemRepository.save(galaxy);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.cuccorese.galaxy.service.SistemaPlanetriosBO#avanzarDia(com.cuccorese.sitemaSunar. sistemaSunar.
     * models.Galaxia)
     */
    @Override
    public ForecastHistory avanceOneDay(Long galaxyId) throws ApiException {
        Galaxy galaxy = galaxyId.equals(-1L) ? this.findAll().get(0) : galaxySystemRepository.findOne(galaxyId);
        if (galaxy == null) {
            throw new GalaxyMissingException();
        }

        galaxy.setActualDay(galaxy.getActualDay() + 1);

        if (galaxy.getPlanets().size() != 3) {
            throw new MissingPlanetsException();
        }

        galaxy.getPlanets().stream().
                map((planet) -> {
                    incrementADayInPlanet(planet);
                    return planet;
                }).
                forEachOrdered((planet) -> {
                    GeometryUtils.moveTheCirclePoint(planet.getCoordinate(), planet.getDistanceToSun(), planet.
                            getAnglePosition(), galaxy.getSun().getCoordinate());
                });

        return this.setWeather(galaxy);
    }

    @Override
    public List<Galaxy> findAll() {
        return (List<Galaxy>) galaxySystemRepository.findAll();
    }

    private void incrementADayInPlanet(Planet planet) {
        if (planet.getRotation()) {

            planet.setAnglePosition(planet.getAnglePosition() + planet.getAngularVelocity());

            while (planet.getAnglePosition() > 360) {
                planet.setAnglePosition(planet.getAnglePosition() - 360);
            }
        } else {
            planet.setAnglePosition(planet.getAnglePosition() - planet.getAngularVelocity());

            while (planet.getAnglePosition() < 0) {
                planet.setAnglePosition(planet.getAnglePosition() + 360);
            }
        }
    }

    /**
     * Sets the current atmosphere of galaxy and counts the periods that had the galaxy
     *
     * @param galaxy The galaxy for calculate the weather conditions.
     */
    private ForecastHistory setWeather(Galaxy galaxy) {
        final Coordinate coordinate1 = galaxy.getPlanets().get(0).getCoordinate();
        final Coordinate coordinate2 = galaxy.getPlanets().get(1).getCoordinate();
        final Coordinate coordinate3 = galaxy.getPlanets().get(2).getCoordinate();
        final Coordinate coordinateSun = galaxy.getSun().getCoordinate();

        Double perimeter = 0.0;
        if (GeometryUtils.threeCollinearPoints(coordinate1, coordinate2, coordinate3) && GeometryUtils.
                threeCollinearPoints(coordinate1,
                        coordinate2, coordinateSun)) {
            //Cuando los tres planetas estan alineados entre si y a su vez alineados con respecto al sol, 
            //el sistema solar experimenta un periodo de sequia.
            galaxy.setActualWeather(Weather.DROUGHT);
            galaxy.setPeriodsOfDrought((galaxy.getPeriodsOfDrought() + 1));

        } else if (GeometryUtils.threeCollinearPoints(coordinate1, coordinate2, coordinate3)) {
            //Las condiciones optimas de presion y temperatura se dan cuando los tres planetas estan
            //alineados entre si pero no estan alineados con el sol.
            galaxy.setPeriodsOfOptimalConditions(galaxy.getPeriodsOfOptimalConditions() + 1);
            galaxy.setActualWeather(Weather.OPTIMAL_CONDITIONS);

        } else if (GeometryUtils.isSunIntoTheTriangle(coordinate1, coordinate2, coordinate3, coordinateSun)) {
            //Cuando los tres planetas no estan alineados, forman entre si un triangulo. Es sabido que en el momento 
            //en el que el sol se encuentra dentro del triangulo, el sistema solar experimenta un periodo de lluvia, 
            //teniendo este, un pico de intensidad cuando el perimetro del triangulo esta en su maximo.

            perimeter = GeometryUtils.calculatePerimeter(coordinate1, coordinate2, coordinate3);

            galaxy.setPeriodsOfRain(galaxy.getPeriodsOfRain() + 1);

            if (isMajorPerimetre(galaxy, perimeter)) {
                galaxy.setActualWeather(Weather.HEAVY_RAINS);
            } else {
                galaxy.setActualWeather(Weather.RAINS);
            }
        }
        ForecastHistory forecastHistory = new ForecastHistory();
        forecastHistory.setDayNumber(galaxy.getActualDay());
        forecastHistory.setPerimetre(perimeter);
        forecastHistory.setWeather(galaxy.getActualWeather());
        forecastHistory.setGalaxy(galaxy);
        return forecastHistory;
    }

    /**
     * Check if the triangle formed is the one with the highest perimeter.
     *
     * @param galaxy
     *
     * @return true/false
     */
    private Boolean isMajorPerimetre(Galaxy galaxy, Double perimeter) {
        Boolean isMayor = Boolean.FALSE;

        for (ForecastHistory forecast : forecastRepository.findByGalaxyId(galaxy.getId())) {
            if (forecast.getPerimetre() != 0) {
                if (perimeter >= forecast.getPerimetre()) {
                    forecast.setWeather(perimeter.equals(forecast.getPerimetre()) ? forecast.getWeather() :
                            Weather.RAINS);
                    isMayor = Boolean.TRUE;
                    forecastRepository.save(forecast);
                }
                if (perimeter < forecast.getPerimetre()) {
                    isMayor = Boolean.FALSE;
                    break;
                }
            }
        }
        return isMayor;
    }

    @Override
    public ForecastHistory findForecastHistory(Integer day, Long galaxyId) throws ApiException {
        Galaxy galaxy = galaxyId.equals(-1L) ? this.findAll().get(0) : galaxySystemRepository.findOne(galaxyId);
        if (galaxy == null) {
            throw new GalaxyMissingException();
        }
        ForecastHistory forecastHistory =
                forecastRepository.findByGalaxyIdAndDayNumberEquals(galaxy.getId(), day);
        if (forecastHistory == null) {
            throw new DayMissingException();
        }
        return forecastHistory;
    }

}
