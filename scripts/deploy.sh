#!/usr/bin/env bash
set -euo pipefail

IMAGE="${IMAGE:-tp-gces-task-api}"
TAG="${TAG:-local}"
PORT="${PORT:-8080}"
CONTAINER_NAME="${CONTAINER_NAME:-tp-gces-task-api}"
IMAGE_TAR="${IMAGE_TAR:-}"
BUILD="${BUILD:-1}"
HEALTH_TIMEOUT="${HEALTH_TIMEOUT:-60}"
APP_PORT=8080

log() { printf '%s\n' "$*"; }
fail() { log "ERRO: $*" >&2; exit 1; }

command -v docker >/dev/null 2>&1 || fail "docker nao encontrado no PATH"
command -v curl >/dev/null 2>&1 || fail "curl nao encontrado no PATH"

if [ -n "$IMAGE_TAR" ]; then
  log "Carregando imagem a partir de $IMAGE_TAR"
  docker load -i "$IMAGE_TAR" || fail "nao foi possivel carregar a imagem"
elif [ "$BUILD" = "1" ]; then
  log "Construindo imagem $IMAGE:$TAG"
  docker build -t "$IMAGE:$TAG" . || fail "falha no build da imagem"
else
  log "Usando imagem existente $IMAGE:$TAG"
fi

log "Removendo container anterior (se existir)"
docker rm -f "$CONTAINER_NAME" >/dev/null 2>&1 || true

log "Iniciando container $CONTAINER_NAME (porta $PORT -> $APP_PORT)"
docker run -d --name "$CONTAINER_NAME" -p "${PORT}:${APP_PORT}" \
  -e "PORT=${APP_PORT}" \
  --health-interval=5s --health-retries=6 --health-timeout=3s \
  "$IMAGE:$TAG" >/dev/null || fail "nao foi possivel iniciar o container"

url="http://127.0.0.1:${PORT}/health"
log "Aguardando $url (timeout ${HEALTH_TIMEOUT}s)"
deadline=$((SECONDS + HEALTH_TIMEOUT))
while [ $SECONDS -lt $deadline ]; do
  if curl -fsS --max-time 2 "$url" >/dev/null 2>&1; then
    log "Task API disponivel em http://localhost:${PORT}"
    log "Interface web: http://localhost:${PORT}/"
    log "Para encerrar: docker rm -f $CONTAINER_NAME"
    exit 0
  fi
  sleep 1
done

log "Logs do container:"
docker logs "$CONTAINER_NAME" || true
docker rm -f "$CONTAINER_NAME" >/dev/null 2>&1 || true
fail "container nao respondeu ao health check em ${HEALTH_TIMEOUT}s"
