#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
test_dir="$(mktemp -d)"
trap 'rm -rf "${test_dir}"' EXIT

mkdir -p "${test_dir}/bin" "${test_dir}/run" "${test_dir}/scripts" "${test_dir}/mihomo"
cp "${repo_dir}/clash/settings.ini" "${test_dir}/settings.ini"
sed -i 's/\r$//' "${test_dir}/settings.ini"
sed -i "s#/data/adb/clash#${test_dir}#g" "${test_dir}/settings.ini"

# Syntax check all modified shell scripts
for f in \
  "${repo_dir}/clash/settings.ini" \
  "${repo_dir}/clash/scripts/clash.env" \
  "${repo_dir}/clash/scripts/clash.tool" \
  "${repo_dir}/clash/scripts/webui.service" \
  "${repo_dir}/customize.sh"; do
  bash -n "${f}"
done

# Create mock ip command simulating Android netd + Mihomo TUN (utun, rule 9002, rule 31000 -> wlan0)
cat > "${test_dir}/bin/ip" << 'EOF'
#!/usr/bin/env bash
case "$*" in
  "-4 rule show")
    cat << 'OUT'
0:	from all lookup local
9002:	from 0.0.0.0 iif lo lookup 2022
9002:	from 198.18.0.0/30 iif lo lookup 2022
11000:	from all iif lo oif wlan0 uidrange 0-0 lookup wlan0
31000:	from all fwmark 0x0/0xffff iif lo lookup wlan0
OUT
    ;;
  "-4 -o addr show dev wlan0 scope global")
    echo "25: wlan0    inet 192.168.1.67/24 brd 192.168.1.255 scope global wlan0"
    ;;
  "-4 route get 223.5.5.5 from 192.168.1.67")
    if [ "${MOCK_ROUTE_TUN:-0}" = "1" ]; then
      echo "223.5.5.5 from 192.168.1.67 dev utun table 2022"
    else
      echo "223.5.5.5 from 192.168.1.67 via 192.168.1.254 dev wlan0 table wlan0 uid 0"
    fi
    ;;
  *)
    exit 1
    ;;
esac
EOF
chmod +x "${test_dir}/bin/ip"

# Create mock curl that logs invocations and validates --interface & --resolve
curl_log="${test_dir}/curl.log"
cat > "${test_dir}/bin/curl" << EOF
#!/usr/bin/env bash
printf '%s\n' "\$*" >> "${curl_log}"
out_file=""
iface=""
resolve=""
url=""
while [ \$# -gt 0 ]; do
  case "\$1" in
    -o|--output) out_file="\$2"; shift 2 ;;
    --interface) iface="\$2"; shift 2 ;;
    --resolve) resolve="\$2"; shift 2 ;;
    --connect-timeout|--max-time|--max-redirs|--user-agent|-w) shift 2 ;;
    http://*|https://*) url="\$1"; shift ;;
    *) shift ;;
  esac
done

# Every direct mirror/DNS call in this test must bind to physical src_ip 192.168.1.67
if [ "\${MOCK_REQUIRE_IFACE:-1}" = "1" ] && [ "\${iface}" != "192.168.1.67" ]; then
  echo "mock curl: expected --interface 192.168.1.67, got '\${iface}' for \${url}" >&2
  exit 99
fi

case "\${url}" in
  "https://223.5.5.5/resolve?name=dead.example&type=A"|"https://223.6.6.6/resolve?name=dead.example&type=A"|"https://1.12.12.12/resolve?name=dead.example&type=A")
    echo '{"Status":3,"Question":{"name":"dead.example.","type":1}}'
    ;;
  "http://119.29.29.29/d?dn=dead.example")
    echo ""
    ;;
  "https://223.5.5.5/resolve?name=htmlblock.example&type=A")
    echo '{"Status":0,"Answer":[{"name":"htmlblock.example.","type":1,"data":"198.18.0.5"},{"name":"htmlblock.example.","type":1,"data":"203.0.113.10"}]}'
    ;;
  "https://223.5.5.5/resolve?name=gh-proxy.com&type=A")
    if [ "\${MOCK_DOH_FAIL:-0}" = "1" ]; then
      exit 7
    fi
    echo '{"Status":0,"Answer":[{"name":"gh-proxy.com.","TTL":231,"type":1,"data":"104.18.33.196"},{"name":"gh-proxy.com.","TTL":231,"type":1,"data":"172.64.145.202"}]}'
    ;;
  "https://223.6.6.6/resolve?name=gh-proxy.com&type=A"|"https://1.12.12.12/resolve?name=gh-proxy.com&type=A")
    if [ "\${MOCK_DOH_FAIL:-0}" = "1" ]; then
      exit 7
    fi
    echo '{"Status":0,"Answer":[{"name":"gh-proxy.com.","type":1,"data":"104.18.33.196"}]}'
    ;;
  "http://119.29.29.29/d?dn=gh-proxy.com")
    echo "198.18.1.1;104.18.40.152;172.64.145.202"
    ;;
  https://htmlblock.example/*)
    [ "\${resolve}" = "htmlblock.example:443:203.0.113.10" ] || { echo "bad resolve: \${resolve}" >&2; exit 98; }
    if [ -n "\${out_file}" ]; then
      printf '<!DOCTYPE html><html><body>Blocked</body></html>\n' > "\${out_file}"
    else
      printf '<!DOCTYPE html><html><body>Blocked</body></html>\n'
    fi
    ;;
  https://gh-proxy.com/https://api.github.com/repos/MetaCubeX/mihomo/releases/latest)
    [ "\${resolve}" = "gh-proxy.com:443:104.18.33.196,172.64.145.202" ] || { echo "bad resolve: \${resolve}" >&2; exit 98; }
    # Emit >150KB payload to guarantee Android mksh ARG_MAX safety (no huge argv to /system/bin/printf)
    if [ -n "\${out_file}" ]; then
      {
        printf '{"tag_name":"v1.19.36","pad":"'
        head -c 160000 /dev/zero | tr '\0' 'a'
        printf '"}\n'
      } > "\${out_file}"
    else
      echo '{"tag_name":"v1.19.36"}'
    fi
    ;;
  https://gh-proxy.com/https://api.github.com/repos/MetaCubeX/mihomo/releases/tags/Prerelease-Alpha)
    [ "\${resolve}" = "gh-proxy.com:443:104.18.33.196,172.64.145.202" ] || { echo "bad resolve: \${resolve}" >&2; exit 98; }
    if [ -n "\${out_file}" ]; then
      echo '{"assets":[{"name":"mihomo-android-arm64-v8-alpha-500a0d7.gz"}]}' > "\${out_file}"
    else
      echo '{"assets":[{"name":"mihomo-android-arm64-v8-alpha-500a0d7.gz"}]}'
    fi
    ;;
  https://gh-proxy.com/https://github.com/MetaCubeX/mihomo/releases/download/*)
    [ "\${resolve}" = "gh-proxy.com:443:104.18.33.196,172.64.145.202" ] || { echo "bad resolve: \${resolve}" >&2; exit 98; }
    printf 'FAKE_MIHOMO_BINARY_PAYLOAD' > "\${out_file}"
    ;;
  *)
    echo "mock curl: unexpected URL \${url}" >&2
    exit 22
    ;;
esac
EOF
chmod +x "${test_dir}/bin/curl"

# Mock mihomo -v for webui.service kernel-info test
cat > "${test_dir}/bin/mihomo" << 'EOF'
#!/usr/bin/env bash
echo "Mihomo Meta v1.19.12 android arm64"
EOF
chmod +x "${test_dir}/bin/mihomo"

busybox() {
  command "$@"
}
export -f busybox
export PATH="${test_dir}/bin:${PATH}"
export CLASH_DIR="${test_dir}"
export CLASH_SHELL="/usr/bin/bash"

scripts_dir="${repo_dir}/clash/scripts"
# shellcheck disable=SC1090
source "${repo_dir}/clash/scripts/clash.env"

# 1. URL classifier
gh_is_github_url "https://github.com/MetaCubeX/mihomo/releases/latest"
gh_is_github_url "https://raw.githubusercontent.com/MetaCubeX/meta-rules-dat/release/geosite.dat"
gh_is_github_url "https://api.github.com/repos/MetaCubeX/mihomo/releases/latest"
if gh_is_github_url "https://airport.example.com/sub?token=abc"; then
  echo "non-GitHub URL should not match gh_is_github_url" >&2
  exit 1
fi

# 2. Direct source IP detection (skips TUN 9002 / 198.18.x.x, verifies physical NIC route)
detected_ip="$(gh_detect_direct_src_ip)"
[[ "${detected_ip}" == "192.168.1.67" ]]
if MOCK_ROUTE_TUN=1 gh_detect_direct_src_ip >/dev/null 2>&1; then
  echo "gh_detect_direct_src_ip should fail when kernel routes src_ip into utun" >&2
  exit 1
fi

# 3. Direct DNS resolution: DoH JSON + DNSPod fallback + Fake-IP filtering
resolved_doh="$(gh_resolve_ipv4_direct "gh-proxy.com" "${test_dir}/bin/curl" "192.168.1.67")"
[[ "${resolved_doh}" == "104.18.33.196,172.64.145.202" ]]
resolved_fallback="$(MOCK_DOH_FAIL=1 gh_resolve_ipv4_direct "gh-proxy.com" "${test_dir}/bin/curl" "192.168.1.67")"
[[ "${resolved_fallback}" == "104.18.40.152,172.64.145.202" ]]
resolved_filtered="$(gh_resolve_ipv4_direct "htmlblock.example" "${test_dir}/bin/curl" "192.168.1.67")"
[[ "${resolved_filtered}" == "203.0.113.10" ]]

# 4. gh_direct_fetch skips NXDOMAIN mirror + rejects HTML block page -> succeeds on gh-proxy.com
ghproxy_mirrors="https://dead.example https://htmlblock.example https://gh-proxy.com"
fetch_out="$(gh_direct_fetch "https://api.github.com/repos/MetaCubeX/mihomo/releases/latest" 5 10 'tag_name')"
grep -q '"tag_name":"v1.19.36"' <<<"${fetch_out}"
(( ${#fetch_out} > 150000 ))

# 5. gh_direct_download skips NXDOMAIN + rejects HTML block page -> downloads binary cleanly
dl_target="${test_dir}/mihomo.gz"
gh_direct_download "${dl_target}" "https://github.com/MetaCubeX/mihomo/releases/download/v1.19.36/mihomo-android-arm64-v8-v1.19.36.gz" "clash_for_root" 5 10
[[ "$(cat "${dl_target}")" == "FAKE_MIHOMO_BINARY_PAYLOAD" ]]

# 6. End-to-end webui.service kernel-info with use_ghproxy=true (Stable + Alpha)
control="${repo_dir}/clash/scripts/webui.service"
bash "${control}" set use_ghproxy dHJ1ZQ== >/dev/null
bash "${control}" set mihomo_stable ZW5hYmxl >/dev/null
stable_info="$(ghproxy_mirrors="https://dead.example https://gh-proxy.com" bash "${control}" kernel-info)"
stable_latest="$(grep '^latest=' <<<"${stable_info}" | cut -d= -f2- | base64 -d)"
[[ "${stable_latest}" == "v1.19.36" ]]

bash "${control}" set mihomo_stable ZGlzYWJsZQ== >/dev/null
alpha_info="$(ghproxy_mirrors="https://dead.example https://gh-proxy.com" bash "${control}" kernel-info)"
alpha_latest="$(grep '^latest=' <<<"${alpha_info}" | cut -d= -f2- | base64 -d)"
[[ "${alpha_latest}" == "alpha-500a0d7" ]]

echo "gh-direct-bypass-test passed (TUN/iptables bypass, DNS fake-ip exclusion, mirror failover, webui kernel-info)"
