package com.epam.gym.dao.impl;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.entity.Trainee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TraineeDaoImpl implements TraineeDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Trainee save(Trainee trainee) {
        entityManager.persist(trainee);
        return trainee;
    }

    @Override
    public Trainee update(Trainee trainee) {
        return entityManager.merge(trainee);
    }

    @Override
    public void delete(Trainee trainee) {
        Trainee managed = entityManager.contains(trainee) ? trainee : entityManager.merge(trainee);
        entityManager.remove(managed);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return entityManager.createQuery("SELECT DISTINCT t FROM Trainee t " +
                        "JOIN FETCH t.user " +
                        "LEFT JOIN FETCH t.trainers tr " +
                        "LEFT JOIN FETCH tr.user " +
                        "LEFT JOIN FETCH tr.specialization " +
                        "WHERE t.user.username = :username", Trainee.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existsByFirstNameAndLastName(String firstName, String lastName) {
        Long count = entityManager.createQuery(
                        "select count(t.id) from Trainee t where lower(t.user.firstName) = lower(:firstName) and lower(t.user.lastName) = lower(:lastName)",
                        Long.class
                )
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
                .getSingleResult();
        return count != null && count > 0;
    }
}
