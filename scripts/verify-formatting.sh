#!/usr/bin/env bash
set -euo pipefail
repository_root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$repository_root/admin-web"
npm run lint
cd "$repository_root/mobile"
fvm dart format --output=none --set-exit-if-changed .
fvm flutter analyze
