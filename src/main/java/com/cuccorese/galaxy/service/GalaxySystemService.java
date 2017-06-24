package com.cuccorese.galaxy.service;

import com.cuccorese.galaxy.exceptions.FullGalaxyException;
import com.cuccorese.galaxy.exceptions.MissingPlanetsException;
import com.cuccorese.galaxy.model.Galaxy;
import com.cuccorese.galaxy.model.Coordinate;

public interface GalaxySystemService {

	/**
	 * Crea una nueva galaxy con su sun y el punto de coordinates de donde se encuentra el sun en el palno.
	 * 
	 * @param NameGalaxia
	 *            Name of galaxy.
	 * @param NameSun
	 *            Name del sun.
	 * @param coordinatesSun
	 *            coordinates del sun.
	 * @return devuelve una nueva galaxy.
	 */
	Galaxy crearGalaxia(String NameGalaxia, String NameSun, Coordinate coordinatesSun);

	/**
	 * Agrega un planet a la galaxy.
	 * 
	 * @param galaxy
	 *            la galaxy.
	 * @param NamePlanet
	 *            Name del planet.
	 * @param distanceToSun
	 *            la distancia al sun.
	 * @param angularVelocity
	 *            su movimiento circular uniforme.
	 * @param rotation
	 *            el sentido del giro. True: horario, False: anti-horario.
	 * @return la galaxy con el nuevo planet.
	 * @throws FullGalaxyException
	 *             si la galaxy tiene 3 planets arroja un error de que la galaxy esta llena.
	 */
	Galaxy agregarPlanet(Galaxy galaxy, String NamePlanet, Double distanceToSun, Double angularVelocity,
			Boolean rotation) throws FullGalaxyException;

	/**
	 * Avanza un dia en la galaxy. Actualiza el clima of galaxy.
	 * 
	 * @param galaxy
	 *            la galaxy que quiere avanzar un dia.
	 * @param cantidadDias
	 *            cantidad de dias que se quier avanzar los planets.
	 * @return la galaxy con el nuevo planet.
	 * @throws MissingPlanetsException
	 *             Si los planets son menores a 3, no se puede avanzar el día, ya que se necesitan 3 para establecer
	 *             las condiciones meteorologicas
	 */
	Galaxy avanzarXDias(Galaxy galaxy, Integer cantidadDias) throws MissingPlanetsException;

}