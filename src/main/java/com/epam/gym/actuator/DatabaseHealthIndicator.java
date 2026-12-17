package com.epam.gym.actuator;

import com.epam.gym.dao.TrainingTypeDao;
import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

@Component("gymDatabase")
public class DatabaseHealthIndicator extends AbstractHealthIndicator {

    private final TrainingTypeDao trainingTypeDao;

    public DatabaseHealthIndicator(TrainingTypeDao trainingTypeDao) {
        super("Database health check failed");
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    protected void doHealthCheck(Health.Builder builder) {
        builder.withDetail("database", "unreachable");
        long typesCount = trainingTypeDao.count();
        builder.up()
                .withDetail("database", "reachable")
                .withDetail("trainingTypesSeeded", typesCount);
    }
}
