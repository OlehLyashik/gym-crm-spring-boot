package com.epam.gym.config;

import com.epam.gym.entity.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (String typeName : DEFAULT_TYPES) {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(t.id) FROM TrainingType t WHERE t.trainingTypeName = :name",
                            Long.class)
                    .setParameter("name", typeName)
                    .getSingleResult();
            if (count == null || count == 0L) {
                entityManager.persist(new TrainingType(null, typeName));
            }
        }
        log.info("Training types verified/seeded ({} default entries)", DEFAULT_TYPES.size());
    }
}
