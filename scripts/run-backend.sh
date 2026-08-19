#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../backend"
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-local}"
exec ./mvnw spring-boot:run
