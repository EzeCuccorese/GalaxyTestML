package com.cuccorese.sitemaSolar.sistemaSolar.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.cuccorese.sitemaSolar.sistemaSolar.models.Galaxia;
import com.cuccorese.sitemaSolar.sistemaSolar.models.Punto;
import com.cuccorese.sitemaSolar.sistemaSolar.service.SistemaPlanetarioService;

@RestController("/sistemaPlanetario")
public class SistemaPlanetarioController {

	@Autowired
	SistemaPlanetarioService sistemaPlanetario;

	@RequestMapping("/crearGalaxia/${nombreGalaxia}")
	@ResponseBody
	public Galaxia crearGalaxia(@RequestParam String nombreGalaxia, @RequestParam String nombreSol,
			@RequestParam Punto coordenadasSol) {
		return sistemaPlanetario.crearGalaxia(nombreGalaxia, nombreSol, coordenadasSol);
	}
}
