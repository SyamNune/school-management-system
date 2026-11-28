package com.school.result.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "results")
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long resultId;

    @NotNull(message = "Student ID cannot be null")
    @Column(nullable = false)
    private Long studentId;

    @NotBlank(message = "Subject cannot be blank")
    @Column(nullable = false)
    private String subject;

    @NotBlank(message = "Exam type cannot be blank (e.g. MIDTERM, FINAL)")
    @Column(nullable = false)
    private String examType;

    @NotNull(message = "Marks obtained cannot be null")
    @DecimalMin(value = "0.0", message = "Marks obtained must be at least 0.0")
    @Column(nullable = false)
    private Double marks;

    @NotNull(message = "Max marks cannot be null")
    @Positive(message = "Max marks must be greater than zero")
    @Column(nullable = false)
    private Double maxMarks;

    private String grade;
    private String academicYear;
    private String semester;
    private String remarks;

    public Result() {
    }

    public Result(Long studentId, String subject, String examType, Double marks, Double maxMarks, String academicYear, String semester) {
        this.studentId = studentId;
        this.subject = subject;
        this.examType = examType;
        this.marks = marks;
        this.maxMarks = maxMarks;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    public Long getResultId() {
        return resultId;
    }

    public void setResultId(Long resultId) {
        this.resultId = resultId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public Double getMarks() {
        return marks;
    }

    public void setMarks(Double marks) {
        this.marks = marks;
    }

    public Double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(Double maxMarks) {
        this.maxMarks = maxMarks;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
