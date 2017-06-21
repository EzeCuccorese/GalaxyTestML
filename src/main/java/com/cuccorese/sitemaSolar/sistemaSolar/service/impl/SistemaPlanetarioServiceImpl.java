package com.cuccorese.sitemaSolar.sistemaSolar.service.impl;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cuccorese.sitemaSolar.sistemaSolar.exceptions.FaltanPlanetasException;
import com.cuccorese.sitemaSolar.sistemaSolar.exceptions.GalaxiaLlenaException;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Astro;
import com.cuccorese.sitemaSolar.sistemaSolar.models.ClimaEnum;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Galaxia;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Planeta;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Punto;
import com.cuccorese.sitemaSolar.sistemaSolar.repository.SistemaPlanetarioRepository;
import com.cuccorese.sitemaSolar.sistemaSolar.service.SistemaPlanetarioService;

@Service
public class SistemaPlanetarioServiceImpl implements SistemaPlanetarioService {

	@Autowired
	SistemaPlanetarioRepository sistemaPlanetarioRepository;

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.cuccorese.sitemaSolar.sistemaSolar.service.SistemaPlanetariosBO#crearGalaxia(java.lang.String,
	 * java.lang.String, com.cuccorese.sitemaSolar.sistemaSolar.models.Punto)
	 */
	@Override
	public Galaxia crearGalaxia(String nombreGalaxia, String nombreSol, Punto coordenadasSol) {
		Astro sol = new Astro(nombreSol, coordenadasSol);
		Galaxia galaxia = new Galaxia(nombreGalaxia, sol, new ArrayList<Planeta>());
		return galaxia;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * com.cuccorese.sitemaSolar.sistemaSolar.service.SistemaPlanetariosBO#agregarPlaneta(com.cuccorese.sitemaSolar.
	 * sistemaSolar.models.Galaxia, java.lang.String, java.lang.Double, java.lang.Double, java.lang.Boolean)
	 */
	@Override
	public Galaxia agregarPlaneta(Galaxia galaxia, String nombrePlaneta, Double distanciaAlSol, Double velocidadAngular,
			Boolean sentidoGiro) throws GalaxiaLlenaException {
		if (galaxia.getPlanetas().size() == 3) {
			throw new GalaxiaLlenaException();
		}
		Double coordX = distanciaAlSol * Math.cos(0) + galaxia.getSol().getCoordenadas().getX();
		Double coordY = distanciaAlSol * Math.sin(0) + galaxia.getSol().getCoordenadas().getY();

		Punto coordenadas = new Punto(coordX, coordY);

		Planeta planeta = new Planeta(nombrePlaneta, distanciaAlSol, coordenadas, velocidadAngular, sentidoGiro);
		galaxia.getPlanetas().add(planeta);

		if (galaxia.getPlanetas().size() == 3) {
			this.establecerClima(galaxia);
		}

		return galaxia;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.cuccorese.sitemaSolar.sistemaSolar.service.SistemaPlanetariosBO#avanzarDia(com.cuccorese.sitemaSolar.
	 * sistemaSolar. models.Galaxia)
	 */
	@Override
	public Galaxia avanzarXDias(Galaxia galaxia, Integer cantidadDias) throws FaltanPlanetasException {
		if (galaxia.getPlanetas().size() != 3) {
			throw new FaltanPlanetasException();
		}
		for (Planeta planeta : galaxia.getPlanetas()) {
			planeta.incrementarGradosPosicion(cantidadDias);
			Double coordX = planeta.getDistanciAlSol() * Math.cos(Math.toRadians(planeta.getPosicionActual()))
					+ galaxia.getSol().getCoordenadas().getX();
			Double coordY = planeta.getDistanciAlSol() * Math.sin(Math.toRadians(planeta.getPosicionActual()))
					+ galaxia.getSol().getCoordenadas().getY();
			planeta.setCoordenadas(new Punto(coordX, coordY));
		}
		this.establecerClima(galaxia);

		return galaxia;
	}

	public Galaxia avanzarAnio(Galaxia galaxia) throws FaltanPlanetasException {
		this.avanzarXDias(galaxia, 365);
		return galaxia;
	}

	/**
	 * Establece el clima actual de la galaxia y cuenta los periodos que tuvo la galaxia
	 * 
	 * @param galaxia
	 *            la galaxia para actualizar su clima.
	 */
	private void establecerClima(Galaxia galaxia) {
		if (planetasAlineadosConElSol(galaxia)) {
			galaxia.setClimaActual(ClimaEnum.SEQUIA);
			galaxia.setPeriodosSequia(galaxia.getPeriodosSequia() + 1);
		} else if (planetasAlineados(galaxia)) {
			galaxia.setPeriodosSequia(galaxia.getPeriodosOptimos() + 1);
			galaxia.setClimaActual(ClimaEnum.CONDICIONESOPTIMAS);
		} else if (solInternoTriangulo(galaxia)) {
			galaxia.setPeriodosSequia(galaxia.getPeriodosLluvia() + 1);
			if (mayorPerimetro(galaxia)) {
				galaxia.setClimaActual(ClimaEnum.LLUVIASINTENSAS);
			} else {
				galaxia.setClimaActual(ClimaEnum.LLUVIAS);
			}
		}
	}

	/**
	 * Verifica si el triangulo formado es el de mayor perimetro.
	 * 
	 * @param galaxia
	 *            la galaxia.
	 * @return true/false
	 */
	private Boolean mayorPerimetro(Galaxia galaxia) {
		// TODO Averiguar como sacar el triangulo de mayor perimetro.
		return false;
	}

	/**
	 * Verifica si el sol se encuentra interno al trianglo formado por los planetas.
	 * 
	 * @param galaxia
	 *            galaxia para verificar.
	 * @return true/false
	 */
	private Boolean solInternoTriangulo(Galaxia galaxia) {
		Punto planetaA = galaxia.getPlanetas().get(0).getCoordenadas();
		Punto planetaB = galaxia.getPlanetas().get(1).getCoordenadas();
		Punto planetaC = galaxia.getPlanetas().get(2).getCoordenadas();
		Punto sol = galaxia.getSol().getCoordenadas();

		// Calculo la orientacion del triangulos

		// planetaA-planetaB-planetaC
		Double orientacionTrianguloPlanetas = orientacionTriangulo(planetaA, planetaB, planetaC);

		// planetaA-planetaB-sol
		Double orientacionABSol = orientacionTriangulo(planetaA, planetaB, sol);

		// planetaB-planetaC-sol
		Double orientacionBCSol = orientacionTriangulo(planetaB, planetaC, sol);

		// planetaC-planetaA-sol
		Double orientacionCASol = orientacionTriangulo(planetaC, planetaA, sol);

		if (orientacionTrianguloPlanetas >= 0 && orientacionABSol >= 0 && orientacionBCSol >= 0
				&& orientacionCASol >= 0) {
			return true;
		}
		if (orientacionTrianguloPlanetas < 0 && orientacionABSol < 0 && orientacionBCSol < 0 && orientacionCASol < 0) {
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
	private Double orientacionTriangulo(Punto puntoA, Punto puntoB, Punto puntoC) {
		return (puntoA.getX() - puntoC.getX()) * (puntoB.getY() - puntoC.getY())
				- (puntoA.getY() - puntoC.getY()) * (puntoB.getX() - puntoC.getX());
	}

	/**
	 * Verifica si los planetas estan alineados con el sol.
	 * 
	 * @param galaxia
	 *            la galaxia.
	 * @return true/false
	 */
	private Boolean planetasAlineadosConElSol(Galaxia galaxia) {
		Double pendienteAlSol = galaxia.getSol().getCoordenadas()
				.pendienteEntrePuntos(galaxia.getPlanetas().get(0).getCoordenadas());

		return pendientreEntrePrimerosPlanetas(galaxia) == pendienteAlSol && planetasAlineados(galaxia);

	}

	/**
	 * Verifica si los 3 planetas estan alineados.
	 * 
	 * @param galaxia
	 *            la galaxia.
	 * @return true/false
	 */
	private Boolean planetasAlineados(Galaxia galaxia) {
		return galaxia.getPlanetas().get(1).getCoordenadas().pendienteEntrePuntos(
				galaxia.getPlanetas().get(2).getCoordenadas()) == pendientreEntrePrimerosPlanetas(galaxia);
	}

	/**
	 * Calcula la pendiente entre los 2 primeros planetas.
	 * 
	 * @param galaxia
	 * @return
	 */
	private Double pendientreEntrePrimerosPlanetas(Galaxia galaxia) {
		return galaxia.getPlanetas().get(0).getCoordenadas()
				.pendienteEntrePuntos(galaxia.getPlanetas().get(1).getCoordenadas());
	}

}
