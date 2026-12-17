package com.epam.gym;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:gym_api_flow;DB_CLOSE_DELAY=-1;MODE=MySQL")
@AutoConfigureMockMvc
@ActiveProfiles("local")
class GymApiFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullTraineeAndTrainerLifecycle() throws Exception {
        JsonNode trainee = register("/api/v1/trainees",
                Map.of("firstName", "Flow", "lastName", "Trainee", "address", "Kyiv"), 201);
        JsonNode trainer = register("/api/v1/trainers",
                Map.of("firstName", "Flow", "lastName", "Trainer", "specializationId", 1), 201);
        String tee = trainee.get("username").asText();
        String teePass = trainee.get("password").asText();
        String tnr = trainer.get("username").asText();
        String tnrPass = trainer.get("password").asText();

        mockMvc.perform(auth(get("/api/v1/auth/login"), tee, teePass)).andExpect(status().isOk());
        mockMvc.perform(auth(get("/api/v1/training-types"), tee, teePass))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));

        mockMvc.perform(auth(get("/api/v1/trainees/{u}/unassigned-trainers", tee), tee, teePass))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value(tnr));
        mockMvc.perform(json(auth(put("/api/v1/trainees/{u}/trainers", tee), tee, teePass),
                        Map.of("traineeUsername", tee, "trainerUsernames", List.of(tnr))))
                .andExpect(status().isOk());
        mockMvc.perform(json(auth(put("/api/v1/trainees/{u}/trainers", tee), tee, teePass),
                        Map.of("traineeUsername", tee, "trainerUsernames", List.of("No.Body"))))
                .andExpect(status().isNotFound());

        mockMvc.perform(json(auth(post("/api/v1/trainings"), tee, teePass),
                        Map.of("traineeUsername", tee, "trainerUsername", tnr, "trainingName", "Cardio",
                                "trainingDate", "2026-12-14", "trainingDuration", 60)))
                .andExpect(status().isOk());

        mockMvc.perform(auth(get("/api/v1/trainees/{u}/trainings", tee), tee, teePass)
                        .param("periodFrom", "2026-12-01").param("periodTo", "2026-12-31")
                        .param("trainerName", "Flow").param("trainingType", "Fitness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Cardio"));
        mockMvc.perform(auth(get("/api/v1/trainers/{u}/trainings", tnr), tnr, tnrPass)
                        .param("periodFrom", "2026-12-01").param("periodTo", "2026-12-31")
                        .param("traineeName", "Flow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Cardio"));

        mockMvc.perform(auth(get("/api/v1/trainees/{u}", tee), tee, teePass))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainers[0].username").value(tnr));
        mockMvc.perform(auth(get("/api/v1/trainers/{u}", tnr), tnr, tnrPass))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainees[0].username").value(tee));

        mockMvc.perform(json(auth(put("/api/v1/trainees/{u}", tee), tee, teePass),
                        Map.of("username", tee, "firstName", "Flow", "lastName", "Updated", "isActive", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Updated"));
        mockMvc.perform(json(auth(put("/api/v1/trainers/{u}", tnr), tnr, tnrPass),
                        Map.of("username", tnr, "firstName", "Flow", "lastName", "Coach", "isActive", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Coach"));

        mockMvc.perform(json(auth(put("/api/v1/auth/login"), tee, teePass),
                        Map.of("username", tee, "oldPassword", teePass, "newPassword", "newSecret1")))
                .andExpect(status().isOk());
        mockMvc.perform(auth(get("/api/v1/auth/login"), tee, teePass)).andExpect(status().isUnauthorized());

        mockMvc.perform(json(auth(patch("/api/v1/trainers/{u}/status", tnr), tnr, tnrPass),
                        Map.of("username", tnr, "isActive", false)))
                .andExpect(status().isOk());
        mockMvc.perform(json(auth(patch("/api/v1/trainees/{u}/status", tee), tee, "newSecret1"),
                        Map.of("username", tee, "isActive", true)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(auth(delete("/api/v1/trainees/{u}", tee), tee, "newSecret1")).andExpect(status().isOk());
        mockMvc.perform(auth(get("/api/v1/auth/login"), tee, "newSecret1")).andExpect(status().isUnauthorized());
    }

    @Test
    void errorsShouldBeMappedToProperStatuses() throws Exception {
        mockMvc.perform(get("/no-such-page")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/auth/login")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/v1/training-types")).andExpect(status().isMethodNotAllowed());
        mockMvc.perform(post("/api/v1/trainees").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
        mockMvc.perform(json(post("/api/v1/trainees"), Map.of("firstName", "", "lastName", "")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/training-types").header(HttpHeaders.AUTHORIZATION, "Bearer token"))
                .andExpect(status().isUnauthorized());
    }

    private JsonNode register(String url, Map<String, Object> body, int expectedStatus) throws Exception {
        String response = mockMvc.perform(json(post(url), body))
                .andExpect(status().isCreated())
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response);
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request, String user, String password) {
        return request.headers(basic(user, password));
    }

    private HttpHeaders basic(String user, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(user, password);
        return headers;
    }
}