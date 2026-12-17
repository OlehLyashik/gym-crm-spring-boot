package com.epam.gym.actuator;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

@Component("gymUsers")
public class ActiveUsersHealthIndicator extends AbstractHealthIndicator {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;

    public ActiveUsersHealthIndicator(TraineeDao traineeDao, TrainerDao trainerDao) {
        super("Active users health check failed");
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
    }

    @Override
    protected void doHealthCheck(Health.Builder builder) {
        builder.up()
                .withDetail("activeTrainees", traineeDao.countActive())
                .withDetail("activeTrainers", trainerDao.countActive());
    }
}
