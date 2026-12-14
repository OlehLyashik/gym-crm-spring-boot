package com.epam.gym.config;

import com.epam.gym.entity.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingTypeDataInitializerTest {

    @Mock
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    private TrainingTypeDataInitializer initializerWithExistingCount(long count) {
        TypedQuery<Long> query = mock(TypedQuery.class, Answers.RETURNS_SELF);
        when(entityManager.createQuery(anyString(), eq(Long.class))).thenReturn(query);
        doReturn(count).when(query).getSingleResult();
        TrainingTypeDataInitializer initializer = new TrainingTypeDataInitializer();
        ReflectionTestUtils.setField(initializer, "entityManager", entityManager);
        return initializer;
    }

    @Test
    void run_shouldSeedMissingTypes() {
        initializerWithExistingCount(0L).run(null);

        verify(entityManager, times(5)).persist(any(TrainingType.class));
    }

    @Test
    void run_shouldNotDuplicateExistingTypes() {
        initializerWithExistingCount(1L).run(null);

        verify(entityManager, never()).persist(any());
    }
}
