package com.example.circuitbreaker.controller;

import com.example.circuitbreaker.dto.UserDTO;
import com.example.circuitbreaker.service.UserDataService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserDataService userDataService;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public UserController(UserDataService userDataService, CircuitBreakerRegistry circuitBreakerRegistry) {
        this.userDataService = userDataService;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable String id) {
        log.info("API request to fetch user: {}", id);
        UserDTO user = userDataService.fetchUser(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/circuit-breaker/state")
    public ResponseEntity<String> getCircuitBreakerState() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("userService");
        String state = circuitBreaker.getState().name();
        log.info("API request for circuit breaker state. Current: {}", state);
        return ResponseEntity.ok(state);
    }

    @GetMapping("/circuit-breaker/metrics")
    public ResponseEntity<Map<String, Object>> getCircuitBreakerMetrics() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("userService");
        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();

        Map<String, Object> simplifiedMetrics = new HashMap<>();
        simplifiedMetrics.put("state", circuitBreaker.getState().name());
        simplifiedMetrics.put("failureRate", metrics.getFailureRate());
        simplifiedMetrics.put("numberOfBufferedCalls", metrics.getNumberOfBufferedCalls());
        simplifiedMetrics.put("numberOfFailedCalls", metrics.getNumberOfFailedCalls());
        simplifiedMetrics.put("numberOfSuccessfulCalls", metrics.getNumberOfSuccessfulCalls());
        simplifiedMetrics.put("numberOfNotAllowedCalls", metrics.getNumberOfNotAllowedCalls());

        log.info("API request for simplified circuit breaker metrics: {}", simplifiedMetrics);
        return ResponseEntity.ok(simplifiedMetrics);
    }
}
