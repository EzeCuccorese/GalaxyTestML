package com.cuccorese.galaxy.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.io.Serializable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

import lombok.Data;

/**
 * This model defined a general Star for the galaxy.
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 *
 */
@Entity
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class Star implements Serializable {

    @Id
    @GeneratedValue
    @JsonIgnore(true)
    private Long id;
    /**
     * Name of {@link Star}.
     */
    private String name;

    /**
     * Coordinate point of position the {@link Star}.
     */
    @OneToOne(cascade = {CascadeType.ALL})
    private Coordinate coordinate;

    public Star() {
    }

    public Star(String name, Coordinate coordinate) {
        this.name = name;
        this.coordinate = coordinate;
    }

}
