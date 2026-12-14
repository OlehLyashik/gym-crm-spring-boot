package com.epam.gym.dao.impl;

import com.epam.gym.dao.TrainingDao;
import com.epam.gym.entity.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class TrainingDaoImpl implements TrainingDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Training save(Training training) {
        entityManager.persist(training);
        return training;
    }

    @Override
    public List<Training> findTraineeTrainingsByCriteria(
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerName,
            String trainingTypeName
    ) {
        StringBuilder jpql = new StringBuilder(
                "SELECT tr FROM Training tr " +
                "JOIN FETCH tr.trainee tee " +
                "JOIN FETCH tee.user " +
                "JOIN FETCH tr.trainer tnr " +
                "JOIN FETCH tnr.user " +
                "JOIN FETCH tr.trainingType tt " +
                "WHERE tee.user.username = :traineeUsername"
        );

        Map<String, Object> params = new HashMap<>();
        params.put("traineeUsername", traineeUsername);

        if (fromDate != null) {
            jpql.append(" AND tr.trainingDate >= :fromDate");
            params.put("fromDate", fromDate);
        }
        if (toDate != null) {
            jpql.append(" AND tr.trainingDate <= :toDate");
            params.put("toDate", toDate);
        }
        if (trainerName != null && !trainerName.isBlank()) {
            jpql.append(" AND (LOWER(tnr.user.firstName) LIKE LOWER(:trainerName) " +
                    "OR LOWER(tnr.user.lastName) LIKE LOWER(:trainerName) " +
                    "OR LOWER(CONCAT(tnr.user.firstName, ' ', tnr.user.lastName)) LIKE LOWER(:trainerName) " +
                    "OR LOWER(tnr.user.username) LIKE LOWER(:trainerName))");
            params.put("trainerName", "%" + trainerName.trim() + "%");
        }
        if (trainingTypeName != null && !trainingTypeName.isBlank()) {
            jpql.append(" AND LOWER(tt.trainingTypeName) = LOWER(:trainingTypeName)");
            params.put("trainingTypeName", trainingTypeName.trim());
        }

        TypedQuery<Training> query = entityManager.createQuery(jpql.toString(), Training.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    @Override
    public List<Training> findTrainerTrainingsByCriteria(
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeName
    ) {
        StringBuilder jpql = new StringBuilder(
                "SELECT tr FROM Training tr " +
                "JOIN FETCH tr.trainee tee " +
                "JOIN FETCH tee.user " +
                "JOIN FETCH tr.trainer tnr " +
                "JOIN FETCH tnr.user " +
                "JOIN FETCH tr.trainingType tt " +
                "WHERE tnr.user.username = :trainerUsername"
        );

        Map<String, Object> params = new HashMap<>();
        params.put("trainerUsername", trainerUsername);

        if (fromDate != null) {
            jpql.append(" AND tr.trainingDate >= :fromDate");
            params.put("fromDate", fromDate);
        }
        if (toDate != null) {
            jpql.append(" AND tr.trainingDate <= :toDate");
            params.put("toDate", toDate);
        }
        if (traineeName != null && !traineeName.isBlank()) {
            jpql.append(" AND (LOWER(tee.user.firstName) LIKE LOWER(:traineeName) " +
                    "OR LOWER(tee.user.lastName) LIKE LOWER(:traineeName) " +
                    "OR LOWER(CONCAT(tee.user.firstName, ' ', tee.user.lastName)) LIKE LOWER(:traineeName) " +
                    "OR LOWER(tee.user.username) LIKE LOWER(:traineeName))");
            params.put("traineeName", "%" + traineeName.trim() + "%");
        }

        TypedQuery<Training> query = entityManager.createQuery(jpql.toString(), Training.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }
}
