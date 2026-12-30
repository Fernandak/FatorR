#!/usr/bin/env bash
# Teste de fumaca da v1: sobe a API, cria tres clientes sinteticos,
# importa CSV, apura, mostra o painel, exporta e confere o historico.
# Requer Java 25 e curl. Nenhum dado real e usado.
set -euo pipefail

BASE="${BASE:-http://localhost:8080}"
cd "$(dirname "$0")/.."

if curl -fs "$BASE/api/v1/clients" >/dev/null 2>&1; then
  echo "API ja esta rodando em $BASE"
else
  echo "Subindo a API (bash ./mvnw spring-boot:run)..."
  bash ./mvnw -q spring-boot:run >/tmp/fatorr-smoke.log 2>&1 &
  APP_PID=$!
  trap 'kill "$APP_PID" 2>/dev/null || true' EXIT
  for _ in $(seq 1 60); do
    curl -fs "$BASE/api/v1/clients" >/dev/null 2>&1 && break
    sleep 2
  done
  curl -fs "$BASE/api/v1/clients" >/dev/null || {
    echo "API nao subiu; veja /tmp/fatorr-smoke.log" >&2
    exit 1
  }
fi

create_client() {
  curl -fs -X POST "$BASE/api/v1/clients" \
    -H 'Content-Type: application/json' \
    -d "{\"name\":\"$1\",\"eligibility\":\"ELIGIBLE\"}" \
    | sed -n 's/.*"id":"\([^"]*\)".*/\1/p'
}

import_months() { # id, folha, quantidade de meses a partir de 2025-12
  local id="$1" payroll="$2" count="$3"
  {
    echo "mes;folha;receita"
    local year=2025 month=12
    for _ in $(seq 1 "$count"); do
      printf '%04d-%02d;%s;10.000,00\n' "$year" "$month" "$payroll"
      month=$((month + 1))
      if [ "$month" -gt 12 ]; then month=1; year=$((year + 1)); fi
    done
  } | curl -fs -X POST "$BASE/api/v1/clients/$id/records/import" \
      -H 'Content-Type: text/csv' --data-binary @- >/dev/null
}

echo
echo "== Cliente no limiar: folha 2.800 / receita 10.000 = 28,00% =="
ID_OK="$(create_client 'Cliente Limiar')"
import_months "$ID_OK" "2.800,00" 12
curl -fs "$BASE/api/v1/clients/$ID_OK/assessment?month=2026-12"
echo

echo
echo "== Cliente abaixo: folha 2.500 / receita 10.000 = 25,00% =="
ID_LOW="$(create_client 'Cliente Abaixo')"
import_months "$ID_LOW" "2.500,00" 12
curl -fs "$BASE/api/v1/clients/$ID_LOW/assessment?month=2026-12"
echo

echo
echo "== Cliente com 11 meses: revisao manual esperada =="
ID_MISSING="$(create_client 'Cliente Incompleto')"
import_months "$ID_MISSING" "2.800,00" 11
curl -fs "$BASE/api/v1/clients/$ID_MISSING/assessment?month=2026-12"
echo

echo
echo "== Painel de risco da carteira (2026-12) =="
curl -fs "$BASE/api/v1/portfolio/risk?month=2026-12"
echo

echo
echo "== Exportacao CSV do cliente no limiar =="
curl -fs "$BASE/api/v1/clients/$ID_OK/assessment/export?month=2026-12"

echo
echo "== Historico auditavel do cliente no limiar =="
curl -fs "$BASE/api/v1/clients/$ID_OK/assessments"
echo
echo
echo "OK: fluxo completo executado."
