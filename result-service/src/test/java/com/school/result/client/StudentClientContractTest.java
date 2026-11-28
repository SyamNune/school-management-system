package com.school.result.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.result.entity.Result;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("StudentClient OpenFeign Contract Tests (JUnit 5 + AssertJ + Spring Boot Test)")
class StudentClientContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentClient studentClient;

    @Test
    @DisplayName("Contract: StudentClient targets STUDENT-SERVICE and maps GET /api/students/{id}")
    void studentClientFeignContractMetadata() throws NoSuchMethodException {
        FeignClient feignAnnotation = StudentClient.class.getAnnotation(FeignClient.class);
        assertThat(feignAnnotation).isNotNull();
        assertThat(feignAnnotation.name()).isEqualTo("STUDENT-SERVICE");

        Method getStudentMethod = StudentClient.class.getMethod("getStudent", Long.class);
        GetMapping mapping = getStudentMethod.getAnnotation(GetMapping.class);
        assertThat(mapping).isNotNull();
        assertThat(mapping.value()).containsExactly("/api/students/{id}");
    }

    @Test
    @DisplayName("Contract: 404 from STUDENT-SERVICE maps to 404 Not Found in Result Service")
    void studentNotFoundContractReturns404() throws Exception {
        Request dummyReq = Request.create(Request.HttpMethod.GET, "/api/students/999",
                Collections.emptyMap(), null, StandardCharsets.UTF_8, null);
        when(studentClient.getStudent(999L))
                .thenThrow(new FeignException.NotFound("Not Found", dummyReq, null, null));

        Result req = new Result(999L, "Physics", "FINAL", 85.0, 100.0, "2026", "Sem 1");
        MvcResult result = mockMvc.perform(post("/api/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(404);
        assertThat(json.get("message").asText()).contains("999");
    }

    @Test
    @DisplayName("Contract: 503 from STUDENT-SERVICE maps to 503 Service Unavailable in Result Service")
    void studentServiceDownContractReturns503() throws Exception {
        Request dummyReq = Request.create(Request.HttpMethod.GET, "/api/students/1",
                Collections.emptyMap(), null, StandardCharsets.UTF_8, null);
        when(studentClient.getStudent(1L))
                .thenThrow(new FeignException.ServiceUnavailable("Service Unavailable", dummyReq, null, null));

        Result req = new Result(1L, "Physics", "FINAL", 85.0, 100.0, "2026", "Sem 1");
        MvcResult result = mockMvc.perform(post("/api/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isServiceUnavailable())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(503);
        assertThat(json.get("error").asText()).isEqualTo("Inter-Service Communication Error");
    }

    @Test
    @DisplayName("Contract: 200 OK from STUDENT-SERVICE allows result creation and grade calculation")
    void studentExistsContractAllowsCreation() throws Exception {
        when(studentClient.getStudent(1L))
                .thenReturn(Map.of("studentId", 1L, "rollNumber", "STD-101", "name", "Alice"));

        Result req = new Result(1L, "Physics", "FINAL", 85.0, 100.0, "2026", "Sem 1");
        MvcResult result = mockMvc.perform(post("/api/results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("grade").asText()).isEqualTo("A");
    }
}
