package com.example.circuitbreaker.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class CircuitBreakerLogConfig {

    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerLogConfig.class);
    private final CircuitBreakerRegistry registry;

    public CircuitBreakerLogConfig(CircuitBreakerRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public void registerLogging() {
        // Register event consumer to log when state changes
        registry.circuitBreaker("userService").getEventPublisher()
            .onStateTransition(event -> {
                log.info("CircuitBreaker '{}' changed state from {} to {}", 
                    event.getCircuitBreakerName(), 
                    event.getStateTransition().getFromState(), 
                    event.getStateTransition().getToState());
            });
        log.info("Registered state transition logging listener for Resilience4j CircuitBreaker 'userService'");
    }
}
