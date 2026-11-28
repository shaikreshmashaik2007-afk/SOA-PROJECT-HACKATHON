package com.edupulse.attendanceservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class StudentClient {

    private final RestClient.Builder restClientBuilder;

    public StudentClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder restClientBuilder) {
        this.restClientBuilder = restClientBuilder;
    }

    public String getStudentById(Long studentId) {

        return restClientBuilder
                .build()
                .get()
                .uri("http://student-service/students/{id}", studentId)
                .retrieve()
                .body(String.class);
    }
}