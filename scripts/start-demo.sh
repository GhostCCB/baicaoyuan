#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

echo "Starting Baicaoyuan backend with the demo profile..."
./backend/mvnw -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=demo
