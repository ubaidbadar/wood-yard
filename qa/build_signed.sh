#!/usr/bin/env bash
set -euo pipefail

require_setting() {
  if [[ -z "${!1:-}" ]]; then
    echo "::error::Missing $1. See docs/PLAY_STORE_RELEASE.md."
    exit 1
  fi
}

require_setting ANDROID_KEYSTORE_PASSWORD
require_setting ANDROID_KEY_ALIAS
require_setting VERSION_CODE

if [[ -n "${KEYSTORE_B64_1:-}" ]]; then
  KEYSTORE_BASE64=""
  for part in KEYSTORE_B64_1 KEYSTORE_B64_2 KEYSTORE_B64_3 KEYSTORE_B64_4A KEYSTORE_B64_4B; do
    require_setting "$part"
    KEYSTORE_BASE64+="${!part}"
  done
  export ANDROID_KEY_PASSWORD="$ANDROID_KEYSTORE_PASSWORD"
fi

require_setting KEYSTORE_BASE64
require_setting ANDROID_KEY_PASSWORD

umask 077
export ANDROID_KEYSTORE_FILE="$RUNNER_TEMP/wood-yard-upload.jks"
trap 'rm -f "$ANDROID_KEYSTORE_FILE"' EXIT
printf '%s' "$KEYSTORE_BASE64" | tr -d '[:space:]' | base64 --decode --ignore-garbage > "$ANDROID_KEYSTORE_FILE"
unset KEYSTORE_BASE64 KEYSTORE_B64_1 KEYSTORE_B64_2 KEYSTORE_B64_3 KEYSTORE_B64_4A KEYSTORE_B64_4B

tasks=(:app:assembleRelease)
if [[ "$1" == release ]]; then
  tasks+=(:app:bundleRelease :app:lintDebug :app:lintRelease :app:test)
fi

./gradlew "${tasks[@]}" --no-daemon --warning-mode all --stacktrace

apk=app/build/outputs/apk/release/app-release.apk
apksigner=$(find "$ANDROID_HOME/build-tools" -type f -name apksigner | sort -V | tail -1)
test -n "$apksigner"
"$apksigner" verify --verbose "$apk"
sha256sum "$apk" > "$apk.sha256"

if [[ "$1" == release ]]; then
  report=$(LC_ALL=C jarsigner -verify app/build/outputs/bundle/release/app-release.aab)
  if ! grep -Fxq 'jar verified.' <<< "$report"; then
    echo "::error::The Android App Bundle signature could not be verified."
    exit 1
  fi
fi
