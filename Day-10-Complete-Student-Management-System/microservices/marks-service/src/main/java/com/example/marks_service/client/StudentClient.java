
package com.example.marks_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.example.marks_service.dto.StudentDTO;

@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    StudentDTO getStudentById(

            @PathVariable("id") int id,

            @RequestHeader("Authorization")
            String authorization
    );
}
