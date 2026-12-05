#!/bin/bash
# Usage: ./scripts/rename.sh <new-kebab-name> <new-package-id>
# Example: ./scripts/rename.sh my-app com.example.myapp
set -euo pipefail
if [ $# -ne 2 ]; then echo "usage: $0 <new-kebab-name> <new-package-id>" >&2; exit 1; fi
NEW_NAME="$1"; NEW_PKG="$2"
OLD_PKG="com.auricvex.template"
OLD_NAME="android-jetpack-compose-template"
grep -rl "$OLD_PKG" --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle . | xargs sed -i "s/$OLD_PKG/$NEW_PKG/g"
grep -rl "$OLD_NAME" --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle . | xargs sed -i "s/$OLD_NAME/$NEW_NAME/g"
OLD_PATH=$(echo "$OLD_PKG" | tr . /)
NEW_PATH=$(echo "$NEW_PKG" | tr . /)
for base in app/src/main/java core/model/src/main/java core/model/src/test/java core/ui/src/main/java core/data/src/main/java core/data/src/test/java feature/posts/src/main/java feature/posts/src/test/java; do
  if [ -d "$base/$OLD_PATH" ]; then
    mkdir -p "$base/$(dirname "$NEW_PATH")"
    mv "$base/$OLD_PATH" "$base/$NEW_PATH"
    rmdir -p "$base/com/auricvex" 2>/dev/null || true
  fi
done
echo "Renamed to $NEW_NAME ($NEW_PKG). Run ./gradlew assembleDebug to verify."
