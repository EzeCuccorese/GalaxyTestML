package com.cuccorese.galaxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"com.cuccorese.galaxy.model"})
@EnableJpaRepositories(basePackages = {"com.cuccorese.galaxy.repository"})
public class SolarSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SolarSystemApplication.class, args);
    }
}
