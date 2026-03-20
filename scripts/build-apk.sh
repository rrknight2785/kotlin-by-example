#!/usr/bin/env bash
set -euo pipefail

JAVA_HOME_DEFAULT="/root/.local/share/mise/installs/java/17.0.2"
export JAVA_HOME="${JAVA_HOME:-$JAVA_HOME_DEFAULT}"
export PATH="$JAVA_HOME/bin:$PATH"

cat > local.properties <<PROPS
sdk.dir=/workspace/android-sdk
PROPS

exec gradle :app:assembleDebug
