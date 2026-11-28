package com.school.report.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.report.client.AttendanceClient;
import com.school.report.client.ResultClient;
import com.school.report.client.StudentClient;
import com.school.report.repository.AcademicReportRepository;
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
@DisplayName("ReportController Spring Boot Integration Tests (JUnit 5 + AssertJ + H2)")
class ReportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AcademicReportRepository reportRepository;

    @MockBean
    private StudentClient studentClient;

    @MockBean
    private AttendanceClient attendanceClient;

    @MockBean
    private ResultClient resultClient;

    @BeforeEach
    void cleanDb() {
        reportRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /api/reports/generate aggregates 3 services and persists report")
    void generateReportEndToEnd() throws Exception {
        when(studentClient.getStudent(1L)).thenReturn(Map.of(
                "rollNumber", "STD-101", "name", "Alice", "className", "10th", "section", "A"
        ));
        when(attendanceClient.getStudentSummary(1L)).thenReturn(Map.of("attendancePercentage", 88.0));
        when(resultClient.getStudentSummary(1L)).thenReturn(Map.of("overallPercentage", 91.0, "overallGrade", "A+"));

        ReportController.GenerateReportRequest req = new ReportController.GenerateReportRequest();
        req.setStudentId(1L);
        req.setAcademicYear("2026-2027");
        req.setSemester("Sem 1");

        MvcResult res = mockMvc.perform(post("/api/reports/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(json.get("reportId").asLong()).isPositive();
        assertThat(json.get("examEligibility").asText()).isEqualTo("ELIGIBLE");
        assertThat(json.get("academicStanding").asText()).isEqualTo("MERIT_SCHOLARSHIP");

        MvcResult listRes = mockMvc.perform(get("/api/reports/student/1"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode listJson = objectMapper.readTree(listRes.getResponse().getContentAsString());
        assertThat(listJson.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("POST /api/reports/generate returns 400 Bad Request on Bean Validation failure")
    void generateReportValidationFailure() throws Exception {
        ReportController.GenerateReportRequest invalid = new ReportController.GenerateReportRequest();
        invalid.setStudentId(null);
        invalid.setAcademicYear("");
        invalid.setSemester("");

        MvcResult res = mockMvc.perform(post("/api/reports/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(json.get("status").asInt()).isEqualTo(400);
        assertThat(json.get("error").asText()).isEqualTo("Validation Failed");
    }
}
