package com.epam.gym.actuator;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class GymMetricsService {

    private final Counter traineeRegistrationsCounter;
    private final Counter trainerRegistrationsCounter;
    private final Counter trainingsCreatedCounter;
    private final Counter authFailuresCounter;

    public GymMetricsService(MeterRegistry meterRegistry) {
        this.traineeRegistrationsCounter = Counter.builder("gym_trainee_registrations_total")
                .description("Total number of registered trainees")
                .register(meterRegistry);
        this.trainerRegistrationsCounter = Counter.builder("gym_trainer_registrations_total")
                .description("Total number of registered trainers")
                .register(meterRegistry);
        this.trainingsCreatedCounter = Counter.builder("gym_trainings_created_total")
                .description("Total number of scheduled training sessions")
                .register(meterRegistry);
        this.authFailuresCounter = Counter.builder("gym_auth_failures_total")
                .description("Total number of failed authentication attempts")
                .register(meterRegistry);
    }

    public void incrementTraineeRegistrations() {
        traineeRegistrationsCounter.increment();
    }

    public void incrementTrainerRegistrations() {
        trainerRegistrationsCounter.increment();
    }

    public void incrementTrainingsCreated() {
        trainingsCreatedCounter.increment();
    }

    public void incrementAuthFailures() {
        authFailuresCounter.increment();
    }
}
