#!/bin/sh
set -eu

VERSION="$(sed -n 's/^version=//p' module.prop)"

if [ "${SKIP_APK_BUILD:-0}" != "1" ] && [ -d "android" ]; then
  if [ -x "android/gradlew" ]; then
    (cd android && ./gradlew :app:assembleRelease)
  elif command -v gradle >/dev/null 2>&1; then
    (cd android && gradle :app:assembleRelease)
  else
    echo "Warning: neither android/gradlew nor gradle found; skipping APK build." >&2
  fi
  if [ -f "android/app/build/outputs/apk/release/app-release.apk" ]; then
    mkdir -p apk
    cp -f "android/app/build/outputs/apk/release/app-release.apk" "apk/clash_for_root.apk"
  fi
fi

zip -r -o -X "clash_for_root-${VERSION}.zip" ./ \
  -x '.git/*' -x '.gitignore' -x 'android/*' -x 'CHANGELOG.md' -x 'update.json' -x 'build.sh' -x '.github/*' -x 'docs/*' -x 'tests/*' -x '*.zip' -x '*.sha256' -x 'clash_for_root-*.apk' -x 'clash_for_magisk-*.apk'
