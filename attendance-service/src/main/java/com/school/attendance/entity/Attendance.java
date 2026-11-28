
package com.school.attendance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attendanceId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Attendance date is required")
    private String date;

    @NotBlank(message = "Attendance status is required")
    @Pattern(
        regexp = "PRESENT|ABSENT|LATE|HALF_DAY",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Status must be PRESENT, ABSENT, LATE or HALF_DAY"
    )
    private String status;

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    private String remarks;

    public Attendance() {
    }

    public Long getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(Long attendanceId) {
        this.attendanceId = attendanceId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public boolean isPresent() {
        return "PRESENT".equalsIgnoreCase(status);
    }

    public boolean isAbsent() {
        return "ABSENT".equalsIgnoreCase(status);
    }

    public boolean isLate() {
        return "LATE".equalsIgnoreCase(status);
    }

    public boolean isHalfDay() {
        return "HALF_DAY".equalsIgnoreCase(status);
    }
}
