package com.school.auth.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.auth.entity.User;
import com.school.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("AuthController Spring Boot Integration Tests (JUnit 5 + AssertJ + H2)")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("End-to-end register & login persists BCrypt user and returns valid JWT")
    void registerAndLoginEndToEnd() throws Exception {
        User user = new User();
        user.setUsername("integration_teacher");
        user.setEmail("teacher.int@school.com");
        user.setPassword("Password@123");
        user.setRole("TEACHER");

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode regJson = objectMapper.readTree(regResult.getResponse().getContentAsString());
        assertThat(regJson.get("username").asText()).isEqualTo("integration_teacher");
        assertThat(regJson.get("password").asText()).startsWith("$2");

        AuthController.LoginRequest loginReq = new AuthController.LoginRequest();
        loginReq.setUsername("integration_teacher");
        loginReq.setPassword("Password@123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        assertThat(loginJson.get("token").asText()).isNotBlank().contains(".");
    }

    @Test
    @DisplayName("POST /api/auth/register returns 400 Bad Request on Bean Validation failure")
    void registerReturns400OnValidationFailure() throws Exception {
        User invalidUser = new User();
        invalidUser.setUsername("");
        invalidUser.setEmail("bad-email");
        invalidUser.setPassword("123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(400);
        assertThat(json.get("error").asText()).isEqualTo("Validation Failed");
    }
}
