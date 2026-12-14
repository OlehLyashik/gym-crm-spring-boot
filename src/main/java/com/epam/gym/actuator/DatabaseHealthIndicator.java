package com.epam.gym.actuator;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("gymDatabase")
public class DatabaseHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthIndicator.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Health health() {
        try {
            Long typesCount = entityManager.createQuery("SELECT COUNT(t) FROM TrainingType t", Long.class)
                    .getSingleResult();
            return Health.up()
                    .withDetail("database", "reachable")
                    .withDetail("trainingTypesSeeded", typesCount)
                    .build();
        } catch (Exception ex) {
            log.error("Database health check failed", ex);
            return Health.down(ex)
                    .withDetail("database", "unreachable")
                    .build();
        }
    }
}
