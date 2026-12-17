package com.epam.gym.dao;

import com.epam.gym.entity.TrainingType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrainingTypeDao extends JpaRepository<TrainingType, Long> {

    @Query("SELECT tt FROM TrainingType tt WHERE tt.trainingTypeName = :name")
    Optional<TrainingType> findByName(@Param("name") String name);
}
