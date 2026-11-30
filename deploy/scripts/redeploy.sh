#!/usr/bin/env bash
# ==============================================================================
# DonaTrack - Redeploy rapido en VM Cloud (todo el stack o servicios puntuales)
#
# Uso en la VM (desde ~/donatrack):
#   bash deploy/scripts/redeploy.sh                     # git pull + rebuild todo
#   bash deploy/scripts/redeploy.sh frontend            # git pull + rebuild solo frontend
#   bash deploy/scripts/redeploy.sh --no-pull frontend  # rebuild sin git pull (usado por CD)
#   bash deploy/scripts/redeploy.sh script-camiones     # levanta/reconstruye simulador
# ==============================================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "${SCRIPT_DIR}/../.." && pwd)"
cd "${REPO_DIR}"

COMPOSE_FILE="docker-compose.cloud.yml"
ENV_FILE=".env.cloud"
DO_PULL="true"
SERVICES=()

for arg in "$@"; do
  case "${arg}" in
    --no-pull)
      DO_PULL="false"
      ;;
    all)
      ;;
    *)
      SERVICES+=("${arg}")
      ;;
  esac
done

if [[ ! -f "${ENV_FILE}" ]]; then
  echo "ERROR: No existe ${REPO_DIR}/${ENV_FILE}." >&2
  exit 1
fi

if [[ "${DO_PULL}" == "true" ]]; then
  if [[ -d ".git" ]]; then
    echo "[1/4] Actualizando repositorio desde Git..."
    git fetch --prune origin
    git pull --ff-only
  else
    echo "[1/4] Directorio sin .git (usando archivos sincronizados localmente)."
  fi
else
  echo "[1/4] Saltando git pull (--no-pull)."
fi

echo "[2/4] Validando sintaxis de ${COMPOSE_FILE}..."
docker compose -f "${COMPOSE_FILE}" --env-file "${ENV_FILE}" config -q

PROFILE_ARGS=()
for svc in "${SERVICES[@]:-}"; do
  if [[ "${svc}" == "script-camiones" ]]; then
    PROFILE_ARGS=(--profile simulador)
    break
  fi
done

echo "[3/4] Construyendo y desplegando..."
if [[ "${#SERVICES[@]}" -eq 0 ]]; then
  DOCKER_BUILDKIT=1 docker compose \
    -f "${COMPOSE_FILE}" \
    --env-file "${ENV_FILE}" \
    up -d --build --remove-orphans
else
  DOCKER_BUILDKIT=1 docker compose \
    -f "${COMPOSE_FILE}" \
    --env-file "${ENV_FILE}" \
    "${PROFILE_ARGS[@]}" \
    up -d --build --no-deps "${SERVICES[@]}"
fi

echo "[4/4] Estado actual del stack y memoria:"
docker compose -f "${COMPOSE_FILE}" --env-file "${ENV_FILE}" "${PROFILE_ARGS[@]}" ps
free -h
