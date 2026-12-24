#!/usr/bin/env bash
set -eu
case "${0##*/}" in
  curl)
    [ "${TEST_DOWNLOAD_FAIL:-0}" = 0 ] || exit 22
    while [ "$#" -gt 0 ]; do
      if [ "$1" = --output ]; then target="$2"; shift; fi
      shift
    done
    printf 'mode: rule\n# downloaded fixture\n' > "$target"
    ;;
  mihomo)
    if [ "${1:-}" = "-v" ]; then
      echo "Mihomo Meta v1.19.12 android arm64"
      exit 0
    fi
    [ "${TEST_CONFIG_FAIL:-0}" = 0 ] || exit 1
    ;;
  clash.service)
    if [ "${TEST_RESTART_FAIL:-0}" = 1 ] && [ ! -e "$CLASH_DIR/run/failed-once" ]; then
      touch "$CLASH_DIR/run/failed-once"
      exit 1
    fi
    ;;
esac
