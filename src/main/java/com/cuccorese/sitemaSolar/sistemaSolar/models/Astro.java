package com.cuccorese.sitemaSolar.sistemaSolar.models;

public class Astro {
	/**
	 * Nombre del astro.
	 */
	private String nombre;

	/**
	 * Punto de coordenadas actual e la que se encuentra el planeta en el plano.
	 */
	private Punto coordenadas;

	public Astro(String nombre, Punto coordenadas) {
		this.nombre = nombre;
		this.coordenadas = coordenadas;
	}

	public String getNombre() {
		return nombre;
	}

	public Punto getCoordenadas() {
		return coordenadas;
	}

	public void setCoordenadas(Punto coordenadas) {
		this.coordenadas = coordenadas;
	}
}
