package com.epam.gym.facade;

import com.epam.gym.dto.request.TrainerRegistrationRequest;
import com.epam.gym.dto.request.UpdateTrainerProfileRequest;
import com.epam.gym.dto.response.CredentialsResponse;
import com.epam.gym.dto.response.TrainerProfileResponse;
import com.epam.gym.dto.response.TrainerTrainingResponse;
import com.epam.gym.dto.response.UpdateTrainerProfileResponse;
import com.epam.gym.service.TrainerService;
import com.epam.gym.service.TrainingService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** Single entry point of the trainer web layer. */
@Component
public class TrainerFacade {

    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public TrainerFacade(TrainerService trainerService, TrainingService trainingService) {
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public CredentialsResponse createProfile(TrainerRegistrationRequest request) {
        return trainerService.createProfile(request);
    }

    public TrainerProfileResponse getByUsername(String authUsername, String authPassword, String targetUsername) {
        return trainerService.getByUsername(authUsername, authPassword, targetUsername);
    }

    public UpdateTrainerProfileResponse updateProfile(String authUsername, String authPassword, UpdateTrainerProfileRequest request) {
        return trainerService.updateProfile(authUsername, authPassword, request);
    }

    public List<TrainerTrainingResponse> getTrainerTrainings(String authUsername, String authPassword, String targetUsername, LocalDate periodFrom, LocalDate periodTo, String traineeName) {
        return trainingService.getTrainerTrainings(authUsername, authPassword, targetUsername, periodFrom, periodTo, traineeName);
    }

    public void activateOrDeactivate(String authUsername, String authPassword, String targetUsername, boolean active) {
        trainerService.activateOrDeactivate(authUsername, authPassword, targetUsername, active);
    }
}
