#!/usr/bin/env bash
# build.sh <upstream checkout> <dist dir>: the app as jellyfin-androidtv-release.apk.
#
# BUILD_SECRETS_FILE (absent on pull requests) is JSON with the release signing key:
#   keystore_b64, keystore_password, key_alias, key_password
# Without it the build signs with a throwaway key: good enough to check that the
# patches compile, never published.
set -euo pipefail
src=$1 dist=$2
recipe=$(cd "$(dirname "$0")" && pwd)
cd "$src"

base=$(tr -d '[:space:]' < "$recipe/base")
level=$(tr -d '[:space:]' < "$recipe/patch-level")
export JELLYFIN_VERSION="${base#v}-joict${level}"

# Upstream derives the version code from the version only, so every patch level
# would get the same one. Append the level: 0.20.2-joict3 -> 200299 -> 20029903.
gradle=app/build.gradle.kts
line='versionCode = getVersionCode(versionName!!)'
grep -qF "$line" "$gradle" || { echo "::error::versionCode line not found in $gradle"; exit 1; }
sed -i "s/$line/& * 100 + ${level}/" "$gradle"

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
export KEYSTORE_FILE="$work/release.keystore"
if [ -n "${BUILD_SECRETS_FILE:-}" ]; then
  secret() { jq -er --arg k "$1" '.[$k]' "$BUILD_SECRETS_FILE"; }
  secret keystore_b64 | base64 --decode > "$KEYSTORE_FILE"
  KEYSTORE_PASSWORD=$(secret keystore_password)
  SIGNING_KEY_ALIAS=$(secret key_alias)
  SIGNING_KEY_PASSWORD=$(secret key_password)
  publish=true
else
  KEYSTORE_PASSWORD=check1 SIGNING_KEY_ALIAS=check SIGNING_KEY_PASSWORD=check1
  keytool -genkeypair -keystore "$KEYSTORE_FILE" -storepass check1 -keypass check1 -alias check \
    -keyalg RSA -keysize 2048 -validity 1 -dname CN=check >/dev/null
  publish=false
fi
export KEYSTORE_PASSWORD SIGNING_KEY_ALIAS SIGNING_KEY_PASSWORD

./gradlew --parallel :app:assembleRelease

apk="app/build/outputs/apk/release/jellyfin-androidtv-v${JELLYFIN_VERSION}-release.apk"
test -s "$apk"
tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
"$tools/apksigner" verify --print-certs "$apk" | grep 'SHA-256'
"$tools/aapt2" dump badging "$apk" | grep '^package:'
if [ "$publish" = true ]; then cp "$apk" "$dist/jellyfin-androidtv-release.apk"; fi
