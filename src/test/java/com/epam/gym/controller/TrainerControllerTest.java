package com.epam.gym.controller;

import com.epam.gym.dto.request.ActivateUserRequest;
import com.epam.gym.dto.request.TrainerRegistrationRequest;
import com.epam.gym.dto.request.UpdateTrainerProfileRequest;
import com.epam.gym.dto.response.*;
import com.epam.gym.exception.GlobalExceptionHandler;
import com.epam.gym.facade.TrainerFacade;
import com.epam.gym.security.AuthCredentialsArgumentResolver;
import com.epam.gym.service.TrainerService;
import com.epam.gym.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;
    private TrainerController trainerController;

    private String authHeader() {
        return "Basic " + Base64.getEncoder().encodeToString("John.Doe:pass".getBytes(StandardCharsets.UTF_8));
    }

    @BeforeEach
    void setUp() {
        trainerController = new TrainerController(new TrainerFacade(trainerService, trainingService));
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mockMvc = MockMvcBuilders.standaloneSetup(trainerController)
                .setCustomArgumentResolvers(new AuthCredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void allTrainerEndpoints_shouldReturnExpectedStatuses() throws Exception {
        when(trainerService.createProfile(any())).thenReturn(new CredentialsResponse("John.Doe", "Pass123456"));
        mockMvc.perform(post("/api/v1/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TrainerRegistrationRequest("John", "Doe", 1L))))
                .andExpect(status().isCreated());

        when(trainerService.getByUsername("John.Doe", "pass", "John.Doe"))
                .thenReturn(new TrainerProfileResponse("John", "Doe", 1L, "Fitness", true, List.of()));
        mockMvc.perform(get("/api/v1/trainers/John.Doe").header("Authorization", authHeader()))
                .andExpect(status().isOk());

        UpdateTrainerProfileRequest upd = new UpdateTrainerProfileRequest("John.Doe", "John", "Smith", 1L, true);
        when(trainerService.updateProfile("John.Doe", "pass", upd))
                .thenReturn(new UpdateTrainerProfileResponse("John.Doe", "John", "Smith", 1L, "Fitness", true, List.of()));
        mockMvc.perform(put("/api/v1/trainers/John.Doe")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(upd)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/trainers/John.Doe/trainings").header("Authorization", authHeader()))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/trainers/John.Doe/status")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActivateUserRequest("John.Doe", false))))
                .andExpect(status().isOk());
    }
}
