#!/system/bin/sh

install_pending_apk() {
  local apk_file="/data/adb/clash/app/clash_for_root.apk"
  [ -f "${apk_file}" ] || apk_file="/data/adb/clash/app/clash_for_magisk.apk"
  local pkg="com.finalpi.clashformagisk"
  [ -f "${apk_file}" ] || return 0

  until [ "$(getprop sys.boot_completed)" = "1" ]; do
    sleep 5
  done

  local bundle_ver="" installed_ver=""
  [ -f "/data/adb/clash/app/.bundle_version" ] && bundle_ver=$(cat /data/adb/clash/app/.bundle_version 2>/dev/null)
  [ -f "/data/adb/clash/app/.installed_version" ] && installed_ver=$(cat /data/adb/clash/app/.installed_version 2>/dev/null)

  if ! pm path "${pkg}" >/dev/null 2>&1 || [ -n "${bundle_ver}" -a "${bundle_ver}" != "${installed_ver}" ]; then
    local tmp_apk="/data/local/tmp/clash_for_root.apk"
    cp -f "${apk_file}" "${tmp_apk}"
    chmod 0644 "${tmp_apk}"
    if pm install -r "${tmp_apk}" >/dev/null 2>&1; then
      echo -n "${bundle_ver}" > /data/adb/clash/app/.installed_version
    fi
    rm -f "${tmp_apk}"
  fi
}

(
  until [ "$(getprop init.svc.bootanim)" = "stopped" ]; do
    sleep 10
  done

  if [ -f "/data/adb/clash/scripts/start.sh" ]; then
    chmod -R 755 /data/adb/clash/scripts/
    /data/adb/clash/scripts/start.sh >/dev/null 2>&1
  else
    mkdir -p "/data/adb/clash/run"
    echo "File /data/adb/clash/scripts/start.sh not found" > "/data/adb/clash/run/clash_service.log"
  fi

  install_pending_apk >/dev/null 2>&1 &
) &
