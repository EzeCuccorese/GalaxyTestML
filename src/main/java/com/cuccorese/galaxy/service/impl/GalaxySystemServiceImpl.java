package com.cuccorese.galaxy.service.impl;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cuccorese.galaxy.exceptions.FullGalaxyException;
import com.cuccorese.galaxy.exceptions.MissingPlanetsException;
import com.cuccorese.galaxy.model.Coordinate;
import com.cuccorese.galaxy.model.Galaxy;
import com.cuccorese.galaxy.model.Planet;
import com.cuccorese.galaxy.model.Star;
import com.cuccorese.galaxy.model.Weather;
import com.cuccorese.galaxy.repository.GalaxySystemRepository;
import com.cuccorese.galaxy.service.GalaxySystemService;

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
	public Galaxy crearGalaxia(String NameGalaxia, String NameSun, Coordinate coordinatesSun) {
		Star sun = new Star(NameSun, coordinatesSun);
		Galaxy galaxy = new Galaxy(NameGalaxia, sun, new ArrayList<Planet>());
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
	public Galaxy agregarPlanet(Galaxy galaxy, String NamePlanet, Double distanceToSun, Double angularVelocity,
			Boolean rotation) throws FullGalaxyException {
		if (galaxy.getPlanets().size() == 3) {
			throw new FullGalaxyException();
		}
		Double coordX = distanceToSun * Math.cos(0) + galaxy.getSun().getCoordinate().getX();
		Double coordY = distanceToSun * Math.sin(0) + galaxy.getSun().getCoordinate().getY();

		Coordinate coordinates = new Coordinate(coordX, coordY);

		Planet planet = new Planet(NamePlanet, distanceToSun, coordinates, angularVelocity, rotation);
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
	public Galaxy avanzarXDias(Galaxy galaxy, Integer cantidadDias) throws MissingPlanetsException {
		if (galaxy.getPlanets().size() != 3) {
			throw new MissingPlanetsException();
		}
		for (Planet planet : galaxy.getPlanets()) {
			planet.incrementPositionByDays(cantidadDias);
			Double coordX = planet.getDistanceToSun() * Math.cos(Math.toRadians(planet.getActualPosition()))
					+ galaxy.getSun().getCoordinate().getX();
			Double coordY = planet.getDistanceToSun() * Math.sin(Math.toRadians(planet.getActualPosition()))
					+ galaxy.getSun().getCoordinate().getY();
			planet.setCoordinate(new Coordinate(coordX, coordY));
		}
		this.setWeather(galaxy);

		return galaxy;
	}

	public Galaxy avanzarAnio(Galaxy galaxy) throws MissingPlanetsException {
		this.avanzarXDias(galaxy, 365);
		return galaxy;
	}

	/**
	 * Establece el clima actual of galaxy y cuenta los periodos que tuvo la galaxy
	 * 
	 * @param galaxy
	 *            la galaxy para actualizar su clima.
	 */
	private void setWeather(Galaxy galaxy) {
		if (planetsAlineadosConElSun(galaxy)) {
			galaxy.setActualWeather(Weather.DROUGHT);
			galaxy.setPeriodsOfDrought((galaxy.getPeriodsOfDrought() + 1));
		} else if (planetsAlineados(galaxy)) {
			galaxy.setPeriodsOfOptimalConditions(galaxy.getPeriodsOfOptimalConditions() + 1);
			galaxy.setActualWeather(Weather.OPTIMAL_CONDITIONS);
		} else if (sunInternoTriangulo(galaxy)) {
			galaxy.setPeriodsOfRain(galaxy.getPeriodsOfRain() + 1);
			if (mayorPerimetro(galaxy)) {
				galaxy.setActualWeather(Weather.HEAVY_RAINS);
			} else {
				galaxy.setActualWeather(Weather.RAINS);
			}
		}
	}

	/**
	 * Verifica si el triangulo formado es el de mayor perimetro.
	 * 
	 * @param galaxy
	 *            la galaxy.
	 * @return true/false
	 */
	private Boolean mayorPerimetro(Galaxy galaxy) {
		// TODO Averiguar como sacar el triangulo de mayor perimetro.
		return false;
	}

	/**
	 * Verifica si el sun se encuentra interno al trianglo formado por los planets.
	 * 
	 * @param galaxy
	 *            galaxy para verificar.
	 * @return true/false
	 */
	private Boolean sunInternoTriangulo(Galaxy galaxy) {
		Coordinate planetA = galaxy.getPlanets().get(0).getCoordinate();
		Coordinate planetB = galaxy.getPlanets().get(1).getCoordinate();
		Coordinate planetC = galaxy.getPlanets().get(2).getCoordinate();
		Coordinate sun = galaxy.getSun().getCoordinate();

		// Calculo la orientacion del triangulos

		// planetA-planetB-planetC
		Double orientacionTrianguloPlanets = orientacionTriangulo(planetA, planetB, planetC);

		// planetA-planetB-sun
		Double orientacionABSun = orientacionTriangulo(planetA, planetB, sun);

		// planetB-planetC-sun
		Double orientacionBCSun = orientacionTriangulo(planetB, planetC, sun);

		// planetC-planetA-sun
		Double orientacionCASun = orientacionTriangulo(planetC, planetA, sun);

		if (orientacionTrianguloPlanets >= 0 && orientacionABSun >= 0 && orientacionBCSun >= 0
				&& orientacionCASun >= 0) {
			return true;
		}
		if (orientacionTrianguloPlanets < 0 && orientacionABSun < 0 && orientacionBCSun < 0 && orientacionCASun < 0) {
			return true;
		}
		return false;
	}

	/**
	 * Calcula la orientacion (positiva/negativa) del triangulo.
	 * 
	 * @param puntoA
	 * @param puntoB
	 * @param puntoC
	 * @return la orientacion.
	 */
	private Double orientacionTriangulo(Coordinate puntoA, Coordinate puntoB, Coordinate puntoC) {
		return (puntoA.getX() - puntoC.getX()) * (puntoB.getY() - puntoC.getY())
				- (puntoA.getY() - puntoC.getY()) * (puntoB.getX() - puntoC.getX());
	}

	/**
	 * Verifica si los planets estan alineados con el sun.
	 * 
	 * @param galaxy
	 *            la galaxy.
	 * @return true/false
	 */
	private Boolean planetsAlineadosConElSun(Galaxy galaxy) {
		Double pendienteAlSun = galaxy.getSun().getCoordinate()
				.slopeBetweenPoints(galaxy.getPlanets().get(0).getCoordinate());

		return pendientreEntrePrimerosPlanets(galaxy) == pendienteAlSun && planetsAlineados(galaxy);

	}

	/**
	 * Verifica si los 3 planets estan alineados.
	 * 
	 * @param galaxy
	 *            la galaxy.
	 * @return true/false
	 */
	private Boolean planetsAlineados(Galaxy galaxy) {
		return galaxy.getPlanets().get(1).getCoordinate().slopeBetweenPoints(
				galaxy.getPlanets().get(2).getCoordinate()) == pendientreEntrePrimerosPlanets(galaxy);
	}

	/**
	 * Calcula la pendiente entre los 2 primeros planets.
	 * 
	 * @param galaxy
	 * @return
	 */
	private Double pendientreEntrePrimerosPlanets(Galaxy galaxy) {
		return galaxy.getPlanets().get(0).getCoordinate()
				.slopeBetweenPoints(galaxy.getPlanets().get(1).getCoordinate());
	}

}
