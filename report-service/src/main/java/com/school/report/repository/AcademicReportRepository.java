package com.school.report.repository;

import com.school.report.entity.AcademicReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcademicReportRepository extends JpaRepository<AcademicReport, Long> {

    List<AcademicReport> findByStudentId(Long studentId);
}
