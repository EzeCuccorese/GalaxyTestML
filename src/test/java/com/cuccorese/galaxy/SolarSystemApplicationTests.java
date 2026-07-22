package com.cuccorese.galaxy;

import com.cuccorese.galaxy.config.Messages;
import com.cuccorese.galaxy.domain.Coordinate;
import com.cuccorese.galaxy.service.GalaxySystemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class SolarSystemApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertNotNull(context);
    }

    @Test
    void testDemoRunner() throws Exception {
        SolarSystemApplication app = new SolarSystemApplication();
        GalaxySystemService mockService = mock(GalaxySystemService.class);
        Messages mockMessages = mock(Messages.class);

        when(mockMessages.get(anyString())).thenReturn("Initial loading");

        CommandLineRunner runner = app.demo(mockService, mockMessages);
        assertNotNull(runner);
        runner.run(new String[]{});

        verify(mockMessages).get("carga.inicial");
        verify(mockService).createGalaxy(eq("Galaxia Mercadera"), eq("SunStart"), any(Coordinate.class));
        verify(mockService).addPlanet(-1L, "Ferengi", 500.0, 1.0, Boolean.TRUE);
        verify(mockService).addPlanet(-1L, "Vulcano", 1000.0, 5.0, Boolean.FALSE);
        verify(mockService).addPlanet(-1L, "Betasoide", 2000.0, 4.0, Boolean.TRUE);
    }
}
