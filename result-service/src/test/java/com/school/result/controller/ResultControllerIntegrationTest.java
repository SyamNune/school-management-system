package com.school.result.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.result.client.StudentClient;
import com.school.result.entity.Result;
import com.school.result.repository.ResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("ResultController Spring Boot Integration Tests (JUnit 5 + AssertJ + H2)")
class ResultControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ResultRepository resultRepository;

    @MockBean
    private StudentClient studentClient;

    @BeforeEach
    void cleanDb() {
        resultRepository.deleteAll();
    }

    @Test
    @DisplayName("End-to-end result creation calculates grade and aggregates summary")
    void createResultAndGetSummary() throws Exception {
        when(studentClient.getStudent(1L)).thenReturn(Map.of("studentId", 1L, "name", "Demo"));

        Result result = new Result(1L, "Mathematics", "FINAL", 92.0, 100.0, "2026", "Sem 1");
        MvcResult createRes = mockMvc.perform(post("/api/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(result)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode created = objectMapper.readTree(createRes.getResponse().getContentAsString());
        assertThat(created.get("grade").asText()).isEqualTo("A+");

        MvcResult summaryRes = mockMvc.perform(get("/api/results/student/1/summary"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode summary = objectMapper.readTree(summaryRes.getResponse().getContentAsString());
        assertThat(summary.get("totalSubjects").asInt()).isEqualTo(1);
        assertThat(summary.get("overallGrade").asText()).isEqualTo("A+");
    }

    @Test
    @DisplayName("POST /api/results returns 400 Bad Request on Bean Validation failure")
    void createResultReturns400OnValidationFailure() throws Exception {
        Result invalid = new Result();
        invalid.setStudentId(null);
        invalid.setSubject("");
        invalid.setMarks(null);

        MvcResult res = mockMvc.perform(post("/api/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(400);
        assertThat(json.get("error").asText()).isEqualTo("Validation Failed");
    }
}
