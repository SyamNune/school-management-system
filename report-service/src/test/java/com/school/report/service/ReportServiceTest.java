package com.school.report.service;

import com.school.report.client.AttendanceClient;
import com.school.report.client.ResultClient;
import com.school.report.client.StudentClient;
import com.school.report.entity.AcademicReport;
import com.school.report.repository.AcademicReportRepository;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService Unit Tests (JUnit 5 + Mockito + AssertJ)")
class ReportServiceTest {

    @Mock
    private AcademicReportRepository repository;

    @Mock
    private StudentClient studentClient;

    @Mock
    private AttendanceClient attendanceClient;

    @Mock
    private ResultClient resultClient;

    @InjectMocks
    private ReportService service;

    @Test
    @DisplayName("Should grant ELIGIBLE and MERIT_SCHOLARSHIP when attendance >= 85% and marks >= 85%")
    void generateReportMeritScholarship() {
        when(studentClient.getStudent(1L)).thenReturn(Map.of(
                "rollNumber", "STD-101", "name", "Alice", "className", "10th", "section", "A"
        ));
        when(attendanceClient.getStudentSummary(1L)).thenReturn(Map.of("attendancePercentage", 92.0));
        when(resultClient.getStudentSummary(1L)).thenReturn(Map.of("overallPercentage", 90.0, "overallGrade", "A+"));
        when(repository.save(any(AcademicReport.class))).thenAnswer(inv -> inv.getArgument(0));

        AcademicReport report = service.generateAndSaveReport(1L, "2026-2027", "Sem 1");

        assertThat(report.getExamEligibility()).isEqualTo("ELIGIBLE");
        assertThat(report.getAcademicStanding()).isEqualTo("MERIT_SCHOLARSHIP");
        assertThat(report.getOverallGrade()).isEqualTo("A+");
        verify(repository, times(1)).save(any(AcademicReport.class));
    }

    @Test
    @DisplayName("Should mark DETAINED and AT_RISK when attendance < 75%")
    void generateReportDetainedOnLowAttendance() {
        when(studentClient.getStudent(2L)).thenReturn(Map.of(
                "rollNumber", "STD-102", "name", "Bob", "className", "10th", "section", "B"
        ));
        when(attendanceClient.getStudentSummary(2L)).thenReturn(Map.of("attendancePercentage", 62.5));
        when(resultClient.getStudentSummary(2L)).thenReturn(Map.of("overallPercentage", 78.0, "overallGrade", "B+"));
        when(repository.save(any(AcademicReport.class))).thenAnswer(inv -> inv.getArgument(0));

        AcademicReport report = service.generateAndSaveReport(2L, "2026-2027", "Sem 1");

        assertThat(report.getExamEligibility()).isEqualTo("DETAINED");
        assertThat(report.getAcademicStanding()).isEqualTo("AT_RISK");
    }

    @Test
    @DisplayName("Should throw not found when student does not exist in STUDENT-SERVICE")
    void generateReportStudentNotFound() {
        when(studentClient.getStudent(999L)).thenThrow(mock(FeignException.NotFound.class));

        assertThatThrownBy(() -> service.generateAndSaveReport(999L, "2026-2027", "Sem 1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Student with ID 999 not found");

        verify(repository, never()).save(any());
    }
}
