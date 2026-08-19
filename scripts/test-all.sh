#!/usr/bin/env bash
set -euo pipefail
repository_root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$repository_root/backend"
./mvnw verify
cd "$repository_root/admin-web"
npm install
npm run lint
npm run test -- --run
npm run build
cd "$repository_root/mobile"
fvm flutter pub get
fvm dart format --output=none --set-exit-if-changed .
fvm flutter analyze
fvm flutter test
