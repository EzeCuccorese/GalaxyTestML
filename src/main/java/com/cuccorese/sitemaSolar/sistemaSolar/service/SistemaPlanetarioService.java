package com.cuccorese.sitemaSolar.sistemaSolar.service;

import com.cuccorese.sitemaSolar.sistemaSolar.exceptions.FaltanPlanetasException;
import com.cuccorese.sitemaSolar.sistemaSolar.exceptions.GalaxiaLlenaException;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Galaxia;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Punto;

public interface SistemaPlanetarioService {

	/**
	 * Crea una nueva galaxia con su sol y el punto de coordenadas de donde se encuentra el sol en el palno.
	 * 
	 * @param nombreGalaxia
	 *            nombre de la galaxia.
	 * @param nombreSol
	 *            nombre del sol.
	 * @param coordenadasSol
	 *            coordenadas del sol.
	 * @return devuelve una nueva galaxia.
	 */
	Galaxia crearGalaxia(String nombreGalaxia, String nombreSol, Punto coordenadasSol);

	/**
	 * Agrega un planeta a la galaxia.
	 * 
	 * @param galaxia
	 *            la galaxia.
	 * @param nombrePlaneta
	 *            nombre del planeta.
	 * @param distanciaAlSol
	 *            la distancia al sol.
	 * @param velocidadAngular
	 *            su movimiento circular uniforme.
	 * @param sentidoGiro
	 *            el sentido del giro. True: horario, False: anti-horario.
	 * @return la galaxia con el nuevo planeta.
	 * @throws GalaxiaLlenaException
	 *             si la galaxia tiene 3 planetas arroja un error de que la galaxia esta llena.
	 */
	Galaxia agregarPlaneta(Galaxia galaxia, String nombrePlaneta, Double distanciaAlSol, Double velocidadAngular,
			Boolean sentidoGiro) throws GalaxiaLlenaException;

	/**
	 * Avanza un dia en la galaxia. Actualiza el clima de la galaxia.
	 * 
	 * @param galaxia
	 *            la galaxia que quiere avanzar un dia.
	 * @param cantidadDias
	 *            cantidad de dias que se quier avanzar los planetas.
	 * @return la galaxia con el nuevo planeta.
	 * @throws FaltanPlanetasException
	 *             Si los planetas son menores a 3, no se puede avanzar el día, ya que se necesitan 3 para establecer
	 *             las condiciones meteorologicas
	 */
	Galaxia avanzarXDias(Galaxia galaxia, Integer cantidadDias) throws FaltanPlanetasException;

}