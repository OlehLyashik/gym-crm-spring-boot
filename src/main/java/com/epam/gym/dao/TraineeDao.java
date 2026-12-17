package com.epam.gym.dao;

import com.epam.gym.entity.Trainee;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TraineeDao extends JpaRepository<Trainee, Long> {

    @Query("SELECT DISTINCT t FROM Trainee t " +
            "JOIN FETCH t.user " +
            "LEFT JOIN FETCH t.trainers tr " +
            "LEFT JOIN FETCH tr.user " +
            "LEFT JOIN FETCH tr.specialization " +
            "WHERE t.user.username = :username")
    Optional<Trainee> findByUsername(@Param("username") String username);

    @Query("SELECT COUNT(t.id) > 0 FROM Trainee t " +
            "WHERE LOWER(t.user.firstName) = LOWER(:firstName) AND LOWER(t.user.lastName) = LOWER(:lastName)")
    boolean existsByFirstNameAndLastName(@Param("firstName") String firstName, @Param("lastName") String lastName);

    @Query("SELECT COUNT(t) FROM Trainee t WHERE t.user.isActive = true")
    long countActive();
}
