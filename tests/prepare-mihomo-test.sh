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

echo "prepare_mihomo & iptables parsing regression tests passed (7/7 cases)"
