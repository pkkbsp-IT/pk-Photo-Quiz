#!/usr/bin/env sh
set -eu

GRADLE_VERSION="8.11.1"
DIST_ZIP="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
CACHE_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/dists/gradle-${GRADLE_VERSION}-bin"

mkdir -p "$CACHE_DIR"
ZIP_FILE="$CACHE_DIR/gradle-${GRADLE_VERSION}-bin.zip"

if [ ! -f "$ZIP_FILE" ]; then
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DIST_ZIP" -o "$ZIP_FILE"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$DIST_ZIP" -O "$ZIP_FILE"
  else
    echo "Error: curl ya wget nahi mila" >&2
    exit 1
  fi
fi

GRADLE_HOME_DIR=$(find "$CACHE_DIR" -maxdepth 2 -type d -name "gradle-${GRADLE_VERSION}" | head -n 1 || true)
if [ -z "$GRADLE_HOME_DIR" ]; then
  if command -v unzip >/dev/null 2>&1; then
    unzip -qo "$ZIP_FILE" -d "$CACHE_DIR"
  elif command -v python3 >/dev/null 2>&1; then
    python3 -c "import zipfile, sys; zipfile.ZipFile(sys.argv[1]).extractall(sys.argv[2])" "$ZIP_FILE" "$CACHE_DIR"
  else
    echo "Error: unzip ya python3 nahi mila" >&2
    exit 1
  fi
  GRADLE_HOME_DIR=$(find "$CACHE_DIR" -maxdepth 2 -type d -name "gradle-${GRADLE_VERSION}" | head -n 1)
fi

exec "$GRADLE_HOME_DIR/bin/gradle" "$@"
