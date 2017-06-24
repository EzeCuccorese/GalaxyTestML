package com.cuccorese.galaxy.repository;

import org.springframework.data.repository.CrudRepository;

import com.cuccorese.galaxy.model.Galaxy;

//@Repository
public interface GalaxySystemRepository extends CrudRepository<Galaxy, Long> {

}
