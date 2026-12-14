package com.epam.gym.service;

import com.epam.gym.actuator.GymMetricsService;
import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.UserDao;
import com.epam.gym.dto.request.TraineeRegistrationRequest;
import com.epam.gym.dto.request.UpdateTraineeProfileRequest;
import com.epam.gym.dto.response.CredentialsResponse;
import com.epam.gym.entity.Trainee;
import com.epam.gym.entity.Trainer;
import com.epam.gym.entity.TrainingType;
import com.epam.gym.entity.User;
import com.epam.gym.exception.AccessDeniedException;
import com.epam.gym.exception.EntityNotFoundException;
import com.epam.gym.exception.ValidationException;
import com.epam.gym.util.CredentialsGenerator;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock private TraineeDao traineeDao;
    @Mock private TrainerDao trainerDao;
    @Mock private UserDao userDao;
    @Mock private AuthService authService;
    @Mock private CredentialsGenerator credentialsGenerator;

    private TraineeService traineeService;

    @BeforeEach
    void setUp() {
        traineeService = new TraineeService(
                traineeDao, trainerDao, userDao, authService, credentialsGenerator,
                new DtoMapper(), new GymMetricsService(new SimpleMeterRegistry())
        );
    }

    private Trainee buildTrainee(String username, String password, boolean active) {
        Trainee t = new Trainee();
        t.setUser(new User("Oleh", "Liashyk", username, password, active));
        return t;
    }

    @Test
    void createProfile_shouldReturnGeneratedCredentials() {
        when(credentialsGenerator.generateUsername(eq("Oleh"), eq("Liashyk"), any())).thenReturn("Oleh.Liashyk");
        when(credentialsGenerator.generatePassword()).thenReturn("Pass123456");
        when(authService.hashPassword("Pass123456")).thenReturn("$2a$10$hashed");
        when(traineeDao.save(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));

        CredentialsResponse res = traineeService.createProfile(
                new TraineeRegistrationRequest("Oleh", "Liashyk", LocalDate.of(1992, 1, 1), "Varash")
        );
        assertEquals("Oleh.Liashyk", res.username());
        verify(traineeDao).save(any(Trainee.class));
    }

    @Test
    void crudAndTrainersOperations_shouldWork() {
        Trainee trainee = buildTrainee("Oleh.Liashyk", "pass", true);
        when(authService.authenticateTrainee("Oleh.Liashyk", "pass")).thenReturn(trainee);
        when(traineeDao.findByUsername("Oleh.Liashyk")).thenReturn(Optional.of(trainee));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        assertEquals("Oleh", traineeService.getByUsername("Oleh.Liashyk", "pass", "Oleh.Liashyk").firstName());
        assertThrows(AccessDeniedException.class, () -> traineeService.getByUsername("Oleh.Liashyk", "pass", "Other"));

        var updated = traineeService.updateProfile("Oleh.Liashyk", "pass",
                new UpdateTraineeProfileRequest("Oleh.Liashyk", "New", "Name", null, "Kyiv", false));
        assertEquals("Kyiv", updated.address());

        assertThrows(ValidationException.class, () -> traineeService.activateOrDeactivate("Oleh.Liashyk", "pass", "Oleh.Liashyk", false));
        traineeService.activateOrDeactivate("Oleh.Liashyk", "pass", "Oleh.Liashyk", true);
        assertTrue(trainee.getUser().getIsActive());

        Trainer tr1 = new Trainer();
        tr1.setUser(new User("John", "Doe", "John.Doe", "1", true));
        tr1.setSpecialization(new TrainingType(1L, "Fitness"));
        when(trainerDao.findByUsernames(Set.of("John.Doe"))).thenReturn(List.of(tr1));
        assertEquals(1, traineeService.updateTrainersList("Oleh.Liashyk", "pass", "Oleh.Liashyk", List.of("John.Doe")).size());

        when(trainerDao.findByUsernames(Set.of("Missing"))).thenReturn(List.of());
        assertThrows(EntityNotFoundException.class, () -> traineeService.updateTrainersList("Oleh.Liashyk", "pass", "Oleh.Liashyk", List.of("Missing")));

        traineeService.deleteByUsername("Oleh.Liashyk", "pass", "Oleh.Liashyk");
        verify(traineeDao).delete(trainee);
    }
}
