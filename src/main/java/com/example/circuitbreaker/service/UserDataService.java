package com.example.circuitbreaker.service;

import com.example.circuitbreaker.dto.UserDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserDataService {

    private static final Logger log = LoggerFactory.getLogger(UserDataService.class);
    private final ExternalUserService externalUserService;

    public UserDataService(ExternalUserService externalUserService) {
        this.externalUserService = externalUserService;
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "getFallbackUserData")
    public UserDTO fetchUser(String id) {
        log.info("Attempting to fetch user data for ID: {}", id);
        return externalUserService.fetchUserFromExternal(id);
    }

    // Fallback method for userService circuit breaker
    public UserDTO getFallbackUserData(String id, Throwable throwable) {
        log.warn("Fallback triggered for user ID: {} due to exception: {}", id, throwable.getMessage());
        return new UserDTO("default-id", "Default User", "default@example.com");
    }
}
