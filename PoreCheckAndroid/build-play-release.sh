#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ ! -f keystore.properties ]]; then
  echo "Missing keystore.properties. Copy keystore.properties.template and complete it." >&2
  exit 1
fi
./gradlew clean test bundleRelease
mkdir -p release-output
cp app/build/outputs/bundle/release/app-release.aab release-output/PoreCheck-1.0.5.aab
sha256sum release-output/PoreCheck-1.0.5.aab > release-output/PoreCheck-1.0.5.aab.sha256
echo "Created release-output/PoreCheck-1.0.5.aab"
