package com.epam.gym.actuator;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.TrainingTypeDao;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActuatorHealthAndMetricsTest {

    @Test
    void databaseHealthIndicator_shouldReportUpAndDown() {
        TrainingTypeDao trainingTypeDao = mock(TrainingTypeDao.class);
        DatabaseHealthIndicator indicator = new DatabaseHealthIndicator(trainingTypeDao);

        when(trainingTypeDao.count()).thenReturn(5L);
        Health up = indicator.health();
        assertEquals(Status.UP, up.getStatus());
        assertEquals(5L, up.getDetails().get("trainingTypesSeeded"));

        when(trainingTypeDao.count()).thenThrow(new RuntimeException("DB down"));
        Health down = indicator.health();
        assertEquals(Status.DOWN, down.getStatus());
        assertEquals("unreachable", down.getDetails().get("database"));
    }

    @Test
    void activeUsersHealthIndicator_shouldReportUpAndDown() {
        TraineeDao traineeDao = mock(TraineeDao.class);
        TrainerDao trainerDao = mock(TrainerDao.class);
        ActiveUsersHealthIndicator indicator = new ActiveUsersHealthIndicator(traineeDao, trainerDao);

        when(traineeDao.countActive()).thenReturn(3L);
        when(trainerDao.countActive()).thenReturn(2L);
        Health up = indicator.health();
        assertEquals(Status.UP, up.getStatus());
        assertEquals(3L, up.getDetails().get("activeTrainees"));
        assertEquals(2L, up.getDetails().get("activeTrainers"));

        when(traineeDao.countActive()).thenThrow(new RuntimeException("Query error"));
        assertEquals(Status.DOWN, indicator.health().getStatus());
    }

    @Test
    void gymMetricsService_shouldIncrementPrometheusCounters() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        GymMetricsService metrics = new GymMetricsService(registry);

        metrics.incrementTraineeRegistrations();
        metrics.incrementTrainerRegistrations();
        metrics.incrementTrainingsCreated();
        metrics.incrementAuthFailures();
        metrics.incrementAuthFailures();

        assertEquals(1.0, registry.get("gym_trainee_registrations_total").counter().count());
        assertEquals(1.0, registry.get("gym_trainer_registrations_total").counter().count());
        assertEquals(1.0, registry.get("gym_trainings_created_total").counter().count());
        assertEquals(2.0, registry.get("gym_auth_failures_total").counter().count());
    }
}
