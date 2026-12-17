package com.epam.gym.service;

import com.epam.gym.actuator.GymMetricsService;
import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.TrainingDao;
import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.dto.request.AddTrainingRequest;
import com.epam.gym.entity.*;
import com.epam.gym.exception.AccessDeniedException;
import com.epam.gym.util.DtoMapper;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock private TrainingDao trainingDao;
    @Mock private TraineeDao traineeDao;
    @Mock private TrainerDao trainerDao;
    @Mock private TrainingTypeDao trainingTypeDao;
    @Mock private AuthService authService;

    private TrainingService trainingService;

    @BeforeEach
    void setUp() {
        trainingService = new TrainingService(
                trainingDao, traineeDao, trainerDao, trainingTypeDao, authService,
                new DtoMapper(), new GymMetricsService(new SimpleMeterRegistry())
        );
    }

    @Test
    void addAndGetTrainings_shouldWork() {
        Trainee trainee = new Trainee();
        trainee.setUser(new User("Oleh", "Liashyk", "Oleh.Liashyk", "pass1", true));
        Trainer trainer = new Trainer();
        trainer.setUser(new User("John", "Doe", "John.Doe", "pass2", true));
        TrainingType type = new TrainingType(1L, "Fitness");
        trainer.setSpecialization(type);

        when(traineeDao.findByUsername("Oleh.Liashyk")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        trainingService.addTraining("Oleh.Liashyk", "pass1",
                new AddTrainingRequest("Oleh.Liashyk", "John.Doe", "Morning Cardio", LocalDate.of(2026, 12, 4), 60));
        verify(trainingDao).save(any(Training.class));

        assertThrows(AccessDeniedException.class, () -> trainingService.addTraining("Stranger", "pass",
                new AddTrainingRequest("Oleh.Liashyk", "John.Doe", "Morning Cardio", LocalDate.now(), 60)));

        Training tr = new Training();
        tr.setTrainee(trainee);
        tr.setTrainer(trainer);
        tr.setTrainingName("Session");
        tr.setTrainingType(type);
        tr.setTrainingDate(LocalDate.of(2026, 12, 4));
        tr.setTrainingDuration(45);

        when(authService.authenticateTrainee("Oleh.Liashyk", "pass1")).thenReturn(trainee);
        when(trainingDao.findTraineeTrainingsByCriteria("Oleh.Liashyk", null, null, null, null)).thenReturn(List.of(tr));
        assertEquals(1, trainingService.getTraineeTrainings("Oleh.Liashyk", "pass1", "Oleh.Liashyk", null, null, null, null).size());

        when(authService.authenticateTrainer("John.Doe", "pass2")).thenReturn(trainer);
        when(trainingDao.findTrainerTrainingsByCriteria("John.Doe", null, null, null)).thenReturn(List.of(tr));
        assertEquals(1, trainingService.getTrainerTrainings("John.Doe", "pass2", "John.Doe", null, null, null).size());

        when(trainingTypeDao.findAll()).thenReturn(List.of(type));
        assertEquals(1, trainingService.getAllTrainingTypes("John.Doe", "pass2").size());
    }
}
