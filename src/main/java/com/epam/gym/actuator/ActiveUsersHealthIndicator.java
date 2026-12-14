package com.epam.gym.actuator;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("gymUsers")
public class ActiveUsersHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(ActiveUsersHealthIndicator.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Health health() {
        try {
            Long activeTrainees = entityManager.createQuery(
                    "SELECT COUNT(t) FROM Trainee t WHERE t.user.isActive = true", Long.class).getSingleResult();
            Long activeTrainers = entityManager.createQuery(
                    "SELECT COUNT(t) FROM Trainer t WHERE t.user.isActive = true", Long.class).getSingleResult();
            return Health.up()
                    .withDetail("activeTrainees", activeTrainees)
                    .withDetail("activeTrainers", activeTrainers)
                    .build();
        } catch (Exception ex) {
            log.error("Active users health check failed", ex);
            return Health.down(ex).build();
        }
    }
}
