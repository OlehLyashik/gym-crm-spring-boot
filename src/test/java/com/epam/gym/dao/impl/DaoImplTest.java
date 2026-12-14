package com.epam.gym.dao.impl;

import com.epam.gym.entity.Trainee;
import com.epam.gym.entity.Trainer;
import com.epam.gym.entity.Training;
import com.epam.gym.entity.TrainingType;
import com.epam.gym.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DaoImplTest {

    @Mock
    private EntityManager entityManager;

    private <D> D inject(D dao) {
        ReflectionTestUtils.setField(dao, "entityManager", entityManager);
        return dao;
    }

    @SuppressWarnings("unchecked")
    private <T> TypedQuery<T> queryFor(Class<T> type) {
        TypedQuery<T> query = mock(TypedQuery.class, Answers.RETURNS_SELF);
        when(entityManager.createQuery(anyString(), eq(type))).thenReturn(query);
        return query;
    }

    @Test
    void traineeSaveAndUpdate_shouldDelegateToEntityManager() {
        TraineeDaoImpl dao = inject(new TraineeDaoImpl());
        Trainee trainee = new Trainee();
        when(entityManager.merge(trainee)).thenReturn(trainee);

        assertSame(trainee, dao.save(trainee));
        assertSame(trainee, dao.update(trainee));
        verify(entityManager).persist(trainee);
    }

    @Test
    void traineeDelete_shouldRemoveManagedEntity() {
        TraineeDaoImpl dao = inject(new TraineeDaoImpl());
        Trainee trainee = new Trainee();
        when(entityManager.contains(trainee)).thenReturn(true);

        dao.delete(trainee);

        verify(entityManager).remove(trainee);
    }

    @Test
    void traineeDelete_shouldMergeDetachedEntityFirst() {
        TraineeDaoImpl dao = inject(new TraineeDaoImpl());
        Trainee detached = new Trainee();
        Trainee managed = new Trainee();
        when(entityManager.contains(detached)).thenReturn(false);
        when(entityManager.merge(detached)).thenReturn(managed);

        dao.delete(detached);

        verify(entityManager).remove(same(managed));
    }

    @Test
    void traineeFindByUsername_shouldReturnFirstResult() {
        TraineeDaoImpl dao = inject(new TraineeDaoImpl());
        Trainee trainee = new Trainee();
        TypedQuery<Trainee> query = queryFor(Trainee.class);
        when(query.getResultStream()).thenReturn(Stream.of(trainee));

        assertEquals(Optional.of(trainee), dao.findByUsername("A.B"));
        verify(query).setParameter("username", "A.B");
    }

    @Test
    void traineeExistsByName_shouldReflectCount() {
        TraineeDaoImpl dao = inject(new TraineeDaoImpl());
        TypedQuery<Long> query = queryFor(Long.class);
        doReturn(1L, 0L).when(query).getSingleResult();

        assertTrue(dao.existsByFirstNameAndLastName("A", "B"));
        assertFalse(dao.existsByFirstNameAndLastName("A", "B"));
    }

    @Test
    void trainerSaveAndUpdate_shouldDelegateToEntityManager() {
        TrainerDaoImpl dao = inject(new TrainerDaoImpl());
        Trainer trainer = new Trainer();
        when(entityManager.merge(trainer)).thenReturn(trainer);

        assertSame(trainer, dao.save(trainer));
        assertSame(trainer, dao.update(trainer));
        verify(entityManager).persist(trainer);
    }

    @Test
    void trainerQueries_shouldReturnResults() {
        TrainerDaoImpl dao = inject(new TrainerDaoImpl());
        Trainer trainer = new Trainer();
        TypedQuery<Trainer> query = queryFor(Trainer.class);
        when(query.getResultStream()).thenReturn(Stream.of(trainer));
        when(query.getResultList()).thenReturn(List.of(trainer));

        assertEquals(Optional.of(trainer), dao.findByUsername("A.B"));
        assertEquals(1, dao.findNotAssignedToTrainee("C.D").size());
        assertEquals(1, dao.findByUsernames(Set.of("A.B")).size());
    }

    @Test
    void trainerFindByUsernames_shouldSkipQueryForEmptyInput() {
        TrainerDaoImpl dao = inject(new TrainerDaoImpl());

        assertTrue(dao.findByUsernames(Set.of()).isEmpty());
        assertTrue(dao.findByUsernames(null).isEmpty());
        verifyNoInteractions(entityManager);
    }

    @Test
    void trainerExistsByName_shouldReflectCount() {
        TrainerDaoImpl dao = inject(new TrainerDaoImpl());
        TypedQuery<Long> query = queryFor(Long.class);
        doReturn(2L, 0L).when(query).getSingleResult();

        assertTrue(dao.existsByFirstNameAndLastName("A", "B"));
        assertFalse(dao.existsByFirstNameAndLastName("A", "B"));
    }

    @Test
    void trainingSave_shouldPersist() {
        Training training = new Training();

        assertSame(training, inject(new TrainingDaoImpl()).save(training));
        verify(entityManager).persist(training);
    }

    @Test
    void traineeTrainings_shouldAddAllFilters() {
        TrainingDaoImpl dao = inject(new TrainingDaoImpl());
        TypedQuery<Training> query = queryFor(Training.class);
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 2, 1);

        dao.findTraineeTrainingsByCriteria("A.B", from, to, " John ", " Yoga ");

        verify(query).setParameter("fromDate", (Object) from);
        verify(query).setParameter("toDate", (Object) to);
        verify(query).setParameter("trainerName", (Object) "%John%");
        verify(query).setParameter("trainingTypeName", (Object) "Yoga");
    }

    @Test
    void traineeTrainings_shouldIgnoreBlankFilters() {
        TrainingDaoImpl dao = inject(new TrainingDaoImpl());
        queryFor(Training.class);
        ArgumentCaptor<String> jpql = ArgumentCaptor.forClass(String.class);

        dao.findTraineeTrainingsByCriteria("A.B", null, null, " ", " ");

        verify(entityManager).createQuery(jpql.capture(), eq(Training.class));
        assertFalse(jpql.getValue().contains("LIKE"));
        assertFalse(jpql.getValue().contains(":trainingTypeName"));
    }

    @Test
    void trainerTrainings_shouldAddAllFilters() {
        TrainingDaoImpl dao = inject(new TrainingDaoImpl());
        TypedQuery<Training> query = queryFor(Training.class);
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 2, 1);

        dao.findTrainerTrainingsByCriteria("A.B", from, to, "Ann");

        verify(query).setParameter("fromDate", (Object) from);
        verify(query).setParameter("toDate", (Object) to);
        verify(query).setParameter("traineeName", (Object) "%Ann%");
    }

    @Test
    void trainingTypeQueries_shouldReturnResults() {
        TrainingTypeDaoImpl dao = inject(new TrainingTypeDaoImpl());
        TrainingType type = new TrainingType(1L, "Yoga");
        TypedQuery<TrainingType> query = queryFor(TrainingType.class);
        when(entityManager.find(TrainingType.class, 1L)).thenReturn(type);
        when(query.getResultStream()).thenReturn(Stream.of(type));
        when(query.getResultList()).thenReturn(List.of(type));

        assertEquals(Optional.of(type), dao.findById(1L));
        assertEquals(Optional.of(type), dao.findByName("Yoga"));
        assertEquals(List.of(type), dao.findAll());
    }

    @Test
    void userQueries_shouldReturnResults() {
        UserDaoImpl dao = inject(new UserDaoImpl());
        User user = new User("A", "B", "A.B", "x", true);
        TypedQuery<User> userQuery = queryFor(User.class);
        TypedQuery<Long> countQuery = queryFor(Long.class);
        when(userQuery.getResultStream()).thenReturn(Stream.of(user));
        doReturn(1L).when(countQuery).getSingleResult();

        assertEquals(Optional.of(user), dao.findByUsername("A.B"));
        assertTrue(dao.existsByUsername("A.B"));
    }
}
