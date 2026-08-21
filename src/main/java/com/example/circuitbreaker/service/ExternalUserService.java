package com.example.circuitbreaker.service;

import com.example.circuitbreaker.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExternalUserService {

    private static final Logger log = LoggerFactory.getLogger(ExternalUserService.class);
    private final RestTemplate restTemplate;

    public ExternalUserService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserDTO fetchUserFromExternal(String id) {
        log.info("Sending requests to external service for user ID: {}", id);
        // Call the local mock external service endpoint
        String url = "http://localhost:8080/api/external/users/" + id;
        return restTemplate.getForObject(url, UserDTO.class);
    }
}
