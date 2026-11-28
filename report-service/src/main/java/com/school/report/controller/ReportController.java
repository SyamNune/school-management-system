package com.school.report.controller;

import com.school.report.entity.AcademicReport;
import com.school.report.service.ReportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public AcademicReport generate(@Valid @RequestBody GenerateReportRequest request) {
        return service.generateAndSaveReport(
                request.getStudentId(),
                request.getAcademicYear(),
                request.getSemester()
        );
    }

    @GetMapping("/eligibility/{studentId}")
    public AcademicReport checkEligibility(@PathVariable Long studentId) {
        return service.previewEligibility(studentId);
    }

    @GetMapping("/{id}")
    public AcademicReport get(@PathVariable Long id) {
        return service.getReport(id);
    }

    @GetMapping("/student/{studentId}")
    public List<AcademicReport> getByStudent(@PathVariable Long studentId) {
        return service.getReportsByStudent(studentId);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteReport(id);
        return "Academic report deleted successfully";
    }

    public static class GenerateReportRequest {
        @NotNull(message = "Student ID cannot be null")
        private Long studentId;

        @NotBlank(message = "Academic year cannot be blank")
        private String academicYear;

        @NotBlank(message = "Semester cannot be blank")
        private String semester;

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getAcademicYear() {
            return academicYear;
        }

        public void setAcademicYear(String academicYear) {
            this.academicYear = academicYear;
        }

        public String getSemester() {
            return semester;
        }

        public void setSemester(String semester) {
            this.semester = semester;
        }
    }
}
