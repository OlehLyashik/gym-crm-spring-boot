package com.epam.gym;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
@ActiveProfiles("local")
class GymCrmApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void actuatorHealthAndPrometheusEndpointsShouldBeExposed() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.gymDatabase.status").value("UP"))
                .andExpect(jsonPath("$.components.gymUsers.status").value("UP"));

        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("gym_trainee_registrations_total")));
    }

    @Test
    void registeredTraineeShouldAuthenticateAndReadOwnData() throws Exception {
        String body = mockMvc.perform(post("/api/v1/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Flow\",\"lastName\":\"Check\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String username = JsonPath.read(body, "$.username");
        String password = JsonPath.read(body, "$.password");

        String base = "/api/v1/trainees/" + username;
        for (String url : new String[]{base, base + "/unassigned-trainers", base + "/trainings", "/api/v1/training-types"}) {
            mockMvc.perform(get(url).with(httpBasicHeader(username, password)))
                    .andExpect(status().isOk());
        }
        mockMvc.perform(get(base))
                .andExpect(status().isUnauthorized());
    }

    private static RequestPostProcessor httpBasicHeader(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return request -> {
            request.addHeader("Authorization", "Basic " + token);
            return request;
        };
    }
}
