#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if [[ ! -f .env ]]; then
  echo "Creating .env from .env.example"
  cp .env.example .env
fi

echo "== Building backend JARs =="
(cd backend && mvn -B -DskipTests package)

echo "== Starting Docker Compose =="
docker compose up -d --build

echo ""
echo "Stack starting. Eureka: http://localhost:8761"
echo "Gateway: http://localhost:8080"
echo "Frontend (dev): cd frontend && npm install && npm run dev"
echo "Smoke: ./scripts/smoke-api.sh"
