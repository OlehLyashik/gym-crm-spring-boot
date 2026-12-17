package com.epam.gym.dao.impl;

import com.epam.gym.entity.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingSearchDaoImplTest {

    private static final LocalDate FROM = LocalDate.of(2026, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 12, 31);

    @Mock private EntityManager entityManager;
    @Mock private TypedQuery<Training> query;
    @InjectMocks private TrainingSearchDaoImpl dao;

    private String capturedJpql() {
        ArgumentCaptor<String> jpql = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createQuery(jpql.capture(), eq(Training.class));
        return jpql.getValue();
    }

    private void stubQuery() {
        when(entityManager.createQuery(anyString(), eq(Training.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());
    }

    @Test
    void findTraineeTrainings_shouldApplyAllFilters() {
        stubQuery();

        assertTrue(dao.findTraineeTrainingsByCriteria("Oleh.Liashyk", FROM, TO, "John", "Yoga").isEmpty());

        String jpql = capturedJpql();
        assertTrue(jpql.contains(":fromDate"));
        assertTrue(jpql.contains(":toDate"));
        assertTrue(jpql.contains(":trainerName"));
        assertTrue(jpql.contains(":trainingTypeName"));
        verify(query).setParameter("traineeUsername", "Oleh.Liashyk");
        verify(query).setParameter("fromDate", FROM);
        verify(query).setParameter("toDate", TO);
        verify(query).setParameter("trainerName", "%John%");
        verify(query).setParameter("trainingTypeName", "Yoga");
    }

    @Test
    void findTraineeTrainings_shouldSkipEmptyFilters() {
        stubQuery();

        dao.findTraineeTrainingsByCriteria("Oleh.Liashyk", null, null, " ", null);

        String jpql = capturedJpql();
        assertFalse(jpql.contains(":fromDate"));
        assertFalse(jpql.contains(":trainerName"));
        assertFalse(jpql.contains(":trainingTypeName"));
    }

    @Test
    void findTrainerTrainings_shouldApplyAllFilters() {
        stubQuery();

        dao.findTrainerTrainingsByCriteria("John.Doe", FROM, TO, "Oleh");

        String jpql = capturedJpql();
        assertTrue(jpql.contains(":fromDate"));
        assertTrue(jpql.contains(":toDate"));
        assertTrue(jpql.contains(":traineeName"));
        verify(query).setParameter("trainerUsername", "John.Doe");
        verify(query).setParameter("traineeName", "%Oleh%");
    }

    @Test
    void findTrainerTrainings_shouldSkipEmptyFilters() {
        stubQuery();

        dao.findTrainerTrainingsByCriteria("John.Doe", null, null, null);

        String jpql = capturedJpql();
        assertFalse(jpql.contains(":fromDate"));
        assertFalse(jpql.contains(":traineeName"));
    }
}
