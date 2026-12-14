package com.epam.gym.actuator;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActuatorHealthAndMetricsTest {

    @Test
    void databaseHealthIndicator_shouldReportUpAndDown() {
        EntityManager em = mock(EntityManager.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Long> query = mock(TypedQuery.class);

        DatabaseHealthIndicator indicator = new DatabaseHealthIndicator();
        ReflectionTestUtils.setField(indicator, "entityManager", em);

        when(em.createQuery(anyString(), eq(Long.class))).thenReturn(query);
        when(query.getSingleResult()).thenReturn(5L);

        Health up = indicator.health();
        assertEquals(Status.UP, up.getStatus());
        assertEquals(5L, up.getDetails().get("trainingTypesSeeded"));

        when(query.getSingleResult()).thenThrow(new RuntimeException("DB down"));
        Health down = indicator.health();
        assertEquals(Status.DOWN, down.getStatus());
    }

    @Test
    void activeUsersHealthIndicator_shouldReportUpAndDown() {
        EntityManager em = mock(EntityManager.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Long> query = mock(TypedQuery.class);

        ActiveUsersHealthIndicator indicator = new ActiveUsersHealthIndicator();
        ReflectionTestUtils.setField(indicator, "entityManager", em);

        when(em.createQuery(anyString(), eq(Long.class))).thenReturn(query);
        when(query.getSingleResult()).thenReturn(3L, 2L);

        Health up = indicator.health();
        assertEquals(Status.UP, up.getStatus());
        assertEquals(3L, up.getDetails().get("activeTrainees"));
        assertEquals(2L, up.getDetails().get("activeTrainers"));

        when(query.getSingleResult()).thenThrow(new RuntimeException("Query error"));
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
