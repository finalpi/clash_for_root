#!/usr/bin/env bash
set -euo pipefail
shopt -s extglob

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
test_dir="$(mktemp -d)"
trap 'rm -rf "${test_dir}"' EXIT

busybox() { command "$@"; }
export -f busybox
log() { :; }

# Extract prepare_mihomo() directly from clash.service so tests exercise production code
eval "$(sed -n '/^prepare_mihomo()/,/^}/p' "${repo_dir}/clash/scripts/clash.service")"

tproxy_port="9898"
redir_port="9797"
ipv6="false"
packages_list=()
ignore_out_list=()
gid_list=()
proxy_mode="blacklist"

# Case 1: tproxy + commented `# tun:` before `dns:` + missing `listen:` + DoH without default-nameserver + CRLF
network_mode="tproxy"
mihomo_config="${test_dir}/case1.yaml"
printf 'port: 7890\r\n# tun:\r\ndns:\r\n  enable: true\r\n  ipv6: true\r\n  enhanced-mode: fake-ip\r\n  nameserver:\r\n    - https://doh.pub/dns-query\r\nrules:\r\n  - MATCH,DIRECT\r\n' > "${mihomo_config}"
prepare_mihomo
if grep -q $'\r' "${mihomo_config}"; then echo "Case 1 failed: CRLF remained" >&2; exit 1; fi
grep -q '^  enable: true$' "${mihomo_config}" || { echo "Case 1 failed: dns.enable was corrupted" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  listen: 0\.0\.0\.0:1053$' "${mihomo_config}" || { echo "Case 1 failed: dns.listen not injected" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  ipv6: false$' "${mihomo_config}" || { echo "Case 1 failed: dns.ipv6 not synced to false" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  default-nameserver:$' "${mihomo_config}" || { echo "Case 1 failed: default-nameserver not injected for DoH" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^tproxy-port: 9898$' "${mihomo_config}" || { echo "Case 1 failed: tproxy-port missing" >&2; exit 1; }
grep -q '^redir-port: 9797$' "${mihomo_config}" || { echo "Case 1 failed: redir-port missing" >&2; exit 1; }
grep -q '^external-controller: 0\.0\.0\.0:9090$' "${mihomo_config}" || { echo "Case 1 failed: external-controller missing" >&2; exit 1; }

# Case 2: tproxy + subscription has NO dns section at all
mihomo_config="${test_dir}/case2.yaml"
cat > "${mihomo_config}" <<'EOF'
mixed-port: 7890
mode: rule
rules:
  - MATCH,DIRECT
EOF
prepare_mihomo
grep -q '^dns:$' "${mihomo_config}" || { echo "Case 2 failed: dns section not added" >&2; exit 1; }
grep -q '^  enable: true$' "${mihomo_config}" || { echo "Case 2 failed: dns.enable missing" >&2; exit 1; }
grep -q '^  listen: 0\.0\.0\.0:1053$' "${mihomo_config}" || { echo "Case 2 failed: dns.listen missing" >&2; exit 1; }

# Case 3: tproxy + dns.enable: false + listen: 127.0.0.1:53 + respect-rules: true + tun.enable: true + auto-redirect: true
mihomo_config="${test_dir}/case3.yaml"
cat > "${mihomo_config}" <<'EOF'
dns:
  enable: false
  listen: 127.0.0.1:53
  respect-rules: true
  nameserver:
    - 223.5.5.5
tun:
  enable: true
  auto-redirect: true
  device: meta
EOF
prepare_mihomo
dns_block="$(sed -n '/^dns:/,/^tun:/p' "${mihomo_config}")"
tun_block="$(sed -n '/^tun:/,$p' "${mihomo_config}")"
grep -q '^  enable: true$' <<<"${dns_block}" || { echo "Case 3 failed: dns.enable not forced true" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  listen: 0\.0\.0\.0:1053$' <<<"${dns_block}" || { echo "Case 3 failed: port 53 / 127.0.0.1 not rewritten to 0.0.0.0:1053" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  proxy-server-nameserver:$' <<<"${dns_block}" || { echo "Case 3 failed: proxy-server-nameserver not added" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  enable: false$' <<<"${tun_block}" || { echo "Case 3 failed: tun.enable not disabled in tproxy mode" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  auto-redirect: false$' <<<"${tun_block}" || { echo "Case 3 failed: tun.auto-redirect not disabled" >&2; cat "${mihomo_config}" >&2; exit 1; }

# Case 4: tun mode + existing tun block with auto-redirect: true and multi-line exclude-package
network_mode="tun"
packages_list=("0:com.example.app" "com.second.app")
proxy_mode="blacklist"
mihomo_config="${test_dir}/case4.yaml"
cat > "${mihomo_config}" <<'EOF'
dns:
  enable: true
  listen: 0.0.0.0:1053
tun:
  enable: false
  auto-redirect: true
  stack: system
  exclude-package:
    - com.stale.pkg
    - com.another.stale
  mtu: 1500
EOF
prepare_mihomo
grep -q '^  enable: true$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 4 failed: tun.enable not enabled" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  auto-redirect: false$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 4 failed: tun.auto-redirect not disabled on Android" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  auto-route: true$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 4 failed: tun.auto-route not injected" >&2; exit 1; }
grep -q '^  auto-detect-interface: true$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 4 failed: tun.auto-detect-interface not injected" >&2; exit 1; }
grep -q '^  include-android-user: \[0, 10, 999\]$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 4 failed: include-android-user not injected" >&2; exit 1; }
grep -q '^  dns-hijack:$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 4 failed: dns-hijack not injected" >&2; exit 1; }
grep -q '^  exclude-package: \["com\.example\.app","com\.second\.app"\]$' "${mihomo_config}" || { echo "Case 4 failed: exclude-package mismatch" >&2; cat "${mihomo_config}" >&2; exit 1; }
if grep -q 'com\.stale\.pkg' "${mihomo_config}"; then echo "Case 4 failed: stale multi-line exclude-package item remained" >&2; cat "${mihomo_config}" >&2; exit 1; fi

# Case 5: tun mode + no tun section at all
packages_list=()
mihomo_config="${test_dir}/case5.yaml"
cat > "${mihomo_config}" <<'EOF'
dns:
  enable: true
  listen: 0.0.0.0:1053
EOF
prepare_mihomo
grep -q '^tun:$' "${mihomo_config}" || { echo "Case 5 failed: tun section not appended" >&2; exit 1; }
grep -q '^  auto-redirect: false$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 5 failed: appended tun must have auto-redirect: false" >&2; exit 1; }

# Case 6: tproxy + package filter forces redir-host & sniffer.enable: true without touching unrelated sections
network_mode="tproxy"
packages_list=("com.bank.app")
mihomo_config="${test_dir}/case6.yaml"
cat > "${mihomo_config}" <<'EOF'
dns:
  enable: true
  listen: 0.0.0.0:1053
  enhanced-mode: fake-ip
sniffer:
  enable: false
other:
  enable: false
EOF
prepare_mihomo
grep -q '^  enhanced-mode: redir-host$' <(sed -n '/^dns:/,/^sniffer:/p' "${mihomo_config}") || { echo "Case 6 failed: enhanced-mode not switched to redir-host" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  enable: true$' <(sed -n '/^sniffer:/,/^other:/p' "${mihomo_config}") || { echo "Case 6 failed: sniffer.enable not enabled" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  enable: false$' <(sed -n '/^other:/,$p' "${mihomo_config}") || { echo "Case 6 failed: unrelated other.enable was modified" >&2; cat "${mihomo_config}" >&2; exit 1; }

# Case 7: Verify clash.iptables parses dns port, fake-ip-range, and tun device cleanly even with CRLF and comments
mihomo_config="${test_dir}/case7.yaml"
printf 'mode: rule\r\ndns:\r\n  enable: true\r\n  # listen: 0.0.0.0:9999\r\n  listen: 0.0.0.0:1053\r\n  fake-ip-range: "198.18.0.1/16"\r\ntun:\r\n  enable: true\r\n  device: "meta"\r\n' > "${mihomo_config}"
network_mode="tun"
eval "$(sed -n '/^mihomo_mode=/,/^fi$/p' "${repo_dir}/clash/scripts/clash.iptables")"
[[ "${mihomo_dns_port}" == "1053" ]] || { echo "Case 7 failed: dns port=[${mihomo_dns_port}]" >&2; exit 1; }
[[ "${fake_ip_range}" == "198.18.0.1/16" ]] || { echo "Case 7 failed: fake_ip_range=[${fake_ip_range}]" >&2; exit 1; }
[[ "${tun_device}" == "meta" ]] || { echo "Case 7 failed: tun_device=[${tun_device}]" >&2; exit 1; }

# Case 8: ipv6=true syncs ipv6 & dns.ipv6 to true, replaces `- system` inside dns:, and appended tun uses mtu 1500
network_mode="tun"
ipv6="true"
packages_list=()
mihomo_config="${test_dir}/case8.yaml"
cat > "${mihomo_config}" <<'EOF'
ipv6: false
dns:
  enable: true
  ipv6: false
  listen: 0.0.0.0:1053
  nameserver-policy:
    'geosite:cn':
      - system
other:
  items:
    - system
EOF
prepare_mihomo
grep -q '^ipv6: true$' "${mihomo_config}" || { echo "Case 8 failed: top-level ipv6 not synced to true" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  ipv6: true$' <(sed -n '/^dns:/,/^other:/p' "${mihomo_config}") || { echo "Case 8 failed: dns.ipv6 not synced to true" >&2; cat "${mihomo_config}" >&2; exit 1; }
if grep -q '      - system$' <(sed -n '/^dns:/,/^other:/p' "${mihomo_config}"); then
  echo "Case 8 failed: - system inside dns was not replaced" >&2; cat "${mihomo_config}" >&2; exit 1
fi
grep -q '^      - 223\.5\.5\.5$' <(sed -n '/^dns:/,/^other:/p' "${mihomo_config}") || { echo "Case 8 failed: replacement nameserver missing" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^    - system$' <(sed -n '/^other:/,/^tun:/p' "${mihomo_config}") || { echo "Case 8 failed: unrelated - system outside dns was modified" >&2; cat "${mihomo_config}" >&2; exit 1; }
grep -q '^  mtu: 1500$' <(sed -n '/^tun:/,$p' "${mihomo_config}") || { echo "Case 8 failed: default tun mtu should be 1500" >&2; cat "${mihomo_config}" >&2; exit 1; }

# Case 9: find_packages_uid resolves both primary user 0 and dual-app user 999 + explicit user:pkg
eval "$(sed -n '/^find_packages_uid()/,/^}/p' "${repo_dir}/clash/scripts/clash.iptables")"
system_packages_file="${test_dir}/packages.list"
uid_list="${test_dir}/appuid.list"
android_user_dir="${test_dir}/data_user"
mkdir -p "${android_user_dir}/0/com.tencent.mm" "${android_user_dir}/999/com.tencent.mm" "${android_user_dir}/10/com.work.app"
cat > "${system_packages_file}" <<'EOF'
com.tencent.mm 10234 0 /data/user/0/com.tencent.mm default:targetSdkVersion=34 none 0 1
com.work.app 10500 0 /data/user/0/com.work.app default:targetSdkVersion=34 none 0 1
EOF
packages_list=("com.tencent.mm" "10:com.work.app")
find_packages_uid
grep -qx '10234' "${uid_list}" || { echo "Case 9 failed: missing user 0 uid" >&2; cat "${uid_list}" >&2; exit 1; }
grep -qx '99910234' "${uid_list}" || { echo "Case 9 failed: missing dual-app user 999 uid" >&2; cat "${uid_list}" >&2; exit 1; }
grep -qx '1010500' "${uid_list}" || { echo "Case 9 failed: missing explicit user 10 uid" >&2; cat "${uid_list}" >&2; exit 1; }

# Case 10: upxui preserves existing dashboard on bad archive & mask_sensitive_url masks tokens
eval "$(sed -n '/^mask_sensitive_url()/,/^}/p' "${repo_dir}/clash/scripts/clash.tool")"
masked="$(mask_sensitive_url 'curl -o out https://sub.example.com/api?token=abcdef123456&key=secret999')"
if grep -q 'abcdef123456\|secret999' <<<"${masked}"; then
  echo "Case 10 failed: sensitive query values not masked: ${masked}" >&2; exit 1
fi
eval "$(sed -n '/^upxui()/,/^}/p' "${repo_dir}/clash/scripts/clash.tool")"
clash_dir="${test_dir}/clash_xui"
mkdir -p "${clash_dir}/mihomo/dashboard"
echo '<h1>existing</h1>' > "${clash_dir}/mihomo/dashboard/index.html"
upfile() { echo '<html>404 Not Found</html>' > "$1"; return 0; }
if upxui >/dev/null 2>&1; then
  echo "Case 10 failed: upxui accepted invalid HTML error archive" >&2; exit 1
fi
grep -q '<h1>existing</h1>' "${clash_dir}/mihomo/dashboard/index.html" || { echo "Case 10 failed: existing dashboard was wiped on failure" >&2; exit 1; }

# Case 11: Static safety checks on shell scripts (syntax, non-destructive disable_ipv6, addrtype, tcp/53)
for script in \
  "${repo_dir}/customize.sh" \
  "${repo_dir}/clash_service.sh" \
  "${repo_dir}/uninstall.sh" \
  "${repo_dir}/build.sh" \
  "${repo_dir}/clash/settings.ini" \
  "${repo_dir}/clash/scripts/clash.env" \
  "${repo_dir}/clash/scripts/start.sh" \
  "${repo_dir}/clash/scripts/clash.iptables" \
  "${repo_dir}/clash/scripts/clash.service" \
  "${repo_dir}/clash/scripts/clash.tool" \
  "${repo_dir}/clash/scripts/net.inotify" \
  "${repo_dir}/clash/scripts/ctr.utils" \
  "${repo_dir}/clash/scripts/ctr.inotify" \
  "${repo_dir}/clash/scripts/webui.service"; do
  bash -n "${script}" || { echo "Case 11 failed: syntax error in ${script}" >&2; exit 1; }
done
if ! sed -n '/^  geox)/,/^    ;;/p' "${repo_dir}/clash/scripts/clash.tool" | grep -q 'update_geo="true"'; then
  echo "Case 11 failed: manual clash.tool geox must enable update_geo=true" >&2; exit 1
fi
if sed -n '/^disable_ipv6()/,/^}/p' "${repo_dir}/clash/scripts/clash.iptables" | grep -q 'disable_ipv6=1'; then
  echo "Case 11 failed: disable_ipv6 still sets kernel disable_ipv6=1" >&2; exit 1
fi
grep -q 'addrtype --dst-type LOCAL' "${repo_dir}/clash/scripts/clash.iptables" || { echo "Case 11 failed: addrtype LOCAL bypass missing" >&2; exit 1; }
grep -q -- '-p tcp --dport 53 -j REDIRECT' "${repo_dir}/clash/scripts/clash.iptables" || { echo "Case 11 failed: TCP port 53 redirect missing" >&2; exit 1; }
# BusyBox awk compatibility guards (POSIX ERE rejects empty branch `|)` and BusyBox rejects `%*s`)
if grep -qE 'sprintf\("%\*|\|\):53' "${repo_dir}/clash/scripts/clash.service"; then
  echo "Case 11 failed: BusyBox-incompatible awk syntax found in clash.service" >&2; exit 1
fi

echo "prepare_mihomo, iptables & tool regression tests passed (11/11 cases)"
