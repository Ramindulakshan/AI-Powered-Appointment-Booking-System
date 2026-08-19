#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../mobile"
fvm flutter pub get
exec fvm flutter run --dart-define="API_BASE_URL=${MOBILE_API_BASE_URL:-http://10.0.2.2:8080/api/v1}"

