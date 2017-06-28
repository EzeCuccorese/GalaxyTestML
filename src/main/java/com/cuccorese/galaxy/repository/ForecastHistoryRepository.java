package com.cuccorese.galaxy.repository;

import com.cuccorese.galaxy.model.ForecastHistory;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

/**
 * Repository for ForecastHistory
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 */
public interface ForecastHistoryRepository extends CrudRepository<ForecastHistory, Long> {

    /**
     * Find a forecast day history.
     *
     * @param galaxy    id galaxy.
     * @param numberDay number day.
     *
     * @return the forecast in de day.
     */
    ForecastHistory findByGalaxyIdAndDayNumberEquals(Long galaxy, Integer numberDay);

    /**
     * Find all forecast history.
     *
     * @param id the galaxy ID.
     *
     * @return A list with all forecast.
     */
    List<ForecastHistory> findByGalaxyId(Long id);
}
