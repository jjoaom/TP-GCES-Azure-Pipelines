#!/usr/bin/env sh
set -eu

image="${IMAGE:-tp-gces-task-api:local}"
container="${CONTAINER_NAME:-tp-gces-task-api}"
port="${PORT:-8000}"

docker build -t "$image" .
docker rm -f "$container" >/dev/null 2>&1 || true
docker run -d --name "$container" -p "$port:8000" "$image"
printf 'Task API available at http://localhost:%s\n' "$port"
