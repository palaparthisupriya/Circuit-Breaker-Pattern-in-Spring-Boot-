#!/bin/bash

# Configuration
APP_URL="http://localhost:8080"
USER_API="$APP_URL/api/users"
STATE_API="$APP_URL/api/circuit-breaker/state"
METRICS_API="$APP_URL/api/circuit-breaker/metrics"
TOGGLE_API="$APP_URL/api/external/toggle-failure"

echo "=========================================================="
echo "   Resilience4j Circuit Breaker Demonstration Script"
echo "=========================================================="

# Helper function to get CB state
get_state() {
    curl -s "$STATE_API"
}

# 1. Print Initial State
echo -e "\n1. Checking initial state of Circuit Breaker..."
state=$(get_state)
echo "Current State: $state"
if [ "$state" != "CLOSED" ]; then
    echo "Warning: Circuit breaker is not in CLOSED state initially."
fi

# 2. Expose Metrics
echo -e "\n2. Initial Metrics:"
curl -s "$METRICS_API" | json_pp 2>/dev/null || curl -s "$METRICS_API"
echo ""

# 3. Force failures of the external backend service
echo -e "\n3. Enabling forced failure mode of mock external API..."
curl -s -X POST "$TOGGLE_API?enabled=true"
echo -e "\n"

# 4. Make requests to trip the circuit breaker
# Configured minimum-number-of-calls: 5, failure-rate-threshold: 50%
echo "4. Making 6 consecutive requests to trip the circuit breaker..."
for i in {1..6}
do
    echo -n "Request #$i: "
    res=$(curl -s "$USER_API/$i")
    echo "$res"
    sleep 0.5
done

# 5. Check State after failures
echo -e "\n5. Checking Circuit Breaker State..."
state=$(get_state)
echo "Current State: $state"

# 6. Check that fallback call is still executed but circuit is OPEN
echo -e "\n6. Making a request while circuit is OPEN (calls fail fast to fallback)..."
res=$(curl -s "$USER_API/99")
echo "Response: $res"

# 7. Expose Actuator and Custom Metrics
echo -e "\n7. Custom Metrics (OPEN state):"
curl -s "$METRICS_API" | json_pp 2>/dev/null || curl -s "$METRICS_API"
echo -e "\n"
echo "Actuator Endpoint '/actuator/circuitbreakers':"
curl -s "$APP_URL/actuator/circuitbreakers" | json_pp 2>/dev/null || curl -s "$APP_URL/actuator/circuitbreakers"
echo -e "\n"

# 8. Disable failure mode and prepare for recovery
echo "8. Disabling forced failure mode of mock external API..."
curl -s -X POST "$TOGGLE_API?enabled=false"
echo -e "\n"

# 9. Wait for waitDurationInOpenState (10s)
echo "9. Waiting 11 seconds for open state duration to elapse..."
for i in {11..1}
do
    echo -n "$i... "
    sleep 1
done
echo "Elapsed!"

# 10. Make a call to transition from OPEN to HALF_OPEN
echo -e "\n10. Making a request to trigger transition to HALF_OPEN..."
res=$(curl -s "$USER_API/100")
echo "Response: $res"
echo "Checking State: $(get_state)"

# 11. Make success requests to close the circuit
# Configured permitted-number-of-calls-in-half-open-state: 2
echo -e "\n11. Making second request in HALF_OPEN to satisfy size threshold..."
res=$(curl -s "$USER_API/101")
echo "Response: $res"

# 12. Retrieve closing state
echo -e "\n12. Checking state after successful probe calls (should be CLOSED)..."
echo "Current State: $(get_state)"

# 13. Expose Final Metrics
echo -e "\n13. Final Metrics:"
curl -s "$METRICS_API" | json_pp 2>/dev/null || curl -s "$METRICS_API"
echo -e "\n"

echo "=========================================================="
echo "                  Demonstration Complete"
echo "=========================================================="
