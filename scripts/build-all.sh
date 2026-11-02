#!/usr/bin/env bash
# ==================================================================================
#  Builds Weather Instruments for every supported Minecraft version and every loader.
#  The finished jars are collected in the dist/ folder.
#  Same as `./gradlew buildAllTargets`; kept for people used to the script.
#  Usage: ./scripts/build-all.sh
# ==================================================================================
set -euo pipefail
cd "$(dirname "$0")/.."
./gradlew buildAllTargets
