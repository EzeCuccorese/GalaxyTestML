package com.cuccorese.sitemaSolar.sistemaSolar.models;

public class Planeta extends Astro {
	/**
	 * Se utiliza para medir la distancia del planeta al sol (radio de la orbita). Esta distancia se setea al crearse el
	 * planeta y no puede modificarse.
	 */
	private Double distanciaAlSol;

	/**
	 * La velocidad angular constante con la que se mueve el planeta por dia. No varia en este sistema solar.
	 */
	private Double velocidadAngular;

	/**
	 * El sentido del giro del planeta. True: horario, False: anti-horario.
	 */
	private Boolean sentidoGiro;

	/**
	 * Posicion actua del planeta en grados.
	 */
	private Double posicionActual;

	/**
	 * Crea un nuevo planeta alineado con el sol.
	 * 
	 * @param nombre
	 *            que se le asignara al planeta, no se puede modificar.
	 * @param radio
	 *            que se le asignara al planeta, no se puede modificar.
	 * @param velocidadAngular
	 *            que se le asignara al planeta, no se puede modificar.
	 * @param sentidoGiro
	 *            que se le asignara al planeta, no se puede modificar.
	 */
	public Planeta(String nombre, Double distanciaAlSol, Punto coordenadas, Double velocidadAngular,
			Boolean sentidoGiro) {
		super(nombre, coordenadas);
		this.distanciaAlSol = distanciaAlSol;
		this.velocidadAngular = velocidadAngular;
		this.sentidoGiro = sentidoGiro;
		this.posicionActual = 0.0;
		if (!this.sentidoGiro) {
			this.posicionActual = 365.0;
		}
	}

	public Double getDistanciAlSol() {
		return distanciaAlSol;
	}

	public Boolean getSentidoGiro() {
		return sentidoGiro;
	}

	public Double getVelocidadAngular() {
		return velocidadAngular;
	}

	public Double getPosicionActual() {
		return posicionActual;
	}

	public void setPosicionActual(Double posicionActual) {
		this.posicionActual = posicionActual;
	}

	public void incrementarGradosPosicion(Integer cantidadDias) {
		if (this.sentidoGiro) {
			this.posicionActual += (velocidadAngular * cantidadDias);
			while (this.posicionActual > 360) {
				this.posicionActual -= 360;
			}
		} else {
			this.posicionActual -= (velocidadAngular * cantidadDias);
			while (this.posicionActual < 0) {
				this.posicionActual += 360;
			}
		}
	}

}
