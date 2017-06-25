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
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
            Double coordX = planet.getDistanceToSun() * Math.cos(Math.toRadians(planet.getActualPosition()))
                    + galaxy.getSun().getCoordinate().getLongitude();
            Double coordY = planet.getDistanceToSun() * Math.sin(Math.toRadians(planet.getActualPosition()))
                    + galaxy.getSun().getCoordinate().getLatitude();
            planet.setCoordinate(new Coordinate(coordX, coordY));
        });
        this.setWeather(galaxy);

        return galaxy;
    }

    @Override
    public Galaxy avanceOneYear(Long galaxyId) throws MissingPlanetsException {
        return this.daysToAdvance(galaxyId, 365);
    }

    /**
     * Sets the current atmosphere of galaxy and counts the periods that had the
     * galaxy
     *
     * @param galaxy The galaxy for calculate the weather conditions.
     */
    private void setWeather(Galaxy galaxy) {
        if (isPlanetsAlingWithSun(galaxy)) {
            galaxy.setActualWeather(Weather.DROUGHT);
            galaxy.setPeriodsOfDrought((galaxy.getPeriodsOfDrought() + 1));
        } else if (isPlanetsAling(galaxy)) {
            galaxy.setPeriodsOfOptimalConditions(galaxy.getPeriodsOfOptimalConditions() + 1);
            galaxy.setActualWeather(Weather.OPTIMAL_CONDITIONS);
        } else if (isSunIntoTheTriangle(galaxy)) {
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
     * @return true/false
     */
    private Boolean isMajorPerimetre(Galaxy galaxy) {
        // TODO Averiguar como sacar el triangulo de mayor perimetro.
        return false;
    }

    /**
     * Check if the sun is internal to the triangle formed by the planets.
     *
     * @param galaxy
     * @return true/false
     */
    private Boolean isSunIntoTheTriangle(Galaxy galaxy) {
        Coordinate planetA = galaxy.getPlanets().get(0).getCoordinate();
        Coordinate planetB = galaxy.getPlanets().get(1).getCoordinate();
        Coordinate planetC = galaxy.getPlanets().get(2).getCoordinate();
        Coordinate sun = galaxy.getSun().getCoordinate();

        // Calculate the orientation of the triangles
        // planetA-planetB-planetC
        Double orientacionTrianguloPlanets = orientacionTriangulo(planetA, planetB, planetC);

        // planetA-planetB-sun
        Double orientacionABSun = orientacionTriangulo(planetA, planetB, sun);

        // planetB-planetC-sun
        Double orientacionBCSun = orientacionTriangulo(planetB, planetC, sun);

        // planetC-planetA-sun
        Double orientacionCASun = orientacionTriangulo(planetC, planetA, sun);

        return (orientacionTrianguloPlanets < 0 && orientacionABSun < 0 && orientacionBCSun < 0 && orientacionCASun < 0) || (orientacionTrianguloPlanets >= 0 && orientacionABSun >= 0 && orientacionBCSun >= 0
                && orientacionCASun >= 0);
    }

    /**
     * Calculate the orientation (positive / negative) of the triangle.
     *
     * @param pointA
     * @param pointB
     * @param pointC
     * @return the orientation
     */
    private Double orientacionTriangulo(Coordinate pointA, Coordinate pointB, Coordinate pointC) {
        return (pointA.getLongitude() - pointC.getLongitude()) * (pointB.getLatitude() - pointC.getLatitude())
                - (pointA.getLatitude() - pointC.getLatitude()) * (pointB.getLongitude() - pointC.getLongitude());
    }

    /**
     * Check if the planets are aligned with the sun.
     *
     * @param galaxy
     * @return true/false
     */
    private Boolean isPlanetsAlingWithSun(Galaxy galaxy) {
        Double pendienteAlSun = galaxy.getSun().getCoordinate()
                .slopeBetweenPoints(galaxy.getPlanets().get(0).getCoordinate());

        return pendientreEntrePrimerosPlanets(galaxy).equals(pendienteAlSun) && isPlanetsAling(galaxy);

    }

    /**
     * Check if the three planets are aligned.s
     *
     * @param galaxy
     * @return true/false
     */
    private Boolean isPlanetsAling(Galaxy galaxy) {
        return galaxy.getPlanets().get(1).getCoordinate().slopeBetweenPoints(
                galaxy.getPlanets().get(2).getCoordinate()) == pendientreEntrePrimerosPlanets(galaxy);
    }

    /**
     * Calculate the slope between the first two planets.
     *
     * @param galaxy
     * @return
     */
    private Double pendientreEntrePrimerosPlanets(Galaxy galaxy) {
        return galaxy.getPlanets().get(0).getCoordinate()
                .slopeBetweenPoints(galaxy.getPlanets().get(1).getCoordinate());
    }

    @Override
    public List<Galaxy> findAll() {
        return (List<Galaxy>) galaxySystemRepository.findAll();
    }

}
