package com.cuccorese.galaxy.controller;

import com.cuccorese.galaxy.exceptions.ApiException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.cuccorese.galaxy.model.Coordinate;
import com.cuccorese.galaxy.model.ForecastHistory;
import com.cuccorese.galaxy.model.Galaxy;
import com.cuccorese.galaxy.service.GalaxySystemService;

/**
 * Input controller for create galaxy, put planets and view weather
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 *
 */
@RestController
@RequestMapping(value = "/api/galaxySystem")
public class GalaxySystemController {

    @Autowired
    GalaxySystemService galaxySystemService;

    @ResponseBody
    @RequestMapping(value = "/create", method = RequestMethod.PUT)
    public Galaxy createGalaxy(@RequestParam(value = "galaxyName") String galaxyName,
            @RequestParam(value = "sunName", defaultValue = "Sun") String sunName,
            @RequestBody Coordinate sunCoordinates) {

        return galaxySystemService.createGalaxy(galaxyName, sunName, sunCoordinates);
    }

    @ResponseBody
    @RequestMapping(value = "/findAll", method = RequestMethod.GET)
    public List<Galaxy> findAll() {
        return galaxySystemService.findAll();
    }

    @ResponseBody
    @RequestMapping(value = "/addPlanet", method = RequestMethod.PUT)
    public Galaxy addPlanetToGalaxy(@RequestParam(value = "name") String name, @RequestParam(value = "galaxyId",
            defaultValue = "-1") Long galaxyId, @RequestParam(value = "distanceToSun") Double distanceToSun,
            @RequestParam(value = "angularVelocity") Double angularVelocity,
            @RequestParam(value = "rotationOrientation") Boolean rotationOrientation) throws ApiException {

        return galaxySystemService.
                addPlanetToGalaxy(galaxyId, name, distanceToSun, angularVelocity, rotationOrientation);
    }

    @ResponseBody
    @RequestMapping(value = "/clima", method = RequestMethod.GET)
    public ForecastHistory weather(@RequestParam(value = "dia") Integer day, @RequestParam(value = "galaxyId",
            defaultValue = "-1") Long galaxyId) throws ApiException {
        return galaxySystemService.findForecastHistory(day, galaxyId);
    }
}
