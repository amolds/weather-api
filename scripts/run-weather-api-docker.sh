#!/usr/bin/env bash
set -euo pipefail

IMAGE_NAME="${IMAGE_NAME:-weather-api:latest}"
CONTAINER_NAME="${CONTAINER_NAME:-weather-api-local}"
APP_PORT="${APP_PORT:-8080}"
DB_JDBC_URL="${DB_JDBC_URL:-jdbc:sqlserver://host.docker.internal:1433;databaseName=master;encrypt=true;trustServerCertificate=true}"
DB_USERNAME="${DB_USERNAME:-<db-user>}"
DB_PASSWORD="${DB_PASSWORD:-<db-pass>}"
BUILD_IMAGE="true"

usage() {
  cat <<'EOF'
Build and run the weather-api Docker container.

Usage:
  ./scripts/run-weather-api-docker.sh [--no-build]

Environment variables:
  IMAGE_NAME      Docker image tag (default: weather-api:latest)
  CONTAINER_NAME  Container name (default: weather-api-local)
  APP_PORT        API port for host+container mapping (default: 8080)
  DB_JDBC_URL     SQL Server JDBC URL
  DB_USERNAME     SQL Server username
  DB_PASSWORD     SQL Server password

Examples:
  ./scripts/run-weather-api-docker.sh
  DB_USERNAME=sa DB_PASSWORD='MySecret' ./scripts/run-weather-api-docker.sh
  APP_PORT=9090 ./scripts/run-weather-api-docker.sh --no-build
EOF
}

for arg in "$@"; do
  case "$arg" in
    --no-build)
      BUILD_IMAGE="false"
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "Unknown argument: $arg" >&2
      usage
      exit 1
      ;;
  esac
done

if [[ "$BUILD_IMAGE" == "true" ]]; then
  docker build -t "$IMAGE_NAME" .
fi

# Stop/remove any existing container with the same name.
docker rm -f "$CONTAINER_NAME" >/dev/null 2>&1 || true

# Linux needs an explicit host gateway mapping for host.docker.internal.
docker run --rm -d \
  --name "$CONTAINER_NAME" \
  --add-host=host.docker.internal:host-gateway \
  -p "$APP_PORT:$APP_PORT" \
  -e APP_PORT="$APP_PORT" \
  -e DB_JDBC_URL="$DB_JDBC_URL" \
  -e DB_USERNAME="$DB_USERNAME" \
  -e DB_PASSWORD="$DB_PASSWORD" \
  "$IMAGE_NAME"

# Print a short status summary.
docker ps --filter "name=$CONTAINER_NAME" --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
echo
echo "API: http://127.0.0.1:${APP_PORT}"
echo "Logs: docker logs -f ${CONTAINER_NAME}"

