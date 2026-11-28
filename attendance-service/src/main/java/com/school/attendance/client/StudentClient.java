
package com.school.attendance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = StudentClient.SERVICE_NAME)
public interface StudentClient {

    String SERVICE_NAME = "STUDENT-SERVICE";
    String STUDENT_API = "/api/students/{id}";

    /**
     * Fetch student details from Student Service.
     */
    @GetMapping(STUDENT_API)
    Object getStudent(@PathVariable("id") Long id);
}
