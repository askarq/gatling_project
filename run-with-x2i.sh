#!/bin/bash
# Run Gatling simulation with x2i sending raw metrics to InfluxDB
# Usage: ./run-with-g2i.sh ApiToKafkaOutSimulation [debug]

SIMULATION=${1:-mypackage.ApiToKafkaParallelSimulation}
MODE=${2:-load}

echo "=== Starting x2i in background ==="
mkdir -p log
x2i /app/gatling/target/gatling \
  -a http://201.50.100.47:8086 \
  -b gatling \
  -t "${SIMULATION}-$(date +%Y%m%d%H%M%S)" \
  -d \
  -l ./log/x2i.log
X2I_PID=$!

if [ "$MODE" == "debug" ]; then
    echo "=== Running Gatling (debug mode) ==="
    ./mvnw gatling:test -Dgatling.simulationClass="$SIMULATION" -Dload=debug -q
else
    echo "=== Running Gatling (load mode) ==="
    ./mvnw gatling:test -Dgatling.simulationClass="$SIMULATION" -q
fi

echo "=== Waiting for x2i to finish processing ==="
sleep 15
kill -INT $X2I_PID 2>/dev/null
sleep 5
echo "=== Done ==="