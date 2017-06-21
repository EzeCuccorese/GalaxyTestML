package com.cuccorese.sitemaSolar.sistemaSolar.models;

import java.util.List;

//@Entity
public class Galaxia {
	
//	@Id
//	@GeneratedValue
	private Long id;
	/**
	 * Nombre de la galaxia
	 */
	private String nombre;

	/**
	 * El sol central de la galaxia.
	 */
	private Astro sol;

	/**
	 * Lista de los planetas que posee la galaxia.
	 */
	private List<Planeta> planetas;

	/**
	 * Nos dice que clima tiene atualmete la galaxia.
	 */
	private ClimaEnum climaActual;

	private Integer periodosSequia = 0;
	private Integer periodosLluvia = 0;
	private Integer periodosOptimos = 0;

	public Galaxia(String nombre, Astro sol, List<Planeta> planetas) {
		this.nombre = nombre;
		this.sol = sol;
		this.planetas = planetas;

	}

	public String getNombre() {
		return nombre;
	}

	public List<Planeta> getPlanetas() {
		return planetas;
	}

	public ClimaEnum getClimaActual() {
		return climaActual;
	}

	public void setClimaActual(ClimaEnum climaActual) {
		this.climaActual = climaActual;
	}

	public Astro getSol() {
		return sol;
	}

	public Integer getPeriodosSequia() {
		return periodosSequia;
	}

	public void setPeriodosSequia(Integer periodosSequia) {
		this.periodosSequia = periodosSequia;
	}

	public Integer getPeriodosLluvia() {
		return periodosLluvia;
	}

	public void setPeriodosLluvia(Integer periodosLluvia) {
		this.periodosLluvia = periodosLluvia;
	}

	public Integer getPeriodosOptimos() {
		return periodosOptimos;
	}

	public void setPeriodosOptimos(Integer periodosOptimos) {
		this.periodosOptimos = periodosOptimos;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
}
