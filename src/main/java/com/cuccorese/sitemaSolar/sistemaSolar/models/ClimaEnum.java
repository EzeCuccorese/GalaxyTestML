package com.cuccorese.sitemaSolar.sistemaSolar.models;

public enum ClimaEnum {
	SEQUIA("Los planetas alineados entre si y con el sol"), 
	LLUVIAS("Triangulo entre los planetas y el sol al medio"), 
	LLUVIASINTENSAS("Triangulo entre los planetas, el sol al medio y el perimetro es el mayor"), 
	CONDICIONESOPTIMAS("Los 3 planetas alineados entre si, pero no con el sol");

	private ClimaEnum(String descripcion) {
		this.descripcion = descripcion;
	}

	String descripcion;

	public String getDescripcion() {
		return this.descripcion;
	}
}
