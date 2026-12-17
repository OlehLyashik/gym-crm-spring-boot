package com.epam.gym.controller;

import com.epam.gym.dto.request.AddTrainingRequest;
import com.epam.gym.dto.response.TrainingTypeResponse;
import com.epam.gym.exception.GlobalExceptionHandler;
import com.epam.gym.security.AuthCredentialsArgumentResolver;
import com.epam.gym.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock private TrainingService trainingService;
    @InjectMocks private TrainingController trainingController;

    private String authHeader() {
        return "Basic " + Base64.getEncoder().encodeToString("Oleh.Liashyk:pass".getBytes(StandardCharsets.UTF_8));
    }

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mockMvc = MockMvcBuilders.standaloneSetup(trainingController)
                .setCustomArgumentResolvers(new AuthCredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void trainingEndpoints_shouldReturn200() throws Exception {
        AddTrainingRequest req = new AddTrainingRequest("Oleh.Liashyk", "John.Doe", "Strength", LocalDate.of(2026, 12, 4), 60);
        mockMvc.perform(post("/api/v1/trainings")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        when(trainingService.getAllTrainingTypes("Oleh.Liashyk", "pass")).thenReturn(List.of(new TrainingTypeResponse(1L, "Fitness")));
        mockMvc.perform(get("/api/v1/training-types").header("Authorization", authHeader()))
                .andExpect(status().isOk());
    }
}
