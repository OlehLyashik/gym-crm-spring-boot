package com.epam.gym.dao.impl;

import com.epam.gym.dao.TrainerDao;
import com.epam.gym.entity.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class TrainerDaoImpl implements TrainerDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Trainer save(Trainer trainer) {
        entityManager.persist(trainer);
        return trainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        return entityManager.merge(trainer);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return entityManager.createQuery("SELECT DISTINCT tr FROM Trainer tr " +
                        "JOIN FETCH tr.user " +
                        "JOIN FETCH tr.specialization " +
                        "LEFT JOIN FETCH tr.trainees tee " +
                        "LEFT JOIN FETCH tee.user " +
                        "WHERE tr.user.username = :username", Trainer.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Trainer> findNotAssignedToTrainee(String traineeUsername) {
        String jpql = "SELECT tr FROM Trainer tr " +
                "JOIN FETCH tr.user " +
                "JOIN FETCH tr.specialization " +
                "WHERE tr.user.isActive = true " +
                "AND tr.id NOT IN (" +
                "    SELECT assignedTr.id FROM Trainee t " +
                "    JOIN t.trainers assignedTr " +
                "    WHERE t.user.username = :traineeUsername" +
                ")";
        return entityManager.createQuery(jpql, Trainer.class)
                .setParameter("traineeUsername", traineeUsername)
                .getResultList();
    }

    @Override
    public List<Trainer> findByUsernames(Set<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Collections.emptyList();
        }
        return entityManager.createQuery("SELECT tr FROM Trainer tr " +
                        "JOIN FETCH tr.user " +
                        "JOIN FETCH tr.specialization " +
                        "WHERE tr.user.username IN :usernames", Trainer.class)
                .setParameter("usernames", usernames)
                .getResultList();
    }

    @Override
    public boolean existsByFirstNameAndLastName(String firstName, String lastName) {
        Long count = entityManager.createQuery(
                        "select count(t.id) from Trainer t where lower(t.user.firstName) = lower(:firstName) and lower(t.user.lastName) = lower(:lastName)",
                        Long.class
                )
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
                .getSingleResult();
        return count != null && count > 0;
    }
}
