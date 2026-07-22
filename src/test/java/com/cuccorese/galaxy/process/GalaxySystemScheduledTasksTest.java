package com.cuccorese.galaxy.process;

import com.cuccorese.galaxy.config.Messages;
import com.cuccorese.galaxy.domain.ForecastHistory;
import com.cuccorese.galaxy.repository.GalaxySystemRepository;
import com.cuccorese.galaxy.service.GalaxySystemService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GalaxySystemScheduledTasksTest {

    @Mock
    private GalaxySystemService service;

    @Mock
    private GalaxySystemRepository galaxyRepository;

    @Mock
    private Messages messages;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private GalaxySystemScheduledTasks scheduledTasks;

    @Test
    void testCalculateTenYearsOfWeather() {
        when(messages.get(anyString())).thenReturn("Starting process");
        scheduledTasks.calculateTenYearsOfWeather();
        verify(messages).get("proceso.iniciando");
    }

    @Test
    void testPersistOrMerge_NullId() {
        ForecastHistory fh = new ForecastHistory(); // id is null
        ForecastHistory result = ReflectionTestUtils.invokeMethod(scheduledTasks, "persistOrMerge", fh);
        assertNotNull(result);
        verify(entityManager).persist(fh);
    }

    @Test
    void testPersistOrMerge_NonNullId() {
        ForecastHistory fh = new ForecastHistory();
        fh.setId(123L);
        when(entityManager.merge(fh)).thenReturn(fh);

        ForecastHistory result = ReflectionTestUtils.invokeMethod(scheduledTasks, "persistOrMerge", fh);
        assertNotNull(result);
        verify(entityManager).merge(fh);
    }
}
