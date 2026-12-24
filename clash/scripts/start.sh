#!/system/bin/sh
# Validate settings.ini
if ! /system/bin/sh -n /data/adb/clash/settings.ini 2>"/data/adb/clash/run/settings_err.log"; then
  echo "Err: settings.ini contains a syntax error" | tee -a "/data/adb/clash/run/settings_err.log"
  exit 1
fi

scripts_dir="${0%/*}"
file_settings="/data/adb/clash/settings.ini"
moddir="/data/adb/modules/clash_for_root"
[ -d "${moddir}" ] || moddir="/data/adb/modules/clash_for_magisk"

# busybox Magisk/KSU/APatch
busybox="/data/adb/magisk/busybox"
[ -f "/data/adb/ksu/bin/busybox" ] && busybox="/data/adb/ksu/bin/busybox"
[ -f "/data/adb/ap/bin/busybox" ] && busybox="/data/adb/ap/bin/busybox"

wait_for_data_ready() {
  while [ ! -f "/data/system/packages.xml" ]; do
    sleep 1
  done
}

refresh_clash() {
  if [ -f "/data/adb/clash/run/mihomo.pid" ]; then
    "${scripts_dir}/clash.service" stop >/dev/null 2>&1
    "${scripts_dir}/clash.iptables" disable >/dev/null 2>&1
  fi
}

has_valid_config() {
  local cfg_name cfg_path
  cfg_name=$(sed -n 's/^name_mihomo_config="\([^"]*\)".*/\1/p' "${file_settings}" | head -n 1)
  cfg_path="/data/adb/clash/mihomo/${cfg_name:-config.yaml}"
  [ -s "${cfg_path}" ] && grep -Eq '^[[:space:]]*[^#[:space:]][^:]*:' "${cfg_path}"
}

start_service() {
  if [ ! -f "${moddir}/disable" ]; then
    if [ ! -x "/data/adb/clash/bin/mihomo" ] || ! has_valid_config; then
      [ -f "${moddir}/module.prop" ] && sed -Ei 's/^description=(\[.*][[:space:]]*)?/description=[ ⏳ Waiting for setup — open Clash for Root app ] /g' "${moddir}/module.prop"
      return 0
    fi
    "${scripts_dir}/clash.service" start >/dev/null 2>&1
  fi
}

enable_iptables() {
  PID=$($busybox pidof mihomo)
  if [ -n "${PID}" ]; then
    "${scripts_dir}/clash.iptables" enable >/dev/null 2>&1
  fi
}

net_inotifyd() {
  net_dir="/data/misc/net"
  ctr_dir="/data/misc/net/rt_tables"

  while [ ! -f "${ctr_dir}" ] && [ ! -d "${net_dir}" ]; do
    sleep 3
  done

  inotifyd "${scripts_dir}/ctr.inotify" "${ctr_dir}" >/dev/null 2>&1 &
  inotifyd "${scripts_dir}/net.inotify" "${net_dir}" >/dev/null 2>&1 &
}

start_inotifyd() {
  PIDs=($($busybox pidof inotifyd))
  for PID in "${PIDs[@]}"; do
    if grep -q -e "clash.inotify" -e "net.inotify" -e "ctr.inotify" "/proc/${PID}/cmdline" 2>/dev/null; then
      kill -9 "${PID}" 2>/dev/null
    fi
  done
  inotifyd "${scripts_dir}/clash.inotify" "${moddir}" >/dev/null 2>&1 &
  net_inotifyd
}

mkdir -p /data/adb/clash/run/
if [ -f "/data/adb/clash/manual" ]; then
  if [ -f "/data/adb/clash/run/mihomo.pid" ]; then
    rm -rf /data/adb/clash/run/mihomo.pid
  fi
  net_inotifyd
  exit 1
fi

if [ -f "${file_settings}" ] && [ -r "${file_settings}" ] && [ -s "${file_settings}" ]; then
  wait_for_data_ready
  refresh_clash
  start_service
  enable_iptables
fi

start_inotifyd
