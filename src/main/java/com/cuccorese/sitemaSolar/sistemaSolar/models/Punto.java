package com.cuccorese.sitemaSolar.sistemaSolar.models;

public class Punto {
	/**
	 * Abscisas
	 */
	private Double x;
	/**
	 * Ordenadas
	 */
	private Double y;

	public Punto(Double x, Double y) {
		this.setX(x);
		this.setY(y);
	}

	/**
	 * Calucula la distancia a otro punto desde el punto actual.
	 * 
	 * @param p2
	 *            el otro punto.
	 * @return la distancia.
	 */
	public Double distanciaAOtroPunto(Punto p2) {
		return Math.sqrt(Math.pow(this.x - p2.getX(), 2) + Math.pow(this.y - p2.getY(), 2));
	}

	public Double pendienteEntrePuntos(Punto p2) {
		return (this.getY() - p2.getY()) / (this.getX() - p2.getX());
	}

	public Double getY() {
		return y;
	}

	public void setY(Double y) {
		this.y = y;
	}

	public Double getX() {
		return x;
	}

	public void setX(Double x) {
		this.x = x;
	}
}
