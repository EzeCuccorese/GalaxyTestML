/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.cuccorese.galaxy.process;

import com.cuccorese.galaxy.config.Messages;
import com.cuccorese.galaxy.exceptions.ApiException;
import com.cuccorese.galaxy.exceptions.MissingPlanetsException;
import com.cuccorese.galaxy.service.GalaxySystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 */
@Component
public class GalaxySystemScheduledTasks {

    private static final Logger LOGGER = LoggerFactory.getLogger(GalaxySystemScheduledTasks.class);

    @Autowired
    GalaxySystemService service;

    @Autowired
    Messages messages;

    /**
     * Update the weather of all galaxys in the system for a ten years.
     *
     */
    @Scheduled(cron = "0 0 2,5 * * *")
    public void calculateTenYearsOfWeather() {
        LOGGER.info(messages.get("proceso.iniciando"));

        service.findAll().
                forEach((galaxy) -> {
                    //Add 2 days for leap years
                    for (int i = 0; i < (365 * 10 + 2); i++) {
                        try {
                            service.avanceOneDay(galaxy.getId());
                        } catch (ApiException ex) {
                            LOGGER.error(messages.get("proceso.faltanplanetas"), ex);
                        }
                    }
                });

    }

}
