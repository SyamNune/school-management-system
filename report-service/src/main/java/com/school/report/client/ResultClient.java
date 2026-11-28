package com.school.report.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "RESULT-SERVICE")
public interface ResultClient {

    @GetMapping("/api/results/student/{studentId}/summary")
    Map<String, Object> getStudentSummary(@PathVariable("studentId") Long studentId);
}
