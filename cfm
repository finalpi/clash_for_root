#!/system/bin/sh

# Colors
RED='\033[1;31m'
GREEN='\033[1;32m'
YELLOW='\033[1;33m'
CYAN='\033[1;36m'
RESET='\033[0m'

# Check if the device has root access
if ! su -c 'echo root' >/dev/null 2>&1; then
  echo -e "${RED}Error: Device does not have root access.${RESET}"
  exit 1
fi

help() {
  echo -e "${CYAN}Usage: $0 {start|stop|s <args>|i <args>|u|x|r|t <args>}${RESET}\n"
  echo -e "  ${YELLOW}start${RESET}    : Start Mihomo (service and iptables)"
  echo -e "  ${YELLOW}stop${RESET}     : Stop Mihomo (iptables and service)"
  echo -e "  ${YELLOW}s <args>${RESET} : Run command to clash.service with extra arguments"
  echo -e "  ${YELLOW}i <args>${RESET} : Run command to clash.iptables with extra arguments"
  echo -e "  ${YELLOW}t <args>${RESET} : Run tools from clash.tool with extra arguments"
  echo -e "  ${YELLOW}u${RESET}        : API to upgrade Mihomo core (POST /upgrade)"
  echo -e "  ${YELLOW}x${RESET}        : API to upgrade Dashboard UI (POST /upgrade/ui)"
  echo -e "  ${YELLOW}r${RESET}        : API to restart Mihomo (POST /restart)"
  echo -e "  ${YELLOW}help${RESET}     : Show this help message"
}

post_ui() {
  local endpoint="$1"
  curl -s -X POST "http://127.0.0.1:9090${endpoint}" \
    && echo -e "${GREEN}Successfully POST to ${endpoint}${RESET}" \
    || echo -e "${RED}Failed to POST to ${endpoint}${RESET}"
}

case "$1" in
  start)
    echo -e "${YELLOW}Starting Mihomo...${RESET}"
    su -c '/data/adb/clash/scripts/clash.service start'
    su -c '/data/adb/clash/scripts/clash.iptables enable'
    ;;
  stop)
    echo -e "${YELLOW}Stopping Mihomo...${RESET}"
    su -c '/data/adb/clash/scripts/clash.iptables disable'
    su -c '/data/adb/clash/scripts/clash.service stop'
    ;;
  s)
    shift
    su -c "/data/adb/clash/scripts/clash.service $*"
    ;;
  i)
    shift
    su -c "/data/adb/clash/scripts/clash.iptables $*"
    ;;
  u)
    post_ui "/upgrade"
    ;;
  x)
    post_ui "/upgrade/ui"
    ;;
  r)
    post_ui "/restart"
    ;;
  t)
    shift
    su -c "/data/adb/clash/scripts/clash.tool $*"
    ;;
  help|-h|--help|"")
    help
    ;;
  *)
    echo -e "${RED}Unknown argument: $1${RESET}"
    help
    exit 1
    ;;
esac
