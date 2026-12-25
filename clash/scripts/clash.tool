#!/system/bin/sh
# Validate settings.ini
if ! /system/bin/sh -n /data/adb/clash/settings.ini 2>"/data/adb/clash/run/settings_err.log"; then
  echo "Err: settings.ini contains a syntax error" | tee -a "/data/adb/clash/run/settings_err.log"
  exit 1
fi

scripts_dir="${0%/*}"
source /data/adb/clash/settings.ini
command -v gh_direct_download >/dev/null 2>&1 || {
  [ -f "${scripts_dir}/clash.env" ] && source "${scripts_dir}/clash.env"
}

# user agent
user_agent="clash_for_root"
# whether to use ghproxy direct-bypass mirrors for GitHub downloads (defaults from settings.ini)
use_ghproxy="${use_ghproxy:-false}"
# enable to download latest stable mihomo kernel; disable for alpha prerelease
mihomo_stable="${mihomo_stable:-enable}"

rev1="busybox wget --no-check-certificate -qO-"
if command -v curl >/dev/null 2>&1; then
  rev1="curl --fail --connect-timeout 15 --max-time 45 --insecure -sL"
elif [ -x "${bin_dir}/curl" ]; then
  rev1="${bin_dir}/curl --fail --connect-timeout 15 --max-time 45 --insecure -sL"
fi

mask_sensitive_url() {
  echo "$1" | sed -E 's/((token|key|password|secret)=[^&[:space:]]{4})[^&[:space:]]*/\1*****/gi'
}

# Download file with backup rollback on failure
upfile() {
  file="$1"
  update_url="$2"
  file_bak="${file}.bak"
  if [ -f "${file}" ]; then
    mv "${file}" "${file_bak}" || return 1
  fi

  # When GH mirror acceleration is enabled, bypass transparent proxy (TPROXY/REDIRECT/TUN/fake-ip)
  # and connect directly to healthy GitHub mirrors with automatic failover
  if [ "${use_ghproxy}" = "true" ] && gh_is_github_url "${update_url}"; then
    if gh_direct_download "${file}" "${update_url}" "${user_agent}" 30 180; then
      return 0
    fi
    if [ -f "${file_bak}" ]; then
      mv "${file_bak}" "${file}" || true
    else
      rm -f "${file}" || true
    fi
    log Error "Direct GH mirror download failed: $(mask_sensitive_url "${update_url}")"
    return 1
  fi

  curl_bin="$(command -v curl 2>/dev/null)"
  [ -x "${curl_bin}" ] || curl_bin="${bin_dir}/curl"
  if [ -x "${curl_bin}" ]; then
    request="${curl_bin} --fail --progress-bar -L --insecure --user-agent ${user_agent} --connect-timeout 30 --max-time 180 -o ${file} ${update_url}"
  else
    request="busybox wget --no-check-certificate --user-agent ${user_agent} -O ${file} ${update_url}"
  fi
  masked_request="$(mask_sensitive_url "${request}")"
  echo -e "${yellow}${masked_request}${normal}"

  ${request} >&2 || {
    if [ -f "${file_bak}" ]; then
      mv "${file_bak}" "${file}" || true
    else
      rm -f "${file}" || true
    fi
    log Error "Download ${masked_request} failed"
    return 1
  }
  if [ ! -s "${file}" ]; then
    if [ -f "${file_bak}" ]; then
      mv "${file_bak}" "${file}" || true
    else
      rm -f "${file}" || true
    fi
    log Error "Downloaded file is empty: ${masked_request}"
    return 1
  fi
  return 0
}

restart_service() {
  "${scripts_dir}/clash.service" restart
  PID=$(busybox pidof "${bin_name}")
  if [ -n "${PID}" ]; then
    log Debug "${bin_name} restart complete [$(date +"%F %R")]"
  else
    log Error "Failed to restart ${bin_name}."
    "${scripts_dir}/clash.iptables" disable >/dev/null 2>&1
  fi
}

check() {
  log Info "Checking configuration for <${bin_name}>..."
  if "${bin_path}" -t -d "${clash_dir}/mihomo" -f "${mihomo_config}" 2>/dev/null; then
    log Info "${mihomo_config} passed"
  else
    log Error "Configuration check failed for ${bin_name}"
    return 1
  fi
}

reload() {
  curl_command="$(command -v curl 2>/dev/null)"
  if [ ! -x "${curl_command}" ]; then
    if [ ! -x "${bin_dir}/curl" ]; then
      log Debug "${bin_dir}/curl not found, downloading..."
      upcurl || { log Error "Failed to install curl"; return 1; }
    fi
    curl_command="${bin_dir}/curl"
  fi

  if ! check; then
    log Error "Configuration check failed, aborting reload."
    return 1
  fi

  ip_port=$(busybox awk '!/^ *#/ && /^external-controller:/ {gsub(/\r/, ""); sub(/^[^:]*:[[:space:]]*/, ""); gsub(/["'\'' ]/, ""); print; exit}' "${mihomo_config}" 2>/dev/null)
  case "${ip_port}" in
    "") ip_port="127.0.0.1:9090" ;;
    :*) ip_port="127.0.0.1${ip_port}" ;;
    0.0.0.0:*) ip_port="127.0.0.1:${ip_port#0.0.0.0:}" ;;
  esac
  secret=$(busybox awk '!/^ *#/ && /^secret:/ {gsub(/\r/, ""); sub(/^[^:]*:[[:space:]]*/, ""); gsub(/["'\'' ]/, ""); print; exit}' "${mihomo_config}" 2>/dev/null)

  endpoint="http://${ip_port}/configs?force=true"
  if "${curl_command}" --fail -sS -X PUT \
    -H "Authorization: Bearer ${secret}" \
    "${endpoint}" \
    -d '{"path": "", "payload": ""}'; then
    log Info "${bin_name} configuration reloaded successfully."
  else
    log Error "${bin_name} configuration reload failed!"
    return 1
  fi
}

# Get latest static curl
upcurl() {
  local arch
  case $(uname -m) in
    "aarch64") arch="aarch64" ;;
    "armv7l"|"armv8l") arch="armv7" ;;
    "i686") arch="i686" ;;
    "x86_64") arch="amd64" ;;
    *)
      log Warning "Unsupported architecture: $(uname -m)"
      return 1
      ;;
  esac
  log Info "Detected architecture: $(uname -m) -> ${arch}"

  mkdir -p "${bin_dir}/backup"
  if [ -f "${bin_dir}/curl" ]; then
    log Info "Backing up existing curl to ${bin_dir}/backup/curl.bak"
    cp "${bin_dir}/curl" "${bin_dir}/backup/curl.bak" >/dev/null 2>&1
  fi

  log Info "Fetching latest static-curl version..."
  local latest_version=""
  if [ "${use_ghproxy}" = "true" ]; then
    latest_version=$(gh_direct_fetch "https://api.github.com/repos/stunnel/static-curl/releases/latest" 6 15 'tag_name' \
      | busybox sed -n 's/.*"tag_name"[[:space:]]*:[[:space:]]*"\([0-9.]*\)".*/\1/p' | head -n 1)
  else
    latest_version=$($rev1 "https://api.github.com/repos/stunnel/static-curl/releases/latest" \
      | busybox sed -n 's/.*"tag_name"[[:space:]]*:[[:space:]]*"\([0-9.]*\)".*/\1/p' | head -n 1)
    if [ -z "${latest_version}" ]; then
      latest_version=$($rev1 "https://api.github.com/repos/stunnel/static-curl/releases" \
        | grep "tag_name" | busybox grep -oE "[0-9.]*" | head -1)
    fi
  fi

  if [ -z "${latest_version}" ]; then
    log Error "Failed to retrieve latest static-curl version."
    return 1
  fi
  log Info "Latest curl version: ${latest_version}"

  local download_link="https://github.com/stunnel/static-curl/releases/download/${latest_version}/curl-linux-${arch}-glibc-${latest_version}.tar.xz"
  log Info "Downloading from: ${download_link}"
  if ! upfile "${bin_dir}/curl.tar.xz" "${download_link}"; then
    log Error "Failed to download curl binary."
    return 1
  fi

  log Info "Extracting ${bin_dir}/curl.tar.xz..."
  if busybox tar -xJf "${bin_dir}/curl.tar.xz" -C "${bin_dir}" >/dev/null; then
    log Info "Extraction successful."
  else
    log Error "Failed to extract ${bin_dir}/curl.tar.xz"
    rm -f "${bin_dir}/curl.tar.xz"
    if cp "${bin_dir}/backup/curl.bak" "${bin_dir}/curl" >/dev/null 2>&1; then
      log Info "Restored curl from backup."
    else
      log Error "Failed to restore curl from backup."
    fi
    return 1
  fi

  chown "${clash_user_group}" "${bin_dir}/curl"
  chmod 0700 "${bin_dir}/curl"

  rm -f "${bin_dir}/curl.tar.xz" "${bin_dir}/SHA256SUMS"
  log Info "Curl update process completed."
}

# Get latest yq
upyq() {
  local arch platform
  case $(uname -m) in
    "aarch64") arch="arm64"; platform="android" ;;
    "armv7l"|"armv8l") arch="arm"; platform="android" ;;
    "i686") arch="386"; platform="android" ;;
    "x86_64") arch="amd64"; platform="android" ;;
    *)
      log Warning "Unsupported architecture: $(uname -m)"
      return 1
      ;;
  esac
  log Info "Detected architecture: $(uname -m) -> platform=${platform}, arch=${arch}"

  mkdir -p "${bin_dir}/backup"
  if [ -f "${bin_dir}/yq" ]; then
    log Info "Backing up existing yq to ${bin_dir}/backup/yq.bak"
    cp "${bin_dir}/yq" "${bin_dir}/backup/yq.bak" >/dev/null 2>&1
  fi

  local download_link="https://github.com/taamarin/yq/releases/download/prerelease/yq_${platform}_${arch}"
  log Info "Downloading yq from: ${download_link}"
  if ! upfile "${bin_dir}/yq" "${download_link}"; then
    log Error "Failed to download yq binary."
    if cp "${bin_dir}/backup/yq.bak" "${bin_dir}/yq" >/dev/null 2>&1; then
      log Info "Restored yq from backup."
    else
      log Error "Failed to restore yq from backup."
    fi
    return 1
  fi

  chown "${clash_user_group}" "${bin_dir}/yq"
  chmod 0700 "${bin_dir}/yq"
  rm -f "${bin_dir}/yq.bak"
  log Info "yq update process completed."
}

# Check and update GeoIP and GeoSite for Mihomo
upgeox() {
  geodata_mode=$(busybox awk '!/^ *#/ && /geodata-mode:*./{print $2}' "${mihomo_config}" 2>/dev/null)
  [ -z "${geodata_mode}" ] && geodata_mode=false

  if [ "${geodata_mode}" = "false" ]; then
    geoip_file="${clash_dir}/mihomo/Country.mmdb"
    geoip_url="https://github.com/MetaCubeX/meta-rules-dat/raw/release/country-lite.mmdb"
  else
    geoip_file="${clash_dir}/mihomo/GeoIP.dat"
    geoip_url="https://github.com/MetaCubeX/meta-rules-dat/raw/release/geoip-lite.dat"
  fi
  geosite_file="${clash_dir}/mihomo/GeoSite.dat"
  geosite_url="https://github.com/MetaCubeX/meta-rules-dat/raw/release/geosite.dat"

  if [ "${update_geo}" = "true" ]; then
    log Info "${bin_name} daily updates GeoX → $(date)"

    log Info "Downloading GeoIP file from: ${geoip_url}"
    if upfile "${geoip_file}" "${geoip_url}"; then
      log Info "GeoIP file updated: ${geoip_file}"
    else
      log Error "Failed to download GeoIP file."
      return 1
    fi

    log Info "Downloading GeoSite file from: ${geosite_url}"
    if upfile "${geosite_file}" "${geosite_url}"; then
      log Info "GeoSite file updated: ${geosite_file}"
    else
      log Error "Failed to download GeoSite file."
      return 1
    fi

    log Info "Cleaning old backup files..."
    find "${clash_dir}/mihomo" -maxdepth 1 -type f \( -name "*.db.bak" -o -name "*.dat.bak" -o -name "*.mmdb.bak" \) -delete >/dev/null

    log Info "${bin_name} GeoX update completed → $(date)"
    return 0
  else
    log Info "Geo update disabled, skipping."
    return 1
  fi
}

# Check and update Mihomo subscription
upsubs() {
  yq="yq"
  if ! command -v yq >/dev/null 2>&1; then
    if [ "${renew}" != "true" ] && [ ! -e "${bin_dir}/yq" ]; then
      log Debug "yq file not found, starting download from GitHub"
      "${scripts_dir}/clash.tool" upyq
    fi
    yq="${bin_dir}/yq"
  fi

  if [ -n "${subscription_url_mihomo[*]}" ]; then
    if [ "${update_subscription}" = "true" ]; then
      log Info "${bin_name} daily updates subscription → $(date)"

      if [ "${renew}" = "true" ]; then
        urls=("${subscription_url_mihomo[0]}")
        cfgs=("${name_provide_mihomo_config[0]}")
      else
        if [ "${#subscription_url_mihomo[@]}" -ne "${#name_provide_mihomo_config[@]}" ]; then
          log Error "Mismatch: subscription_url_mihomo (${#subscription_url_mihomo[@]}) != name_provide_mihomo_config (${#name_provide_mihomo_config[@]})"
          return 1
        fi
        urls=("${subscription_url_mihomo[@]}")
        cfgs=("${name_provide_mihomo_config[@]}")
      fi

      for i in "${!urls[@]}"; do
        sub_url="${urls[$i]}"
        mihomo_provide_config="${mihomo_provide_path}/${cfgs[$i]}"

        enhanced=false
        update_file_name="${mihomo_config}.candidate.$$"
        if [ "${renew}" != "true" ]; then
          enhanced=true
          update_file_name="${mihomo_config}.subscription"
        fi

        token_url=$(echo "${sub_url}" | sed -E 's/(token=[^&]{6})[^&]*/\1*****/')
        log Debug "Downloading ${token_url} → ${update_file_name}"
        if upfile "${update_file_name}" "${sub_url}"; then
          if [ ! -s "${update_file_name}" ]; then
            rm -f "${update_file_name}"
            log Error "Downloaded subscription is empty"
            return 1
          fi
          sed -i 's/\r$//' "${update_file_name}"
          log Info "${update_file_name} saved"

          if [ "${enhanced}" = "true" ]; then
            mkdir -p "$(dirname "${mihomo_provide_config}")"

            if ${yq} 'has("proxies")' "${update_file_name}" | grep -q "true"; then
              ${yq} '.proxies' "${update_file_name}" > "${mihomo_provide_config}"
              ${yq} -i '{"proxies": .}' "${mihomo_provide_config}"

              if [ "${custom_rules_subs}" = "true" ]; then
                if ${yq} '.rules' "${update_file_name}" >/dev/null 2>&1; then
                  ${yq} '.rules' "${update_file_name}" > "${mihomo_provide_rules}"
                  ${yq} -i '{"rules": .}' "${mihomo_provide_rules}"
                  ${yq} -i 'del(.rules)' "${mihomo_config}"
                  cat "${mihomo_provide_rules}" >> "${mihomo_config}"
                fi
              fi

              log Info "subscription success"
              log Info "Update subscription $(date +"%F %R")"
              [ -f "${update_file_name}.bak" ] && rm -f "${update_file_name}.bak"

            elif ${yq} '.. | select(tag == "!!str")' "${update_file_name}" | grep -qE "vless://|vmess://|ss://|hysteria2://|hysteria://|trojan://|tuic://|wireguard://|socks5://|http://|snell://|mieru://|anytls://"; then
              mv "${update_file_name}" "${mihomo_provide_config}"
            elif grep -qE '^[A-Za-z0-9+/=[:space:]]+$' "${update_file_name}"; then
              if busybox base64 -d "${update_file_name}" >/dev/null 2>&1; then
                log Debug "File is valid Base64"
                mv "${update_file_name}" "${mihomo_provide_config}"
              else
                log Error "File is not valid Base64"
                return 1
              fi
            else
              log Error "${update_file_name} Unknown file format: cannot detect proxies, subscription URLs, or valid Base64"
              return 1
            fi
          else
            if ! "${bin_path}" -t -d "${clash_dir}/mihomo" -f "${update_file_name}" >/dev/null 2>&1; then
              rm -f "${update_file_name}"
              log Error "Mihomo rejected downloaded subscription; existing configuration retained"
              return 1
            fi
            [ -f "${mihomo_config}" ] && cp -p "${mihomo_config}" "${mihomo_config}.bak"
            mv "${update_file_name}" "${mihomo_config}"
            if [ -f "${clash_pid}" ] && kill -0 "$(<"${clash_pid}" 2>/dev/null)" 2>/dev/null; then
              if ! "${scripts_dir}/clash.service" restart >/dev/null 2>&1; then
                log Error "Restart failed with new subscription; restoring backup configuration"
                [ -f "${mihomo_config}.bak" ] && cp -p "${mihomo_config}.bak" "${mihomo_config}"
                "${scripts_dir}/clash.service" restart >/dev/null 2>&1 || true
                return 1
              fi
            fi
            log Info "${bin_name} subscription update completed → $(date)"
            return 0
          fi
        else
          log Error "update ${bin_name} subscription failed → ${token_url}"
          return 1
        fi
      done
      log Info "All subscriptions updated → $(date)"
      return 0
    else
      log Warning "update subscription: ${update_subscription}"
      return 1
    fi
  else
    log Warning "${bin_name} subscription url is empty..."
    return 0
  fi
}

# Update Mihomo kernel
upkernel() {
  mkdir -p "${bin_dir}/backup"
  if [ -f "${bin_path}" ]; then
    cp "${bin_path}" "${bin_dir}/backup/${bin_name}.bak" >/dev/null 2>&1
  fi

  case $(uname -m) in
    "aarch64") arch="arm64-v8"; platform="android" ;;
    "armv7l"|"armv8l") arch="armv7"; platform="linux" ;;
    "i686") arch="386"; platform="linux" ;;
    "x86_64") arch="amd64"; platform="linux" ;;
    *) log Warning "Unsupported architecture: $(uname -m)"; return 1 ;;
  esac

  file_kernel="${bin_name}-${arch}"
  download_link="https://github.com/MetaCubeX/mihomo/releases"
  log Info "Updating Mihomo kernel from ${download_link}"

  if [ "${mihomo_stable}" = "enable" ]; then
    log Info "Fetching latest stable version..."
    if [ "${use_ghproxy}" = "true" ]; then
      log Info "Querying stable release directly via GH mirror (bypassing transparent proxy)..."
      latest_version=$(gh_direct_fetch "https://api.github.com/repos/MetaCubeX/mihomo/releases/latest" 6 15 'tag_name' \
        | busybox sed -n 's/.*"tag_name"[[:space:]]*:[[:space:]]*"\(v[0-9.]*\)".*/\1/p' | head -n 1)
    else
      latest_version=$($rev1 "https://api.github.com/repos/MetaCubeX/mihomo/releases/latest" \
        | grep "tag_name" | busybox grep -oE "v[0-9.]*" | head -1)
    fi
    if [ -z "${latest_version}" ]; then
      log Error "Failed to retrieve latest stable version."
      return 1
    fi
    tag="${latest_version}"
    log Info "Latest stable version: ${tag}"
  else
    log Info "Fetching latest alpha (Prerelease) version..."
    tag="Prerelease-Alpha"
    if [ "${use_ghproxy}" = "true" ]; then
      log Info "Querying alpha release directly via GH mirror (bypassing transparent proxy)..."
      latest_version=$(gh_direct_fetch "https://api.github.com/repos/MetaCubeX/mihomo/releases/tags/${tag}" 6 15 'alpha-' \
        | busybox grep -oE "alpha-[0-9a-z]+" | head -n 1)
    else
      latest_version=$($rev1 "${download_link}/expanded_assets/${tag}" \
        | busybox grep -oE "alpha-[0-9a-z]+" | head -1)
      if [ -z "${latest_version}" ]; then
        latest_version=$($rev1 "https://api.github.com/repos/MetaCubeX/mihomo/releases/tags/${tag}" \
          | busybox grep -oE "alpha-[0-9a-z]+" | head -1)
      fi
    fi
    if [ -z "${latest_version}" ]; then
      log Error "Failed to retrieve latest alpha version."
      return 1
    fi
    log Info "Latest alpha version: ${latest_version}"
  fi

  filename="mihomo-${platform}-${arch}-${latest_version}"
  log Info "Preparing to download: ${filename}.gz"

  full_url="${download_link}/download/${tag}/${filename}.gz"
  log Info "Downloading from: ${full_url}"
  if upfile "${clash_dir}/${file_kernel}.gz" "${full_url}"; then
    log Info "Download completed successfully: ${clash_dir}/${file_kernel}.gz"
    log Info "Installing kernel..."
    xkernel
  else
    log Error "Failed to download mihomo binary."
    return 1
  fi
}

# Extract, validate, and install Mihomo kernel with rollback on failure
xkernel() {
  gunzip_command="gunzip"
  if ! command -v gunzip >/dev/null 2>&1; then
    gunzip_command="busybox gunzip"
    log Info "Using busybox gunzip"
  else
    log Info "Using system gunzip"
  fi

  mkdir -p "${bin_dir}"

  log Info "Extracting kernel: ${clash_dir}/${file_kernel}.gz"
  if ${gunzip_command} -f "${clash_dir}/${file_kernel}.gz" >/dev/null 2>&1; then
    log Info "Extraction successful: ${clash_dir}/${file_kernel}"
    chmod 0755 "${clash_dir}/${file_kernel}"
    if ! "${clash_dir}/${file_kernel}" -v >/dev/null 2>&1; then
      log Error "Extracted kernel failed executable self-check; keeping previous binary."
      rm -f "${clash_dir}/${file_kernel}" "${clash_dir}/${file_kernel}.gz"
      return 1
    fi

    log Info "Moving kernel to ${bin_path}"
    if mv "${clash_dir}/${file_kernel}" "${bin_path}"; then
      log Info "Kernel moved successfully."
      chown "${clash_user_group}" "${bin_path}"
      chmod 6755 "${bin_path}"

      if [ -f "${clash_pid}" ]; then
        log Info "Restarting ${bin_name} service..."
        restart_service
        if [ -z "$(busybox pidof "${bin_name}")" ] && [ -f "${bin_dir}/backup/${bin_name}.bak" ]; then
          log Error "New kernel failed to start; restoring backup binary."
          cp -f "${bin_dir}/backup/${bin_name}.bak" "${bin_path}"
          chown "${clash_user_group}" "${bin_path}"
          chmod 6755 "${bin_path}"
          restart_service
          find "${clash_dir}" -maxdepth 1 -type f -name "${file_kernel}.*" -delete >/dev/null 2>&1
          return 1
        fi
      else
        log Debug "${bin_name} does not need to be restarted."
      fi
    else
      log Error "Failed to move the extracted kernel."
      return 1
    fi
  else
    log Error "Failed to extract kernel: ${clash_dir}/${file_kernel}.gz"
    rm -f "${clash_dir}/${file_kernel}.gz"
    return 1
  fi

  find "${clash_dir}" -maxdepth 1 -type f -name "${file_kernel}.*" -delete >/dev/null 2>&1
}

# Check and update Dashboard UI (Zashboard) safely using staged extraction
upxui() {
  xdashboard="mihomo/dashboard"
  target_dir="${clash_dir}/${xdashboard}"
  file_dashboard="${clash_dir}/${xdashboard}.zip"
  staging_dir="${clash_dir}/${xdashboard}.staging.$$"
  url="https://github.com/Zephyruso/zashboard/archive/gh-pages.zip"
  dir_name="zashboard-gh-pages"

  if ! upfile "${file_dashboard}" "${url}"; then
    log Error "Failed to download dashboard; existing dashboard preserved."
    return 1
  fi

  if command -v unzip >/dev/null 2>&1; then
    unzip_command="unzip"
    log Info "Using system unzip"
  else
    unzip_command="busybox unzip"
    log Info "Using busybox unzip"
  fi

  rm -rf "${staging_dir}"
  mkdir -p "${staging_dir}"

  log Info "Extracting dashboard from ${file_dashboard}..."
  if ! "${unzip_command}" -o "${file_dashboard}" "${dir_name}/*" -d "${staging_dir}" >/dev/null 2>&1; then
    log Error "Failed to extract dashboard archive; existing dashboard preserved."
    rm -rf "${staging_dir}" "${file_dashboard}" "${file_dashboard}.bak"
    return 1
  fi

  if [ ! -s "${staging_dir}/${dir_name}/index.html" ]; then
    log Error "Extracted dashboard missing index.html; existing dashboard preserved."
    rm -rf "${staging_dir}" "${file_dashboard}" "${file_dashboard}.bak"
    return 1
  fi

  mkdir -p "${target_dir}"
  rm -rf "${target_dir:?}/"*
  mv -f "${staging_dir}/${dir_name}"/* "${target_dir}/"

  log Info "Cleaning up temporary files"
  rm -rf "${staging_dir}" "${file_dashboard}" "${file_dashboard}.bak"

  log Info "Dashboard update completed successfully"
  return 0
}

cgroup_blkio() {
  local pid_file="$1"
  local fallback_weight="${2:-900}"

  if [ -z "$pid_file" ] || [ ! -f "$pid_file" ]; then
    log Warning "PID file missing or invalid: $pid_file"
    return 1
  fi

  local PID
  PID=$(<"$pid_file" 2>/dev/null)
  if [ -z "$PID" ] || ! kill -0 "$PID" >/dev/null 2>&1; then
    log Warning "Invalid or dead PID: $PID"
    return 1
  fi

  # Support cgroup v2 io controller when present
  local cg2_path
  cg2_path=$(mount | busybox awk '$5 == "cgroup2" {print $3; exit}')
  if [ -n "${cg2_path}" ] && [ -f "${cg2_path}/cgroup.controllers" ] && grep -qw "io" "${cg2_path}/cgroup.controllers"; then
    local target="${cg2_path}/${bin_name:-mihomo}"
    mkdir -p "${target}" 2>/dev/null || return 1
    if [ -w "${target}/io.weight" ]; then
      local v2_weight="${fallback_weight}"
      [ "${v2_weight}" -gt 10000 ] 2>/dev/null && v2_weight=10000
      echo "default ${v2_weight}" > "${target}/io.weight" 2>/dev/null || true
    fi
    if echo "${PID}" > "${target}/cgroup.procs" 2>/dev/null; then
      log Info "Assigned PID ${PID} to cgroup v2 ${target}"
      return 0
    fi
    return 1
  fi

  if [ -z "$blkio_path" ]; then
    blkio_path=$(mount | busybox awk '/blkio/ {print $3}' | head -1)
    if [ -z "$blkio_path" ] || [ ! -d "$blkio_path" ]; then
      log Warning "blkio cgroup path not found (kernel may not expose blkio/io controller)"
      return 1
    fi
  fi

  local target="${blkio_path}/clash"
  mkdir -p "$target" 2>/dev/null || return 1
  [ -w "${target}/blkio.weight" ] && echo "$fallback_weight" > "${target}/blkio.weight" 2>/dev/null || true

  if echo "$PID" > "${target}/cgroup.procs" 2>/dev/null; then
    log Info "Assigned PID $PID to $target"
    return 0
  fi
  return 1
}

cgroup_memcg() {
  local pid_file="$1"
  local raw_limit="$2"

  if [ -z "$pid_file" ] || [ ! -f "$pid_file" ]; then
    log Warning "PID file missing or invalid: $pid_file"
    return 1
  fi

  if [ -z "$raw_limit" ]; then
    log Warning "memcg limit not specified"
    return 1
  fi

  local limit
  case "$raw_limit" in
    *[Mm]) limit=$(( ${raw_limit%[Mm]} * 1024 * 1024 )) ;;
    *[Gg]) limit=$(( ${raw_limit%[Gg]} * 1024 * 1024 * 1024 )) ;;
    *[Kk]) limit=$(( ${raw_limit%[Kk]} * 1024 )) ;;
    *[0-9]) limit=$raw_limit ;;
    *)
      log Warning "Invalid memcg limit format: $raw_limit"
      return 1
      ;;
  esac

  local PID
  PID=$(<"$pid_file" 2>/dev/null)
  if [ -z "$PID" ] || ! kill -0 "$PID" >/dev/null 2>&1; then
    log Warning "Invalid or dead PID: $PID"
    return 1
  fi

  local name="${bin_name:-mihomo}"
  # Support cgroup v2 unified hierarchy first (Android 12+)
  local cg2_path
  cg2_path=$(mount | busybox awk '$5 == "cgroup2" {print $3; exit}')
  if [ -n "${cg2_path}" ] && [ -f "${cg2_path}/cgroup.controllers" ] && grep -qw "memory" "${cg2_path}/cgroup.controllers"; then
    local target="${cg2_path}/${name}"
    mkdir -p "${target}" 2>/dev/null || return 1
    if [ -w "${target}/memory.max" ] && echo "${limit}" > "${target}/memory.max" 2>/dev/null \
      && echo "${PID}" > "${target}/cgroup.procs" 2>/dev/null; then
      log Info "Set cgroup v2 memory.max for ${name}: ${limit} bytes (PID ${PID})"
      return 0
    fi
  fi

  if [ -z "$memcg_path" ]; then
    memcg_path=$(mount | grep cgroup | busybox awk '/memory/{print $3}' | head -1)
    if [ -z "$memcg_path" ] || [ ! -d "$memcg_path" ]; then
      log Warning "memcg path could not be determined"
      return 1
    fi
  fi

  local target="${memcg_path}/${name}"
  mkdir -p "$target" 2>/dev/null || return 1

  if [ -w "${target}/memory.limit_in_bytes" ] \
    && echo "$limit" > "${target}/memory.limit_in_bytes" 2>/dev/null \
    && echo "$PID" > "${target}/cgroup.procs" 2>/dev/null; then
    log Info "Set memory limit for $name: ${limit} bytes (PID $PID)"
    return 0
  fi
  return 1
}

cgroup_cpuset() {
  local pid_file="${1}"
  local cores="${2}"

  if [ -z "${pid_file}" ] || [ ! -f "${pid_file}" ]; then
    log Warning "Missing or invalid PID file: ${pid_file}"
    return 1
  fi

  local PID
  PID=$(<"${pid_file}" 2>/dev/null)
  if [ -z "$PID" ] || ! kill -0 "$PID" >/dev/null 2>&1; then
    log Warning "PID $PID from ${pid_file} is not valid or not running"
    return 1
  fi

  if [ -z "${cores}" ]; then
    local total_core
    total_core=$(nproc --all 2>/dev/null)
    if [ -z "$total_core" ] || [ "$total_core" -le 0 ]; then
      log Warning "Failed to detect CPU cores"
      return 1
    fi
    cores="0-$((total_core - 1))"
  fi

  if [ -z "${cpuset_path}" ]; then
    cpuset_path=$(mount | grep cgroup | busybox awk '/cpuset/{print $3}' | head -1)
    if [ -z "${cpuset_path}" ] || [ ! -d "${cpuset_path}" ]; then
      log Warning "cpuset path not found"
      return 1
    fi
  fi

  # Create a dedicated child cpuset group instead of mutating system foreground/top-app CPU masks
  local name="${bin_name:-mihomo}"
  local cpuset_target="${cpuset_path}/${name}"
  if mkdir -p "${cpuset_target}" 2>/dev/null && [ -w "${cpuset_target}/cpus" ]; then
    local parent_mems="0"
    [ -r "${cpuset_path}/mems" ] && parent_mems=$(cat "${cpuset_path}/mems" 2>/dev/null)
    echo "${parent_mems:-0}" > "${cpuset_target}/mems" 2>/dev/null || true
    echo "${cores}" > "${cpuset_target}/cpus" 2>/dev/null || true
    if echo "${PID}" > "${cpuset_target}/cgroup.procs" 2>/dev/null; then
      log Info "Assigned PID ${PID} to ${cpuset_target} with CPU cores [${cores}]"
      return 0
    fi
  fi

  # Fallback: join existing foreground/top-app group WITHOUT modifying its system cpus mask
  for candidate in "${cpuset_path}/foreground" "${cpuset_path}/top-app" "${cpuset_path}/apps"; do
    if [ -d "${candidate}" ] && echo "${PID}" > "${candidate}/cgroup.procs" 2>/dev/null; then
      log Info "Assigned PID ${PID} to existing cpuset ${candidate}"
      return 0
    fi
  done

  log Warning "Failed to assign PID ${PID} to cpuset"
  return 1
}

case "$1" in
  check)
    check
    ;;
  memcg|cpuset|blkio)
    case "$1" in
      memcg)
        memcg_path=""
        cgroup_memcg "${clash_pid}" "${memcg_limit}"
        ;;
      cpuset)
        cpuset_path=""
        cgroup_cpuset "${clash_pid}" "${allow_cpu}"
        ;;
      blkio)
        blkio_path=""
        cgroup_blkio "${clash_pid}" "${weight}"
        ;;
    esac
    ;;
  geosub)
    upgeox
    upsubs
    if [ "${renew}" != "true" ] && [ -f "${clash_pid}" ]; then
      kill -0 "$(<"${clash_pid}" 2>/dev/null)" 2>/dev/null && reload
    fi
    ;;
  geox)
    update_geo="true"
    upgeox
    if [ -f "${clash_pid}" ]; then
      kill -0 "$(<"${clash_pid}" 2>/dev/null)" 2>/dev/null && reload
    fi
    ;;
  subs)
    upsubs
    if [ "${renew}" != "true" ] && [ -f "${clash_pid}" ]; then
      kill -0 "$(<"${clash_pid}" 2>/dev/null)" 2>/dev/null && reload
    fi
    ;;
  upkernel|upmihomo)
    upkernel
    ;;
  upxui)
    upxui
    ;;
  upyq|upcurl)
    "$1"
    ;;
  reload)
    reload
    ;;
  all)
    update_geo="true"
    rc=0
    upkernel || rc=1
    upgeox || rc=1
    upsubs || true
    upxui || rc=1
    exit "${rc}"
    ;;
  help|-h|--help|"")
    echo "Usage: $0 <command>"
    echo
    echo "Commands:"
    echo "  check       - Check Mihomo configuration"
    echo "  memcg       - Apply memory cgroup limit to process"
    echo "  cpuset      - Apply CPU core affinity to process"
    echo "  blkio       - Apply I/O weight limit to process"
    echo "  geosub      - Update subscription and GeoX files, then reload if running"
    echo "  geox        - Update GeoX database, then reload if running"
    echo "  subs        - Update Mihomo subscription, then reload if running"
    echo "  upkernel    - Update the Mihomo kernel (alias: upmihomo)"
    echo "  upxui       - Update Zashboard WebUI panel"
    echo "  upyq        - Update yq binary"
    echo "  upcurl      - Update curl binary"
    echo "  reload      - Reload running Mihomo configuration"
    echo "  all         - Run kernel, GeoX, subscription and dashboard updates in sequence"
    echo
    echo "Example:"
    echo "  $0 check"
    ;;
  *)
    echo -e "${red}$0 $1 not found${normal}"
    echo "Run '$0 help' for usage."
    ;;
esac
