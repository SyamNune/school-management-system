package com.school.report.service;

import com.school.report.client.AttendanceClient;
import com.school.report.client.ResultClient;
import com.school.report.client.StudentClient;
import com.school.report.entity.AcademicReport;
import com.school.report.repository.AcademicReportRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final AcademicReportRepository repository;
    private final StudentClient studentClient;
    private final AttendanceClient attendanceClient;
    private final ResultClient resultClient;

    public ReportService(
            AcademicReportRepository repository,
            StudentClient studentClient,
            AttendanceClient attendanceClient,
            ResultClient resultClient) {
        this.repository = repository;
        this.studentClient = studentClient;
        this.attendanceClient = attendanceClient;
        this.resultClient = resultClient;
    }

    /**
     * Generates and persists a comprehensive Academic Report Card by aggregating data
     * across STUDENT-SERVICE, ATTENDANCE-SERVICE, and RESULT-SERVICE via OpenFeign.
     */
    public AcademicReport generateAndSaveReport(Long studentId, String academicYear, String semester) {
        AcademicReport report = buildReport(studentId, academicYear, semester);
        return repository.save(report);
    }

    /**
     * Computes live Exam Eligibility and Academic Standing without persisting.
     */
    public AcademicReport previewEligibility(Long studentId) {
        return buildReport(studentId, "CURRENT", "CURRENT");
    }

    private AcademicReport buildReport(Long studentId, String academicYear, String semester) {
        Map<String, Object> student;
        try {
            student = studentClient.getStudent(studentId);
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("Student with ID " + studentId + " not found");
        }

        Map<String, Object> attendance = attendanceClient.getStudentSummary(studentId);
        Map<String, Object> results = resultClient.getStudentSummary(studentId);

        double attendancePct = toDouble(attendance.get("attendancePercentage"));
        double overallPct = toDouble(results.get("overallPercentage"));
        String overallGrade = results.get("overallGrade") != null ? results.get("overallGrade").toString() : "N/A";

        AcademicReport report = new AcademicReport();
        report.setStudentId(studentId);
        report.setRollNumber(stringVal(student.get("rollNumber")));
        report.setStudentName(stringVal(student.get("name")));
        report.setClassName(stringVal(student.get("className")));
        report.setSection(stringVal(student.get("section")));
        report.setAcademicYear(academicYear);
        report.setSemester(semester);
        report.setAttendancePercentage(attendancePct);
        report.setOverallPercentage(overallPct);
        report.setOverallGrade(overallGrade);
        report.setExamEligibility(evaluateExamEligibility(attendancePct));
        report.setAcademicStanding(evaluateAcademicStanding(attendancePct, overallPct));
        report.setGeneratedAt(LocalDateTime.now());

        return report;
    }

    public String evaluateExamEligibility(double attendancePercentage) {
        return attendancePercentage >= 75.0 ? "ELIGIBLE" : "DETAINED";
    }

    public String evaluateAcademicStanding(double attendancePercentage, double overallPercentage) {
        if (attendancePercentage < 75.0 || overallPercentage < 40.0) {
            return "AT_RISK";
        }
        if (overallPercentage >= 85.0 && attendancePercentage >= 85.0) {
            return "MERIT_SCHOLARSHIP";
        }
        if (overallPercentage >= 60.0) {
            return "GOOD_STANDING";
        }
        return "REGULAR";
    }

    public AcademicReport getReport(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Academic report not found with ID: " + id));
    }

    public List<AcademicReport> getReportsByStudent(Long studentId) {
        return repository.findByStudentId(studentId);
    }

    public void deleteReport(Long id) {
        repository.delete(getReport(id));
    }

    private double toDouble(Object val) {
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        return 0.0;
    }

    private String stringVal(Object val) {
        return val != null ? val.toString() : "";
    }
}
