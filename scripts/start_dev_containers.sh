#!/usr/bin/env bash

# ==============================================================================
# reForm Web App - Local Dev Container Startup Script
# Starts PostgreSQL 15 and Redis 7 containers defined in backend/docker-compose.yml
# ==============================================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
COMPOSE_FILE="${ROOT_DIR}/backend/docker-compose.yml"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

usage() {
  cat << EOF
Usage: ./scripts/start_dev_containers.sh [COMMAND]

Commands:
  up        Start PostgreSQL & Redis containers and wait for healthchecks (default)
  down      Stop and remove dev containers (preserves volumes)
  reset     Stop dev containers and wipe database/Redis volumes
  status    Show container status
  logs      Follow container logs
  -h,--help Show this help message
EOF
}

resolve_compose_cmd() {
  if docker compose version >/dev/null 2>&1; then
    echo "docker compose"
  elif command -v docker-compose >/dev/null 2>&1; then
    echo "docker-compose"
  else
    echo -e "${RED}Error: Neither 'docker compose' nor 'docker-compose' is installed.${NC}" >&2
    exit 1
  fi
}

check_docker() {
  if ! command -v docker >/dev/null 2>&1; then
    echo -e "${RED}Error: Docker CLI not found. Install Docker Desktop or Colima first.${NC}" >&2
    exit 1
  fi
  if ! docker info >/dev/null 2>&1; then
    echo -e "${RED}Error: Docker daemon is not running. Start Docker and retry.${NC}" >&2
    exit 1
  fi
}

ACTION="${1:-up}"

case "${ACTION}" in
  -h|--help)
    usage
    exit 0
    ;;
esac

if [[ ! -f "${COMPOSE_FILE}" ]]; then
  echo -e "${RED}Error: Compose file not found at ${COMPOSE_FILE}${NC}" >&2
  exit 1
fi

check_docker
COMPOSE_CMD="$(resolve_compose_cmd)"

case "${ACTION}" in
  up)
    echo -e "${BLUE}[Dev Containers] Starting PostgreSQL & Redis...${NC}"
    ${COMPOSE_CMD} -f "${COMPOSE_FILE}" up -d --wait
    echo -e "${GREEN}[Dev Containers] Ready!${NC}"
    echo -e "  PostgreSQL : localhost:5432 (db: ${POSTGRES_DB:-reform_db}, user: ${POSTGRES_USER:-postgres})"
    echo -e "  Redis      : localhost:6379"
    echo -e ""
    echo -e "${YELLOW}Next (Mock mode without API keys):${NC}"
    echo -e "  cd backend && SPRING_PROFILES_ACTIVE=mock ./mvnw spring-boot:run"
    ;;
  down)
    echo -e "${BLUE}[Dev Containers] Stopping containers...${NC}"
    ${COMPOSE_CMD} -f "${COMPOSE_FILE}" down
    ;;
  reset)
    echo -e "${YELLOW}[Dev Containers] Stopping containers and removing volumes...${NC}"
    ${COMPOSE_CMD} -f "${COMPOSE_FILE}" down -v
    ;;
  status)
    ${COMPOSE_CMD} -f "${COMPOSE_FILE}" ps
    ;;
  logs)
    ${COMPOSE_CMD} -f "${COMPOSE_FILE}" logs -f
    ;;
  *)
    echo -e "${RED}Unknown command: ${ACTION}${NC}" >&2
    usage
    exit 1
    ;;
esac
