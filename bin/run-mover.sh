#!/usr/bin/env bash
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TARGET_DIR="$SCRIPT_DIR/../target"
JAR_PATH="$(cd "$TARGET_DIR" 2>/dev/null && pwd -P)/$(ls "$TARGET_DIR"/file-flattener-mover-*-shaded.jar 2>/dev/null | xargs basename 2>/dev/null)"

echo "Script directory: $SCRIPT_DIR"
echo "Target directory: $TARGET_DIR"
echo "JAR path: $JAR_PATH"

if [ ! -f "$JAR_PATH" ]; then
  echo "Jar not found. Build first: mvn -q -DskipTests package"
  exit 1
fi

exec java -jar "$JAR_PATH" "$@"
