package com.weather.solar;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class SolarWeatherApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void shouldRunMainApplication() {
        assertDoesNotThrow(() -> SolarWeatherApplication.main(new String[]{"--spring.main.web-application-type=none"}));
    }
}
