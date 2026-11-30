#!/usr/bin/env bash
# ==============================================================================
# DonaTrack - Provisionamiento inicial de VM Ubuntu 24.04 LTS (Azure for Students)
# Instala Docker Engine + Compose v2, crea swap de 4 GB y endurece firewall UFW.
# Uso: sudo bash deploy/scripts/setup-vm-ubuntu.sh
# ==============================================================================
set -euo pipefail

if [[ "${EUID}" -ne 0 ]]; then
  echo "Ejecuta este script con sudo: sudo bash $0" >&2
  exit 1
fi

TARGET_USER="${SUDO_USER:-$USER}"

echo "[1/4] Configurando swap de 4 GB (respaldo para builds Maven/Docker)..."
if ! swapon --show | grep -q '/swapfile'; then
  fallocate -l 4G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  if ! grep -q '/swapfile' /etc/fstab; then
    echo '/swapfile none swap sw 0 0' >> /etc/fstab
  fi
  sysctl -w vm.swappiness=20 >/dev/null
  echo 'vm.swappiness=20' > /etc/sysctl.d/99-donatrack-swap.conf
else
  echo "Swap /swapfile ya activo."
fi

echo "[2/4] Instalando dependencias base y Docker Engine + Compose v2..."
apt-get update -y
apt-get install -y ca-certificates curl gnupg git ufw

if ! command -v docker >/dev/null 2>&1; then
  install -m 0755 -d /etc/apt/keyrings
  curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
  chmod a+r /etc/apt/keyrings/docker.asc

  # shellcheck source=/dev/null
  . /etc/os-release
  echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] \
https://download.docker.com/linux/ubuntu ${VERSION_CODENAME} stable" \
    > /etc/apt/sources.list.d/docker.list

  apt-get update -y
  apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
fi

systemctl enable --now docker
usermod -aG docker "${TARGET_USER}"

echo "[3/4] Configurando firewall UFW (solo SSH 22, HTTP 80 y HTTPS 443)..."
ufw default deny incoming
ufw default allow outgoing
ufw allow 22/tcp
ufw allow 80/tcp
ufw allow 443/tcp
ufw allow 443/udp
ufw --force enable

echo "[4/4] Verificando versiones instaladas..."
docker --version
docker compose version
ufw status

echo ""
echo "VM lista. Cerra y volve a abrir SSH para usar 'docker' sin sudo como ${TARGET_USER}."
