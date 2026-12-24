#!/system/bin/sh

clash_dir="/data/adb/clash"
clash_run="${clash_dir}/run"
clash_pid="${clash_run}/mihomo.pid"

run_as_su() {
  su -c "$1"
}

stop_service() {
  echo "Service is shutting down"
  run_as_su "${clash_dir}/scripts/clash.iptables disable"
  run_as_su "${clash_dir}/scripts/clash.service stop"
}

start_service() {
  echo "Service is starting, please wait for a moment"
  run_as_su "${clash_dir}/scripts/clash.service start"
  run_as_su "${clash_dir}/scripts/clash.iptables enable"
}

if [ -f "${clash_pid}" ]; then
  PID=$(cat "${clash_pid}")
  if [ -n "${PID}" ] && [ -e "/proc/${PID}" ]; then
    stop_service
  else
    start_service
  fi
else
  start_service
fi
