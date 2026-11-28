package com.school.attendance.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.attendance.client.StudentClient;
import com.school.attendance.entity.Attendance;
import com.school.attendance.repository.AttendanceRepository;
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
@DisplayName("AttendanceController Spring Boot Integration Tests (JUnit 5 + AssertJ + H2)")
class AttendanceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @MockBean
    private StudentClient studentClient;

    @BeforeEach
    void cleanDb() {
        attendanceRepository.deleteAll();
    }

    @Test
    @DisplayName("End-to-end attendance marking and percentage summary calculation")
    void markAttendanceAndGetSummary() throws Exception {
        when(studentClient.getStudent(1L)).thenReturn(Map.of("studentId", 1L, "name", "Demo"));

        Attendance present = new Attendance(1L, "2026-11-28", "PRESENT", "On time");
        MvcResult res1 = mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(present)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode created = objectMapper.readTree(res1.getResponse().getContentAsString());
        assertThat(created.get("attendanceId").asLong()).isPositive();

        MvcResult summaryRes = mockMvc.perform(get("/api/attendance/student/1/summary"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode summary = objectMapper.readTree(summaryRes.getResponse().getContentAsString());
        assertThat(summary.get("totalDays").asInt()).isEqualTo(1);
        assertThat(summary.get("attendancePercentage").asDouble()).isEqualTo(100.0);
    }

    @Test
    @DisplayName("POST /api/attendance returns 400 Bad Request on Bean Validation failure")
    void createAttendanceReturns400OnValidationFailure() throws Exception {
        Attendance invalid = new Attendance();
        invalid.setStudentId(null);
        invalid.setDate("");
        invalid.setStatus("");

        MvcResult res = mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(400);
        assertThat(json.get("error").asText()).isEqualTo("Validation Failed");
    }
}
