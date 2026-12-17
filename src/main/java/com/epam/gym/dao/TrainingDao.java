package com.epam.gym.dao;

import com.epam.gym.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingDao extends JpaRepository<Training, Long>, TrainingSearchDao {
}
