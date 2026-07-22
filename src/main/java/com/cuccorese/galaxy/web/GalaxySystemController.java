package com.cuccorese.galaxy.web;

import com.cuccorese.galaxy.domain.ForecastHistory;
import com.cuccorese.galaxy.domain.Galaxy;
import com.cuccorese.galaxy.dto.AddPlanetRequestDto;
import com.cuccorese.galaxy.dto.CreateGalaxyRequestDto;
import com.cuccorese.galaxy.dto.ForecastHistoryDto;
import com.cuccorese.galaxy.dto.GalaxyDto;
import com.cuccorese.galaxy.exceptions.ApiException;
import com.cuccorese.galaxy.service.GalaxySystemService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for managing galaxies, planets, and checking solar system weather.
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 */
@RestController
@RequestMapping("/api/galaxy-system")
public class GalaxySystemController {

    @Autowired
    private GalaxySystemService galaxySystemService;

    /**
     * Create a galaxy.
     *
     * @param request creation parameters
     * @return the newly created galaxy DTO
     */
    @PostMapping("/galaxies")
    public ResponseEntity<GalaxyDto> createGalaxy(@RequestBody CreateGalaxyRequestDto request) {
        String sunName = request.getSunName() != null ? request.getSunName() : "Sun";
        String galaxyName = request.getGalaxyName() != null ? request.getGalaxyName() : request.getName();
        Galaxy galaxy = galaxySystemService.createGalaxy(galaxyName, sunName, request.getSunCoordinates());
        return ResponseEntity.status(HttpStatus.CREATED).body(GalaxyDto.fromEntity(galaxy));
    }

    /**
     * Find and list all galaxies.
     *
     * @return list of galaxy DTOs
     */
    @GetMapping("/galaxies")
    public ResponseEntity<List<GalaxyDto>> findAll() {
        List<Galaxy> galaxies = galaxySystemService.findAll();
        List<GalaxyDto> dtos = galaxies.stream().map(GalaxyDto::fromEntity).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Add a planet to galaxy.
     *
     * @param request planet parameters
     * @return galaxy DTO after planet addition
     * @throws ApiException if galaxy is full or missing
     */
    @PostMapping("/galaxies/planets")
    public ResponseEntity<GalaxyDto> addPlanetToGalaxy(@RequestBody AddPlanetRequestDto request) throws ApiException {
        Long galaxyId = request.getGalaxyId() != null ? request.getGalaxyId() : -1L;
        Boolean rotation = request.getRotationOrientation() != null ? request.getRotationOrientation() : request.getRotation();
        Galaxy galaxy = galaxySystemService.addPlanet(galaxyId, request.getName(), request.getDistanceToSun(),
                request.getAngularVelocity(), rotation);
        return ResponseEntity.ok(GalaxyDto.fromEntity(galaxy));
    }

    /**
     * Add a planet to a specific galaxy by path variable.
     *
     * @param galaxyId ID of galaxy
     * @param request planet parameters
     * @return galaxy DTO after planet addition
     * @throws ApiException if galaxy is full or missing
     */
    @PostMapping("/galaxies/{galaxyId}/planets")
    public ResponseEntity<GalaxyDto> addPlanetToGalaxyWithId(@PathVariable Long galaxyId,
            @RequestBody AddPlanetRequestDto request) throws ApiException {
        Boolean rotation = request.getRotationOrientation() != null ? request.getRotationOrientation() : request.getRotation();
        Galaxy galaxy = galaxySystemService.addPlanet(galaxyId, request.getName(), request.getDistanceToSun(),
                request.getAngularVelocity(), rotation);
        return ResponseEntity.ok(GalaxyDto.fromEntity(galaxy));
    }

    /**
     * Check the weather on a given day.
     *
     * @param day day number (can be 'day' or 'dia')
     * @param dia alternative parameter name for day number
     * @param galaxyId optional galaxy ID (default -1L)
     * @return weather forecast DTO
     * @throws ApiException if galaxy not found or missing planets
     */
    @GetMapping("/weather")
    public ResponseEntity<ForecastHistoryDto> weather(
            @RequestParam(value = "day", required = false) Integer day,
            @RequestParam(value = "dia", required = false) Integer dia,
            @RequestParam(value = "galaxyId", defaultValue = "-1") Long galaxyId) throws ApiException {
        Integer targetDay = day != null ? day : dia;
        ForecastHistory forecastHistory = galaxySystemService.findForecastHistory(targetDay, galaxyId);
        return ResponseEntity.ok(ForecastHistoryDto.fromEntity(forecastHistory));
    }
}
