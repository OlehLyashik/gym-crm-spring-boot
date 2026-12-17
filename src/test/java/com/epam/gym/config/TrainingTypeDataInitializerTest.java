package com.epam.gym.config;

import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.entity.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingTypeDataInitializerTest {

    @Mock private TrainingTypeDao trainingTypeDao;
    @InjectMocks private TrainingTypeDataInitializer initializer;

    @Test
    void run_shouldSeedMissingTypes() {
        when(trainingTypeDao.findByName(anyString())).thenReturn(Optional.empty());

        initializer.run(null);

        verify(trainingTypeDao, times(5)).save(any(TrainingType.class));
    }

    @Test
    void run_shouldSkipExistingTypes() {
        when(trainingTypeDao.findByName(anyString()))
                .thenReturn(Optional.of(new TrainingType(1L, "Fitness")));

        initializer.run(null);

        verify(trainingTypeDao, never()).save(any(TrainingType.class));
    }
}
