# Spring Boot Resilience4j Circuit Breaker

This project demonstrates a fault-tolerant Spring Boot microservice implementing the Circuit Breaker pattern with Resilience4j. It fetches user data from a mock external service and gracefully handles failures of that dependency, preventing cascading outages.

## Design Architecture

1. **UserController**: Exposes REST interfaces `/api/users/{id}`, `/api/circuit-breaker/state`, and `/api/circuit-breaker/metrics`.
2. **UserDataService**: Intercepted by Resilience4j `@CircuitBreaker(name = "userService")` and delegates to `ExternalUserService`. Fallback returns a default user.
3. **ExternalUserService**: Consumes the mock external resource REST endpoint.
4. **MockExternalController**: Simulates a flaky remote JSON API, allowing runtime toggles (`/api/external/toggle-failure`) to simulate healthy vs. failing states.
5. **CircuitBreakerLogConfig**: Registers an event listener on the Resilience4j `userService` bean and logs state transitions (CLOSED, OPEN, HALF_OPEN) to standard output.

---

## Build Instructions

To compile and package the project into a jar, you will need Java 17 and Maven.

Run the following command in the project directory:

```bash
mvn clean package
```

This will download dependencies and generate the executable jar file under `target/circuit-breaker-demo-0.0.1-SNAPSHOT.jar`.

---

## Run Instructions

Start the application using:

```bash
java -jar target/circuit-breaker-demo-0.0.1-SNAPSHOT.jar
```

The application starts on port `8080` (accessible at `http://localhost:8080`).

---

## Testing Instructions

### Using the Automated Script

An automated bash script is included at the root of the repository to demonstrate the full lifecycle:
1. Verifying initial `CLOSED` state.
2. Forcing failures to trip the circuit to `OPEN`, showing the fallback static schema returns successfully.
3. Attempting fast-fail calls during the `OPEN` state.
4. Waiting for the `wait-duration-in-open-state` (10 seconds) to expire.
5. Making test calls to transition to `HALF_OPEN` and back to `CLOSED`.

To execute:

```bash
chmod +x test-circuit-breaker.sh
./test-circuit-breaker.sh
```

### Manual Testing via Endpoints

You can also manually interact with the API endpoints:

1. **Get User Data** (Success when healthy, fallback when open):
   ```bash
   curl -i http://localhost:8080/api/users/1
   ```

2. **Circuit Breaker State**:
   ```bash
   curl -i http://localhost:8080/api/circuit-breaker/state
   ```

3. **Circuit Breaker Metrics (Simplified JSON)**:
   ```bash
   curl -i http://localhost:8080/api/circuit-breaker/metrics
   ```

4. **Spring Boot Actuator Endpoint**:
   ```bash
   curl -i http://localhost:8080/actuator/circuitbreakers
   ```

5. **Toggle Mock External Failure**:
   - Force Failure: `curl -X POST "http://localhost:8080/api/external/toggle-failure?enabled=true"`
   - Restore Success: `curl -X POST "http://localhost:8080/api/external/toggle-failure?enabled=false"`
