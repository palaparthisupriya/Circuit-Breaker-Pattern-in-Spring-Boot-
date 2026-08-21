package com.example.circuitbreaker.controller;

import com.example.circuitbreaker.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/api/external")
public class MockExternalController {

    private static final Logger log = LoggerFactory.getLogger(MockExternalController.class);
    private final AtomicBoolean forceFailure = new AtomicBoolean(false);

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getExternalUser(@PathVariable String id) {
        if (forceFailure.get()) {
            log.warn("Mock external service: Call to /users/{} failed (Failure mode active)", id);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("External API Failure (Forced)");
        }

        log.info("Mock external service: Call to /users/{} succeeded", id);
        UserDTO user = new UserDTO(id, "Mock External User " + id, "external-" + id + "@example.com");
        return ResponseEntity.ok(user);
    }

    @PostMapping("/toggle-failure")
    public ResponseEntity<String> toggleFailure(@RequestParam boolean enabled) {
        forceFailure.set(enabled);
        log.info("Mock external service: Force failure mode has been changed to: {}", enabled);
        return ResponseEntity.ok("External service failure mode set to: " + enabled);
    }
}
