package com.cuccorese.galaxy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.cuccorese.galaxy.model.Galaxy;
import com.cuccorese.galaxy.model.Coordinate;
import com.cuccorese.galaxy.service.GalaxySystemService;

/**
 * Input controller for create galaxy, put planets
 * 
 * @author Ezequiel Cuccorese
 *
 */
@RestController
@RequestMapping(value = "/api/galaxySystem/")
public class GalaxySystemController {

	@Autowired
	GalaxySystemService galaxySystem;

	@RequestMapping(value = "/create", method = RequestMethod.PUT)
	@ResponseBody
	public Galaxy createGalaxy(@RequestParam(value = "galaxyName") String galaxyName,
			@RequestParam(value = "sunName", defaultValue = "Sun") String sunName, @RequestBody Coordinate sunCoordinates) {

		return galaxySystem.crearGalaxia(galaxyName, sunName, sunCoordinates);
	}
}
