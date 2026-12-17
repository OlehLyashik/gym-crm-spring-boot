package com.epam.gym.config;

import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.entity.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class TrainingTypeDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TrainingTypeDataInitializer.class);

    private static final List<String> DEFAULT_TYPES = List.of(
            "Fitness", "Yoga", "Zumba", "Stretching", "Resistance"
    );

    private final TrainingTypeDao trainingTypeDao;

    public TrainingTypeDataInitializer(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (String typeName : DEFAULT_TYPES) {
            if (trainingTypeDao.findByName(typeName).isEmpty()) {
                trainingTypeDao.save(new TrainingType(null, typeName));
            }
        }
        log.info("Training types verified/seeded ({} default entries)", DEFAULT_TYPES.size());
    }
}
