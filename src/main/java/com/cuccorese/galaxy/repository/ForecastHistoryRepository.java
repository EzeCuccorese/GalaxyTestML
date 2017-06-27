package com.cuccorese.galaxy.repository;

import com.cuccorese.galaxy.model.ForecastHistory;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 */
public interface ForecastHistoryRepository extends CrudRepository<ForecastHistory, Long> {

    ForecastHistory findByGalaxyIdAndDayNumberEquals(Long galaxy, Integer dayNumber);

    List<ForecastHistory> findByGalaxyId(Long id);
}
