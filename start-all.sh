#!/usr/bin/env bash

# Script to start all Vaahan microservices in the correct order
# Usage: ./start-all.sh [options]

dir=$PWD
build_mode=normal
wait_time=10  # Time to wait for discovery server to start (seconds)

# Service startup order
DISCOVERY_SERVICE="discovery-server"
CORE_SERVICES=("treasury-service" "compliance-service" "user-service")
API_GATEWAY="api-gateway"

# Parse command line options
while test $# -gt 0; do
    case "$1" in
        -h|-\?|--help)
            echo "Starts all Vaahan microservices in the correct order"
            echo ""
            echo "Usage: ./start-all.sh [options]"
            echo ""
            echo "Options:"
            echo "  -h, --help                show brief help"
            echo "  --no-build                skips the build step"
            echo "  --skip-gateway            skips starting the API gateway"
            echo "  --wait-time=<seconds>     time to wait for discovery server (default: 10)"
            echo ""
            echo "Services will start in this order:"
            echo "  1. discovery-server (port 8761)"
            echo "  2. treasury-service, compliance-service, user-service (ports 8081-8083)"
            echo "  3. api-gateway (port 8080)"
            echo ""
            echo "Note: Services run in background. Use 'pkill -f java' to stop all services."
            exit 0
            ;;
        --no-build)
            shift
            build_mode=none
            ;;
        --skip-gateway)
            shift
            skip_gateway=true
            ;;
        --wait-time=*)
            wait_time=`echo $1 | sed -e 's/^[^=]*=//g'`
            shift
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

# Check if start-service.sh exists
if [ ! -f "./start-service.sh" ]; then
    echo "Error: start-service.sh not found in current directory"
    exit 1
fi

# Build all services if needed
if [ "${build_mode}" != "none" ]; then
    echo "=========================================="
    echo "Building all services..."
    echo "=========================================="
    mvn clean install -DskipTests
    if [ $? -ne 0 ]; then
        echo "Build failed. Exiting."
        exit 1
    fi
    echo ""
fi

# Function to check if a service is running on a port
check_port() {
    local port=$1
    if command -v nc >/dev/null 2>&1; then
        nc -z localhost $port >/dev/null 2>&1
    elif command -v netstat >/dev/null 2>&1; then
        netstat -an | grep -q ":$port.*LISTEN"
    else
        # Fallback: try to connect with timeout
        timeout 1 bash -c "echo >/dev/tcp/localhost/$port" 2>/dev/null
    fi
}

# Function to wait for service to be ready
wait_for_service() {
    local service_name=$1
    local port=$2
    local max_attempts=30
    local attempt=0
    
    echo "Waiting for $service_name to start on port $port..."
    while [ $attempt -lt $max_attempts ]; do
        if check_port $port; then
            echo "✓ $service_name is ready!"
            return 0
        fi
        attempt=$((attempt + 1))
        sleep 1
    done
    
    echo "⚠ Warning: $service_name may not be fully ready yet"
    return 1
}

# Function to start a service in background
start_service_background() {
    local service=$1
    echo "Starting $service in background..."
    ./start-service.sh "$service" --no-build > "logs/${service}.log" 2>&1 &
    local pid=$!
    echo "  Started $service (PID: $pid)"
    echo $pid > "logs/${service}.pid"
}

# Create logs directory
mkdir -p logs

echo "=========================================="
echo "Starting Vaahan Microservices"
echo "=========================================="
echo ""

# Step 1: Start Discovery Server
echo "Step 1/3: Starting Discovery Server..."
start_service_background "$DISCOVERY_SERVICE"
sleep $wait_time
wait_for_service "$DISCOVERY_SERVICE" 8761
echo ""

# Step 2: Start Core Services
echo "Step 2/3: Starting Core Services..."
for service in "${CORE_SERVICES[@]}"; do
    start_service_background "$service"
    sleep 2  # Small delay between service starts
done
echo ""

# Give core services time to register with discovery
echo "Waiting for core services to register with discovery server..."
sleep 5
echo ""

# Step 3: Start API Gateway (if not skipped)
if [ -z "$skip_gateway" ]; then
    echo "Step 3/3: Starting API Gateway..."
    start_service_background "$API_GATEWAY"
    sleep 3
    wait_for_service "$API_GATEWAY" 8080
    echo ""
fi

echo "=========================================="
echo "All services started!"
echo "=========================================="
echo ""
echo "Service Status:"
echo "  - Discovery Server:  http://localhost:8761"
if [ -z "$skip_gateway" ]; then
    echo "  - API Gateway:      http://localhost:8080"
fi
echo "  - Treasury Service:  http://localhost:8081"
echo "  - Compliance Service: http://localhost:8082"
echo "  - User Service:      http://localhost:8083"
echo ""
echo "Logs are available in the 'logs/' directory"
echo "Process IDs are stored in 'logs/*.pid' files"
echo ""
echo "To stop all services, run: ./stop-all.sh"
echo "Or manually: pkill -f 'java.*jar'"

