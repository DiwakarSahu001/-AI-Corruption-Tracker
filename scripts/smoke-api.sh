#!/usr/bin/env bash
set -euo pipefail
BASE="${VITE_API_BASE_URL:-http://localhost:8080}"
EMAIL="smoke_$(date +%s)@example.com"
PASS="Password1"

echo "== Register =="
curl -sf -X POST "$BASE/api/auth/register" -H 'Content-Type: application/json' \
  -d "{\"firstName\":\"Smoke\",\"lastName\":\"Test\",\"email\":\"$EMAIL\",\"password\":\"$PASS\"}" || true

echo
echo "== Login =="
LOGIN=$(curl -sf -X POST "$BASE/api/auth/login" -H 'Content-Type: application/json' \
  -d "{\"email\":\"$EMAIL\",\"password\":\"$PASS\"}")
echo "$LOGIN" | head -c 200
TOKEN=$(echo "$LOGIN" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')
if [ -z "$TOKEN" ]; then echo "No token"; exit 1; fi

echo
echo "== Create complaint =="
curl -sf -X POST "$BASE/api/complaints" -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Smoke bribe report","description":"Officer demanded money for certificate processing.","category":"BRIBERY","priority":"HIGH","location":"Test City","incidentDate":"2026-01-15"}'

echo
echo "== My complaints =="
curl -sf "$BASE/api/complaints/my?page=0&size=5" -H "Authorization: Bearer $TOKEN" | head -c 300
echo
echo "OK"
