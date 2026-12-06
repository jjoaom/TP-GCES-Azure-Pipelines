#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${TASK_API_BASE_URL:-http://127.0.0.1:${PORT:-8080}}"
BASE_URL="${BASE_URL%/}"

workdir="$(mktemp -d)"
trap 'rm -rf "$workdir"' EXIT

fail() { printf 'SMOKE TEST FALHOU: %s\n' "$*" >&2; exit 1; }

ok() { printf 'OK: %s\n' "$*"; }

request() {
  local method="$1"
  local path="$2"
  local body="${3:-}"
  local output="$4"

  if [ -n "$body" ]; then
    curl -sS -o "$output" -w '%{http_code}' \
      -X "$method" -H 'Content-Type: application/json' -d "$body" "$BASE_URL$path"
  else
    curl -sS -o "$output" -w '%{http_code}' -X "$method" "$BASE_URL$path"
  fi
}

expect_status() {
  local actual="$1"
  local expected="$2"
  local label="$3"
  [ "$actual" = "$expected" ] || fail "$label retornou HTTP $actual, esperado $expected"
}

health=$(request GET /health "" "$workdir/health.json")
expect_status "$health" 200 "GET /health"
grep -q '"status":"ok"' "$workdir/health.json" || fail "health inesperado"
ok "health"

listed=$(request GET /tasks "" "$workdir/tasks.json")
expect_status "$listed" 200 "GET /tasks"
ok "listar tarefas"

title="smoke test $(date +%s)-$RANDOM"
created=$(request POST /tasks "{\"title\":\"$title\"}" "$workdir/create.json")
expect_status "$created" 201 "POST /tasks"
grep -q "\"title\":\"$title\"" "$workdir/create.json" || fail "titulo criado inesperado"
grep -q '"completed":false' "$workdir/create.json" || fail "tarefa deveria nascer incompleta"
task_id=$(sed -n 's/.*"id":"\([^"]*\)".*/\1/p' "$workdir/create.json")
[ -n "$task_id" ] || fail "id da tarefa nao encontrado"
ok "criar tarefa ($task_id)"

completed=$(request POST "/tasks/$task_id/complete" "" "$workdir/complete.json")
expect_status "$completed" 200 "POST /tasks/$task_id/complete"
grep -q '"completed":true' "$workdir/complete.json" || fail "tarefa nao foi concluida"
ok "concluir tarefa"

home=$(request GET / "" "$workdir/index.html")
expect_status "$home" 200 "GET /"
grep -q 'Task API' "$workdir/index.html" || fail "pagina inicial sem o titulo esperado"
ok "pagina inicial"

printf 'Smoke test concluido em %s\n' "$BASE_URL"
