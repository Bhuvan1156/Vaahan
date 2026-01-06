#!/usr/bin/env bash

# Script to stop all Vaahan microservices
# Usage: ./stop-all.sh

echo "Stopping all Vaahan microservices..."

# Kill processes by PID files if they exist
if [ -d "logs" ]; then
    for pidfile in logs/*.pid; do
        if [ -f "$pidfile" ]; then
            pid=$(cat "$pidfile")
            service_name=$(basename "$pidfile" .pid)
            if kill -0 "$pid" 2>/dev/null; then
                echo "Stopping $service_name (PID: $pid)..."
                kill "$pid" 2>/dev/null
            else
                echo "$service_name (PID: $pid) is not running"
            fi
            rm "$pidfile"
        fi
    done
fi

# Also kill any remaining Java processes running our services
services=("discovery-server" "api-gateway" "treasury-service" "compliance-service" "user-service")
for service in "${services[@]}"; do
    pkill -f "java.*${service}.*jar" 2>/dev/null
done

echo ""
echo "All services stopped."
echo "Note: If services are still running, you may need to manually kill them:"
echo "  pkill -f 'java.*jar'"

