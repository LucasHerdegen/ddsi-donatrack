#!/usr/bin/env bash
# ==============================================================================
# DonaTrack - Carga inicial de seeds en bases gestionadas Cloud
#   - MySQL 8 (TiDB Cloud Starter con TLS VERIFY_IDENTITY)
#   - MongoDB (MongoDB Atlas M0 via mongosh)
#
# Uso:
#   bash deploy/scripts/seed-cloud.sh [.env.cloud] [--yes]
# ==============================================================================
set -euo pipefail

ENV_FILE=".env.cloud"
AUTO_YES="false"

for arg in "$@"; do
  if [[ "${arg}" == "--yes" || "${arg}" == "-y" ]]; then
    AUTO_YES="true"
  else
    ENV_FILE="${arg}"
  fi
done

if [[ ! -f "${ENV_FILE}" ]]; then
  echo "No se encontro el archivo de entorno '${ENV_FILE}'." >&2
  echo "Copia deploy/cloud.env.example a .env.cloud y completa tus credenciales." >&2
  exit 1
fi

# shellcheck source=/dev/null
set -a
source "${ENV_FILE}"
set +a

: "${TIDB_HOST:?Falta TIDB_HOST en ${ENV_FILE}}"
: "${TIDB_PORT:=4000}"
: "${MYSQL_USERNAME:?Falta MYSQL_USERNAME en ${ENV_FILE}}"
: "${MYSQL_PASSWORD:?Falta MYSQL_PASSWORD en ${ENV_FILE}}"
: "${MONGODB_URI:?Falta MONGODB_URI en ${ENV_FILE}}"

if [[ "${AUTO_YES}" != "true" ]]; then
  echo "ATENCION: Este script recreara las tablas en TiDB Cloud (${TIDB_HOST}) y"
  echo "las colecciones de ServicioLogisticaDB en MongoDB Atlas."
  read -r -p "Escribi 'SI' para continuar: " CONFIRM
  if [[ "${CONFIRM}" != "SI" ]]; then
    echo "Operacion cancelada."
    exit 0
  fi
fi

echo "[1/2] Cargando seeds/seed-mysql.sql en TiDB Cloud (${TIDB_HOST}:${TIDB_PORT})..."
docker run --rm -i \
  -e MYSQL_PWD="${MYSQL_PASSWORD}" \
  -v "$(pwd)/seeds/seed-mysql.sql:/tmp/seed-mysql.sql:ro" \
  mysql:8.0 \
  mysql \
    -h "${TIDB_HOST}" \
    -P "${TIDB_PORT}" \
    -u "${MYSQL_USERNAME}" \
    --ssl-mode=VERIFY_IDENTITY \
    --ssl-ca=/etc/pki/tls/certs/ca-bundle.crt \
    --default-character-set=utf8mb4 \
    -e "source /tmp/seed-mysql.sql"

echo "[2/2] Cargando seeds/seed-mongo.js en MongoDB Atlas..."
docker run --rm \
  -v "$(pwd)/seeds/seed-mongo.js:/tmp/seed-mongo.js:ro" \
  mongo:8 \
  mongosh "${MONGODB_URI}" /tmp/seed-mongo.js

echo ""
echo "Seeds cargados correctamente en TiDB Cloud y MongoDB Atlas."
echo "Recorda que la tabla 'outbox_notificacion' se crea automaticamente al arrancar servicio-notificaciones (JPA_DDL_AUTO=update)."
