#!/usr/bin/env bash
# test.sh <upstream checkout>: all of upstream's unit tests, and SkipPromptTests from our patch.
set -euo pipefail
cd "$1"
./gradlew --parallel --continue testDebugUnitTest
