package com.epam.gym.service;

import com.epam.gym.actuator.GymMetricsService;
import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.UserDao;
import com.epam.gym.entity.Trainee;
import com.epam.gym.entity.Trainer;
import com.epam.gym.entity.User;
import com.epam.gym.exception.AuthenticationException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UserDao userDao;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                traineeDao, trainerDao, userDao, new BCryptPasswordEncoder(),
                new GymMetricsService(new SimpleMeterRegistry())
        );
    }

    @Test
    void authenticateUser_shouldSucceedWhenActiveAndPasswordMatchesHashed() {
        String hashed = authService.hashPassword("secret1234");
        User user = new User("Oleh", "Liashyk", "Oleh.Liashyk", hashed, true);
        when(userDao.findByUsername("Oleh.Liashyk")).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> authService.login("Oleh.Liashyk", "secret1234"));
        assertThrows(AuthenticationException.class, () -> authService.login("Oleh.Liashyk", "wrong"));
        assertThrows(AuthenticationException.class, () -> authService.login(null, "secret1234"));

        user.setIsActive(false);
        assertThrows(AuthenticationException.class, () -> authService.login("Oleh.Liashyk", "secret1234"));
    }

    @Test
    void changePassword_shouldHashNewPassword() {
        String oldHashed = authService.hashPassword("oldPass");
        User user = new User("Oleh", "Liashyk", "Oleh.Liashyk", oldHashed, true);
        when(userDao.findByUsername("Oleh.Liashyk")).thenReturn(Optional.of(user));

        authService.changePassword("Oleh.Liashyk", "oldPass", "newPass123");
        assertNotEquals("newPass123", user.getPassword());
        assertDoesNotThrow(() -> authService.login("Oleh.Liashyk", "newPass123"));
        assertThrows(AuthenticationException.class,
                () -> authService.changePassword("Oleh.Liashyk", "wrong", "newPass"));
    }

    @Test
    void authenticateTraineeAndTrainer_shouldReturnEntitiesWhenValid() {
        Trainee trainee = new Trainee();
        trainee.setUser(new User("Oleh", "Liashyk", "Oleh.Liashyk", authService.hashPassword("pass"), true));
        when(traineeDao.findByUsername("Oleh.Liashyk")).thenReturn(Optional.of(trainee));
        assertSame(trainee, authService.authenticateTrainee("Oleh.Liashyk", "pass"));

        Trainer trainer = new Trainer();
        trainer.setUser(new User("John", "Doe", "John.Doe", authService.hashPassword("pass123456"), true));
        when(trainerDao.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));
        assertSame(trainer, authService.authenticateTrainer("John.Doe", "pass123456"));
    }
}
