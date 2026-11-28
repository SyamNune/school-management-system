package com.school.student.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.student.entity.Student;
import com.school.student.repository.StudentRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("StudentController Spring Boot Integration Tests (JUnit 5 + AssertJ + H2)")
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDb() {
        studentRepository.deleteAll();
    }

    @Test
    @DisplayName("End-to-end POST & GET /api/students persists to DB and retrieves accurately")
    void createAndRetrieveStudentIntegration() throws Exception {
        Student student = new Student();
        student.setRollNumber("INT-101");
        student.setName("Integration Student");
        student.setClassName("10th");
        student.setSection("A");
        student.setEmail("int.student@school.com");

        MvcResult createRes = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createRes.getResponse().getContentAsString());
        long id = createdJson.get("studentId").asLong();
        assertThat(id).isPositive();
        assertThat(createdJson.get("rollNumber").asText()).isEqualTo("INT-101");

        MvcResult getRes = mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode fetchedJson = objectMapper.readTree(getRes.getResponse().getContentAsString());
        assertThat(fetchedJson.get("name").asText()).isEqualTo("Integration Student");
    }

    @Test
    @DisplayName("POST /api/students returns 400 Bad Request on Bean Validation failure")
    void createStudentReturns400OnValidationFailure() throws Exception {
        Student invalid = new Student();
        invalid.setRollNumber("");
        invalid.setName("");
        invalid.setEmail("not-an-email");

        MvcResult res = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(400);
        assertThat(json.get("error").asText()).isEqualTo("Validation Failed");
    }
}
