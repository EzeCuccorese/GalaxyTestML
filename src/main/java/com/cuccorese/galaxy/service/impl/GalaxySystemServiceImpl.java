package com.cuccorese.galaxy.service.impl;

import com.cuccorese.galaxy.exceptions.FullGalaxyException;
import com.cuccorese.galaxy.exceptions.MissingPlanetsException;
import com.cuccorese.galaxy.model.Coordinate;
import com.cuccorese.galaxy.model.Galaxy;
import com.cuccorese.galaxy.model.Planet;
import com.cuccorese.galaxy.model.Star;
import com.cuccorese.galaxy.model.Weather;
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
        galaxySystemRepository.save(galaxy);
        return galaxy;
    }

    /*
     * (non-Javadoc)
     *
     * @see com.cuccorese.galaxy.service.SistemaPlanetriosBO#agregarPlanet(com.cuccorese.sitemaSunar.
     * sistemaSunar.models.Galaxia, java.lang.String, java.lang.Double, java.lang.Double, java.lang.Boolean)
     */
    @Override
    public Galaxy addPlanetToGalaxy(Long galaxyId, String namePlanet, Double distanceToSun, Double angularVelocity,
            Boolean rotation) throws FullGalaxyException {
        Galaxy galaxy = galaxySystemRepository.findOne(galaxyId);
        if (galaxy.getPlanets().size() == 3) {
            throw new FullGalaxyException();
        }
        Double coordX = distanceToSun * Math.cos(0) + galaxy.getSun().getCoordinate().getLongitude();
        Double coordY = distanceToSun * Math.sin(0) + galaxy.getSun().getCoordinate().getLatitude();

        Coordinate coordinates = new Coordinate(coordX, coordY);

        Planet planet = new Planet(namePlanet, distanceToSun, coordinates, angularVelocity, rotation);
        galaxy.getPlanets().add(planet);

        if (galaxy.getPlanets().size() == 3) {
            this.setWeather(galaxy);
        }

        return galaxy;
    }

    /*
     * (non-Javadoc)
     *
     * @see com.cuccorese.galaxy.service.SistemaPlanetriosBO#avanzarDia(com.cuccorese.sitemaSunar. sistemaSunar.
     * models.Galaxia)
     */
    @Override
    public Galaxy daysToAdvance(Long galaxyId, Integer amountOfDays) throws MissingPlanetsException {
        Galaxy galaxy = galaxySystemRepository.findOne(galaxyId);
        if (galaxy.getPlanets().size() != 3) {
            throw new MissingPlanetsException();
        }
        galaxy.getPlanets().stream().map((planet) -> {
            planet.incrementPositionByDays(amountOfDays);

            return planet;
        }).forEachOrdered((planet) -> {
            Double coordX = planet.getDistanceToSun() * Math.cos(Math.toRadians(planet.getActualPosition())) +
                    galaxy.getSun().getCoordinate().getLongitude();
            Double coordY = planet.getDistanceToSun() * Math.sin(Math.toRadians(planet.getActualPosition())) +
                    galaxy.getSun().getCoordinate().getLatitude();
            planet.setCoordinate(new Coordinate(coordX, coordY));
        });
        this.setWeather(galaxy);

        return galaxy;
    }

    @Override
    public Galaxy avanceOneYear(Long galaxyId) throws MissingPlanetsException {
        return this.daysToAdvance(galaxyId, 365);
    }

    @Override
    public List<Galaxy> findAll() {
        return (List<Galaxy>) galaxySystemRepository.findAll();
    }

    /**
     * Sets the current atmosphere of galaxy and counts the periods that had the galaxy
     *
     * @param galaxy The galaxy for calculate the weather conditions.
     */
    private void setWeather(Galaxy galaxy) {
        final Coordinate coordinate1 = galaxy.getPlanets().get(0).getCoordinate();
        final Coordinate coordinate2 = galaxy.getPlanets().get(1).getCoordinate();
        final Coordinate coordinate3 = galaxy.getPlanets().get(2).getCoordinate();
        final Coordinate coordinateSun = galaxy.getSun().getCoordinate();

        //TODO: verificar que funcione cada cuenta matematica. 
        if (GeometryUtils.collinear(coordinate1, coordinate2, coordinate3) && GeometryUtils.collinear(coordinate1,
                coordinate2, coordinateSun)) {
            galaxy.setActualWeather(Weather.DROUGHT);
            galaxy.setPeriodsOfDrought((galaxy.getPeriodsOfDrought() + 1));
     
        } else if (GeometryUtils.collinear(coordinate1, coordinate2, coordinate3)) {
            galaxy.setPeriodsOfOptimalConditions(galaxy.getPeriodsOfOptimalConditions() + 1);
            galaxy.setActualWeather(Weather.OPTIMAL_CONDITIONS);

        } else if (GeometryUtils.isSunIntoTheTriangle(coordinate1, coordinate2, coordinate3, coordinateSun)) {

            Double perimeter = GeometryUtils.calculatePerimeter(coordinate1, coordinate2, coordinate3);

            galaxy.setPeriodsOfRain(galaxy.getPeriodsOfRain() + 1);

            if (isMajorPerimetre(galaxy)) {
                galaxy.setActualWeather(Weather.HEAVY_RAINS);
            } else {
                galaxy.setActualWeather(Weather.RAINS);
            }
        }
    }

    /**
     * Check if the triangle formed is the one with the highest perimeter.
     *
     * @param galaxy
     *
     * @return true/false
     */
    private Boolean isMajorPerimetre(Galaxy galaxy) {
        // TODO Averiguar como sacar el triangulo de mayor perimetro.
        return false;
    }

}
