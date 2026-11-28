package com.school.attendance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attendanceId;

    @NotNull(message = "Student ID cannot be null")
    @Column(nullable = false)
    private Long studentId;

    @NotBlank(message = "Date cannot be blank (e.g. 2026-10-31)")
    @Column(nullable = false)
    private String date;

    @NotBlank(message = "Status cannot be blank (e.g. PRESENT, ABSENT, LATE, HALF_DAY)")
    @Column(nullable = false)
    private String status;

    private String remarks;

    public Attendance() {
    }

    public Attendance(Long studentId, String date, String status, String remarks) {
        this.studentId = studentId;
        this.date = date;
        this.status = status;
        this.remarks = remarks;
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
}
