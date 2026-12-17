package com.epam.gym.controller;

import com.epam.gym.dto.request.ActivateUserRequest;
import com.epam.gym.dto.request.TraineeRegistrationRequest;
import com.epam.gym.dto.request.UpdateTraineeProfileRequest;
import com.epam.gym.dto.request.UpdateTraineeTrainersRequest;
import com.epam.gym.dto.response.*;
import com.epam.gym.exception.GlobalExceptionHandler;
import com.epam.gym.facade.TraineeFacade;
import com.epam.gym.security.AuthCredentialsArgumentResolver;
import com.epam.gym.service.TraineeService;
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
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private TrainingService trainingService;
    private TraineeController traineeController;

    private String authHeader() {
        return "Basic " + Base64.getEncoder().encodeToString("Oleh.Liashyk:pass".getBytes(StandardCharsets.UTF_8));
    }

    @BeforeEach
    void setUp() {
        traineeController = new TraineeController(new TraineeFacade(traineeService, trainerService, trainingService));
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mockMvc = MockMvcBuilders.standaloneSetup(traineeController)
                .setCustomArgumentResolvers(new AuthCredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void allTraineeEndpoints_shouldReturn200() throws Exception {
        TraineeRegistrationRequest regReq = new TraineeRegistrationRequest("Oleh", "Liashyk", LocalDate.of(1992, 1, 1), "Varash");
        when(traineeService.createProfile(any())).thenReturn(new CredentialsResponse("Oleh.Liashyk", "Pass123456"));

        mockMvc.perform(post("/api/v1/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Oleh.Liashyk"));

        when(traineeService.getByUsername("Oleh.Liashyk", "pass", "Oleh.Liashyk"))
                .thenReturn(new TraineeProfileResponse("Oleh", "Liashyk", null, "Varash", true, List.of()));
        mockMvc.perform(get("/api/v1/trainees/Oleh.Liashyk").header("Authorization", authHeader()))
                .andExpect(status().isOk());

        UpdateTraineeProfileRequest updReq = new UpdateTraineeProfileRequest("Oleh.Liashyk", "Oleh", "Liashyk", null, "Kyiv", true);
        when(traineeService.updateProfile("Oleh.Liashyk", "pass", updReq))
                .thenReturn(new UpdateTraineeProfileResponse("Oleh.Liashyk", "Oleh", "Liashyk", null, "Kyiv", true, List.of()));
        mockMvc.perform(put("/api/v1/trainees/Oleh.Liashyk")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updReq)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/trainees/Oleh.Liashyk/unassigned-trainers").header("Authorization", authHeader()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/trainees/Oleh.Liashyk/trainers")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateTraineeTrainersRequest("Oleh.Liashyk", List.of()))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/trainees/Oleh.Liashyk/trainings").header("Authorization", authHeader()))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/trainees/Oleh.Liashyk/status")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActivateUserRequest("Oleh.Liashyk", false))))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/trainees/Oleh.Liashyk").header("Authorization", authHeader()))
                .andExpect(status().isOk());
    }
}
