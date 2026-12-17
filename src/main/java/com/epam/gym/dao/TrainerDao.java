package com.epam.gym.dao;

import com.epam.gym.entity.Trainer;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrainerDao extends JpaRepository<Trainer, Long> {

    @Query("SELECT DISTINCT tr FROM Trainer tr " +
            "JOIN FETCH tr.user " +
            "JOIN FETCH tr.specialization " +
            "LEFT JOIN FETCH tr.trainees tee " +
            "LEFT JOIN FETCH tee.user " +
            "WHERE tr.user.username = :username")
    Optional<Trainer> findByUsername(@Param("username") String username);

    @Query("SELECT tr FROM Trainer tr " +
            "JOIN FETCH tr.user " +
            "JOIN FETCH tr.specialization " +
            "WHERE tr.user.isActive = true " +
            "AND tr.id NOT IN (" +
            "SELECT assignedTr.id FROM Trainee t JOIN t.trainers assignedTr " +
            "WHERE t.user.username = :traineeUsername)")
    List<Trainer> findNotAssignedToTrainee(@Param("traineeUsername") String traineeUsername);

    @Query("SELECT tr FROM Trainer tr " +
            "JOIN FETCH tr.user " +
            "JOIN FETCH tr.specialization " +
            "WHERE tr.user.username IN :usernames")
    List<Trainer> findByUsernames(@Param("usernames") Set<String> usernames);

    @Query("SELECT COUNT(t.id) > 0 FROM Trainer t " +
            "WHERE LOWER(t.user.firstName) = LOWER(:firstName) AND LOWER(t.user.lastName) = LOWER(:lastName)")
    boolean existsByFirstNameAndLastName(@Param("firstName") String firstName, @Param("lastName") String lastName);

    @Query("SELECT COUNT(t) FROM Trainer t WHERE t.user.isActive = true")
    long countActive();
}
