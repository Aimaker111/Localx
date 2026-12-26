#!/usr/bin/env bash
set -euo pipefail

# Splits a built LocalX APK into smaller zip-friendly chunks and creates a reassembly helper.
# Usage:
#   ./scripts/split_apk.sh [path/to/app-debug.apk] [chunk_size_mb]
# Example:
#   ./scripts/split_apk.sh app/build/outputs/apk/debug/app-debug.apk 15

APK_PATH="${1:-app/build/outputs/apk/debug/app-debug.apk}"
CHUNK_MB="${2:-15}"
OUT_DIR="apk_parts"

if [[ ! -f "$APK_PATH" ]]; then
  echo "Error: APK not found at $APK_PATH"
  echo "Build it first with: ./gradlew :app:assembleDebug"
  exit 1
fi

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

ZIP_TMP="$OUT_DIR/localx_apk.zip"
zip -j -9 "$ZIP_TMP" "$APK_PATH" >/dev/null
split -b "${CHUNK_MB}m" -d -a 2 "$ZIP_TMP" "$OUT_DIR/localx_part_"
rm -f "$ZIP_TMP"

echo "Created split parts in $OUT_DIR/:"
ls -lh "$OUT_DIR"/localx_part_*

cat <<'EOF'

To reassemble on Linux/macOS:
  cat apk_parts/localx_part_* > localx_apk.zip && unzip localx_apk.zip

To reassemble on Windows (cmd):
  copy /b apk_parts\localx_part_* localx_apk.zip
  (Then extract localx_apk.zip with File Explorer)
EOF
