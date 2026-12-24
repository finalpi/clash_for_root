#!/system/bin/sh

clash_data_dir="/data/adb/clash"

rm_data() {
  if [ -d "${clash_data_dir}" ]; then
    rm -rf "${clash_data_dir}"
  fi

  if [ -f "/data/adb/ksu/service.d/clash_service.sh" ]; then
    rm -rf "/data/adb/ksu/service.d/clash_service.sh"
  fi

  if [ -f "/data/adb/service.d/clash_service.sh" ]; then
    rm -rf "/data/adb/service.d/clash_service.sh"
  fi

  if [ -L "/dev/cfr" ] || [ -f "/dev/cfr" ]; then
    rm -f "/dev/cfr"
  fi

  if [ -L "/dev/cfm" ] || [ -f "/dev/cfm" ]; then
    rm -f "/dev/cfm"
  fi

  pm uninstall com.finalpi.clashformagisk >/dev/null 2>&1 || true
}

rm_data
