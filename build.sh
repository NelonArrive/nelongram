#!/bin/bash
set -e  # остановиться при любой ошибке

echo "==> Building all services..."

services=("config-server" "api-gateway" "user-service" "chat-service" "notification-service")

for service in "${services[@]}"; do
  echo "  Building $service..."
  cd "$service"
  ./gradlew clean bootJar -q
  cd ..
done

echo "==> All services built successfully"
echo "==> Starting Docker Compose..."

docker compose up --build