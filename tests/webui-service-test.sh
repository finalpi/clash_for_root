#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
test_dir="$(mktemp -d)"
trap 'rm -rf "${test_dir}"' EXIT

mkdir -p "${test_dir}/run" "${test_dir}/scripts"
cp "${repo_dir}/clash/settings.ini" "${test_dir}/settings.ini"
sed -i 's/\r$//' "${test_dir}/settings.ini"
sed -i "s#/data/adb/clash#${test_dir}#g" "${test_dir}/settings.ini"

busybox() {
  if [ "${TEST_SUBS_MODE:-0}" = 1 ] && [ "$1" = pidof ]; then echo 123; return; fi
  command "$@"
}
export -f busybox
export CLASH_DIR="${test_dir}"
export CLASH_SHELL="/usr/bin/bash"

control="${repo_dir}/clash/scripts/webui.service"

settings_output="$(bash "${control}" settings)"
grep -q '^network_mode=' <<<"${settings_output}"
grep -q '^subscription_urls=' <<<"${settings_output}"
default_urls="$(grep '^subscription_urls=' <<<"${settings_output}" | cut -d= -f2- | base64 -d)"
default_ssids="$(grep '^wifi_ssids=' <<<"${settings_output}" | cut -d= -f2- | base64 -d)"
[[ -z "${default_urls}" ]]
[[ -z "${default_ssids}" ]]
if grep -q '^bin_name=' <<<"${settings_output}"; then
  echo "bin_name should not be exposed as an editable setting" >&2
  exit 1
fi

# Fresh unconfigured state: no mihomo binary and comment-only config.yaml
mkdir -p "${test_dir}/mihomo"
printf '# placeholder comment only\n# second comment\n' > "${test_dir}/mihomo/config.yaml"
fresh_status="$(bash "${control}" status)"
fresh_installed="$(grep '^mihomo_installed=' <<<"${fresh_status}" | cut -d= -f2- | base64 -d)"
fresh_valid_cfg="$(grep '^has_valid_config=' <<<"${fresh_status}" | cut -d= -f2- | base64 -d)"
[[ "${fresh_installed}" == "false" ]]
[[ "${fresh_valid_cfg}" == "false" ]]

bash "${control}" set ipv6 dHJ1ZQ== >/dev/null
grep -q '^ipv6="true"$' "${test_dir}/settings.ini"

bash "${control}" set dns_hijack ZGlzYWJsZQ== >/dev/null
grep -q '^dns_hijack="disable"$' "${test_dir}/settings.ini"
if bash "${control}" set dns_hijack aW52YWxpZA== >/dev/null 2>&1; then
  echo "invalid dns_hijack value was accepted" >&2
  exit 1
fi
bash "${control}" set dns_hijack ZW5hYmxl >/dev/null
grep -q '^dns_hijack="enable"$' "${test_dir}/settings.ini"

bash "${control}" set use_ghproxy dHJ1ZQ== >/dev/null
grep -q '^use_ghproxy="true"$' "${test_dir}/settings.ini"

bash "${control}" set mihomo_stable ZGlzYWJsZQ== >/dev/null
grep -q '^mihomo_stable="disable"$' "${test_dir}/settings.ini"
if bash "${control}" set mihomo_stable aW52YWxpZA== >/dev/null 2>&1; then
  echo "invalid mihomo_stable value was accepted" >&2
  exit 1
fi
# Reset back to stable for subsequent assertions
bash "${control}" set mihomo_stable ZW5hYmxl >/dev/null
grep -q '^mihomo_stable="enable"$' "${test_dir}/settings.ini"

bash "${control}" set quic ZGlzYWJsZQ== >/dev/null
grep -q '^quic="disable"$' "${test_dir}/settings.ini"
bash "${control}" set quic ZW5hYmxl >/dev/null
grep -q '^quic="enable"$' "${test_dir}/settings.ini"

bash "${control}" set tproxy_port OTg5OQ== >/dev/null
grep -q '^tproxy_port="9899"$' "${test_dir}/settings.ini"
if bash "${control}" set tproxy_port ODA= >/dev/null 2>&1; then
  echo "privileged port < 1024 was unexpectedly accepted" >&2
  exit 1
fi
bash "${control}" set tproxy_port OTg5OA== >/dev/null

bash "${control}" set auto_update_interval MTI= >/dev/null
grep -q '^auto_update_interval="12"$' "${test_dir}/settings.ini"
bash "${control}" set auto_update_wifi_only dHJ1ZQ== >/dev/null
grep -q '^auto_update_wifi_only="true"$' "${test_dir}/settings.ini"

bash "${control}" set-manual true >/dev/null
test -f "${test_dir}/manual"
manual_status="$(bash "${control}" status | grep '^manual_mode=' | cut -d= -f2- | base64 -d)"
[[ "${manual_status}" == "true" ]]
bash "${control}" set-manual false >/dev/null
test ! -f "${test_dir}/manual"

# bin_name must be rejected as non-editable (Mihomo-only)
if bash "${control}" set bin_name c2luZy1ib3g= >/dev/null 2>&1; then
  echo "bin_name was unexpectedly accepted" >&2
  exit 1
fi

first_url="https://example.com/sub?token=a&name=first"
second_url='https://example.net/path?value=$safe'
encoded_urls="$(printf '%s' "${first_url}" | base64 -w0),$(printf '%s' "${second_url}" | base64 -w0)"
bash "${control}" set-subscriptions "${encoded_urls}" >/dev/null
bash -n "${test_dir}/settings.ini"

saved_urls="$(CLASH_DIR="${test_dir}" CLASH_SHELL="/usr/bin/bash" bash "${control}" settings | grep '^subscription_urls=' | cut -d= -f2- | base64 -d)"
[[ "${saved_urls}" == "${first_url}"$'\n'"${second_url}" ]]

first_ssid="Home WiFi"
second_ssid='Cafe $Guest'
encoded_ssids="$(printf '%s' "${first_ssid}" | base64 -w0),$(printf '%s' "${second_ssid}" | base64 -w0)"
bash "${control}" set-ssids "${encoded_ssids}" >/dev/null
bash -n "${test_dir}/settings.ini"
saved_ssids="$(CLASH_DIR="${test_dir}" CLASH_SHELL="/usr/bin/bash" bash "${control}" settings | grep '^wifi_ssids=' | cut -d= -f2- | base64 -d)"
[[ "${saved_ssids}" == "${first_ssid}"$'\n'"${second_ssid}" ]]

mkdir -p "${test_dir}/bin" "${test_dir}/mihomo"
for name in curl mihomo; do
  cp "${repo_dir}/tests/subscription-command-fixture.sh" "${test_dir}/bin/${name}"
done
cp "${repo_dir}/tests/subscription-command-fixture.sh" "${test_dir}/scripts/clash.service"
chmod +x "${test_dir}/bin/"* "${test_dir}/scripts/clash.service"

kernel_output="$(MIHOMO_RELEASE_JSON='{"tag_name":"v9.9.9"}' bash "${control}" kernel-info)"
current_kernel="$(grep '^current=' <<<"${kernel_output}" | cut -d= -f2- | base64 -d)"
latest_kernel="$(grep '^latest=' <<<"${kernel_output}" | cut -d= -f2- | base64 -d)"
[[ "${current_kernel}" == "v1.19.12" ]]
[[ "${latest_kernel}" == "v9.9.9" ]]

wifi_output=$'Network Id SSID Security type\n0            Home WiFi                        WPA2_PSK\n1            Cafe Guest                       WPA3_SAE\n2            Home WiFi                        WPA2_PSK'
wifi_status_output=$'Wifi is enabled\nWifi is connected to "Home WiFi"\nWifiInfo: SSID: "Home WiFi"'
saved_wifi_raw="$(SAVED_WIFI_OUTPUT="${wifi_output}" CURRENT_WIFI_OUTPUT="${wifi_status_output}" bash "${control}" saved-ssids)"
saved_wifi_output="$(grep '^saved_ssids=' <<<"${saved_wifi_raw}" | cut -d= -f2- | base64 -d)"
current_wifi_output="$(grep '^current_ssid=' <<<"${saved_wifi_raw}" | cut -d= -f2- | base64 -d)"
[[ "${saved_wifi_output}" == $'Home WiFi\nCafe Guest' ]]
[[ "${current_wifi_output}" == "Home WiFi" ]]

export PATH="${test_dir}/bin:${PATH}"
export TEST_SUBS_MODE=1
bash "${control}" set-subscriptions "$(printf '%s' "${first_url}" | base64 -w0)" >/dev/null
printf 'mode: direct\nexternal-controller: 0.0.0.0:9090\n' > "${test_dir}/mihomo/config.yaml"

status_output="$(bash "${control}" status)"
core_value="$(grep '^core=' <<<"${status_output}" | cut -d= -f2- | base64 -d)"
config_path_value="$(grep '^config_path=' <<<"${status_output}" | cut -d= -f2- | base64 -d)"
panel_url_value="$(grep '^panel_url=' <<<"${status_output}" | cut -d= -f2- | base64 -d)"
installed_value="$(grep '^mihomo_installed=' <<<"${status_output}" | cut -d= -f2- | base64 -d)"
valid_cfg_value="$(grep '^has_valid_config=' <<<"${status_output}" | cut -d= -f2- | base64 -d)"
[[ "${core_value}" == "mihomo" ]]
[[ "${config_path_value}" == "${test_dir}/mihomo/config.yaml" ]]
[[ "${panel_url_value}" == "http://127.0.0.1:9090/ui/" ]]
[[ "${installed_value}" == "true" ]]
[[ "${valid_cfg_value}" == "true" ]]

bash "${control}" subscription >/dev/null
grep -q 'downloaded fixture' "${test_dir}/mihomo/config.yaml"
for failure in TEST_DOWNLOAD_FAIL TEST_CONFIG_FAIL TEST_RESTART_FAIL; do
  printf 'mode: direct\n# original\n' > "${test_dir}/mihomo/config.yaml"
  if env "${failure}=1" bash "${control}" subscription >/dev/null 2>&1; then
    echo "${failure} incorrectly reported success" >&2; exit 1
  fi
  grep -q '# original' "${test_dir}/mihomo/config.yaml"
  test ! -d "${test_dir}/run/subscription-update.lock"
done

echo "webui.service tests passed (Mihomo-only, status, kernel-info, subscription success & rollback)"
