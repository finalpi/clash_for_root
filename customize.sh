#!/system/bin/sh

# Script configuration variables
SKIPUNZIP=1
SKIPMOUNT=false
PROPFILE=true
POSTFSDATA=false
LATESTARTSERVICE=true

# Check installation conditions
if [ "$BOOTMODE" != true ]; then
  abort "-----------------------------------------------------------"
  ui_print "! Please install in Magisk/KernelSU/APatch Manager"
  ui_print "! Install from recovery is NOT supported"
  abort "-----------------------------------------------------------"
elif [ "$KSU" = true ] && [ "$KSU_VER_CODE" -lt 10670 ]; then
  abort "-----------------------------------------------------------"
  ui_print "! Please update your KernelSU and KernelSU Manager"
  abort "-----------------------------------------------------------"
fi

service_dir="/data/adb/service.d"
if [ "$KSU" = "true" ]; then
  ui_print "— KernelSU version: $KSU_VER ($KSU_VER_CODE)"
  [ "$KSU_VER_CODE" -lt 10683 ] && service_dir="/data/adb/ksu/service.d"
elif [ "$APATCH" = "true" ]; then
  APATCH_VER=$(cat "/data/adb/ap/version")
  ui_print "— APatch version: $APATCH_VER"
else
  ui_print "— Magisk version: $MAGISK_VER ($MAGISK_VER_CODE)"
fi

# Set up service directory and remove legacy conflicting modules
mkdir -p "${service_dir}"
for legacy_mod in "/data/adb/modules/box_for_magisk" "/data/adb/modules/box_for_root"; do
  if [ -d "${legacy_mod}" ]; then
    rm -rf "${legacy_mod}"
    ui_print "— Legacy module removed: ${legacy_mod}"
  fi
done
for legacy_svc in "/data/adb/service.d/box_service.sh" "/data/adb/ksu/service.d/box_service.sh" "/dev/sbfr"; do
  if [ -e "${legacy_svc}" ] || [ -L "${legacy_svc}" ]; then
    rm -f "${legacy_svc}"
  fi
done

# Extract files and prepare /data/adb/clash
ui_print "— Installing Clash for Magisk/KernelSU/APatch (Mihomo)"
unzip -o "$ZIPFILE" -x 'META-INF/*' -x 'webroot/*' -d "$MODPATH" >&2

backup_mode="none"
source_dir=""
if [ -d "/data/adb/clash" ]; then
  ui_print "— Backing up existing /data/adb/clash data"
  source_dir="/data/adb/clash.backup.$$"
  mv /data/adb/clash "${source_dir}"
  mv "$MODPATH/clash" /data/adb/clash
  backup_mode="clash"
elif [ -d "/data/adb/box" ]; then
  ui_print "— Detected legacy /data/adb/box data, will migrate to /data/adb/clash"
  source_dir="/data/adb/box"
  mv "$MODPATH/clash" /data/adb/clash
  backup_mode="box"
else
  mv "$MODPATH/clash" /data/adb/clash
fi

# Keep a clean copy of default settings.ini in case restore fails syntax validation
cp -f /data/adb/clash/settings.ini "$TMPDIR/settings.ini.default"

# Directory creation and file extraction
ui_print "— Creating directories..."
mkdir -p /data/adb/clash/ /data/adb/clash/run/ /data/adb/clash/bin/ /data/adb/clash/mihomo/
mkdir -p "$MODPATH/system/bin"

ui_print "— Extracting..."
ui_print "     ↳  uninstall.sh → $MODPATH"
ui_print "     ↳  clash_service.sh → ${service_dir}"
ui_print "     ↳  cfm → $MODPATH/system/bin"
unzip -j -o "$ZIPFILE" 'uninstall.sh' -d "$MODPATH" >&2
unzip -j -o "$ZIPFILE" 'clash_service.sh' -d "${service_dir}" >&2
unzip -j -o "$ZIPFILE" 'cfm' -d "$MODPATH/system/bin" >&2

# Set permissions
ui_print "— Setting permissions..."
set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm_recursive /data/adb/clash/ 0 3005 0755 0644
set_perm_recursive /data/adb/clash/scripts/ 0 3005 0755 0700
set_perm "${service_dir}/clash_service.sh" 0 0 0755
set_perm "$MODPATH/action.sh" 0 0 0755
set_perm "$MODPATH/uninstall.sh" 0 0 0755
set_perm "$MODPATH/system/bin/cfm" 0 0 0755

chmod ugo+x "${service_dir}/clash_service.sh" "$MODPATH/action.sh" "$MODPATH/uninstall.sh" /data/adb/clash/scripts/*

apply_mirror() {
  ui_print "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  ui_print "— Do you want to use 'ghfast.top'?"
  ui_print "     ↳  mirror to speed up GitHub downloads"
  ui_print "— [ Vol UP(+): Yes ]"
  ui_print "— [ Vol DOWN(-): No ]"
  START_TIME=$(date +%s)
  while true; do
    NOW_TIME=$(date +%s)
    timeout 1 getevent -lc 1 2>&1 | grep KEY_VOLUME > "$TMPDIR/events"
    if [ $(( NOW_TIME - START_TIME )) -gt 9 ]; then
      ui_print "— No input detected after 10 seconds..."
      ui_print "— ghfast acceleration enabled."
      sed -i 's/use_ghproxy=.*/use_ghproxy="true"/' /data/adb/clash/settings.ini
      break
    elif grep -q KEY_VOLUMEUP "$TMPDIR/events"; then
      ui_print "— ghfast acceleration enabled."
      sed -i 's/use_ghproxy=.*/use_ghproxy="true"/' /data/adb/clash/settings.ini
      break
    elif grep -q KEY_VOLUMEDOWN "$TMPDIR/events"; then
      ui_print "— ghfast acceleration disabled."
      sed -i 's/use_ghproxy=.*/use_ghproxy="false"/' /data/adb/clash/settings.ini
      break
    fi
  done
}

apply_mirror
timeout 1 getevent -cl >/dev/null

find_bin() {
  check_bin() {
    local name="$1"
    local found="false"
    if [ -n "${source_dir}" ]; then
      if [ "${name}" = "mihomo" ]; then
        if [ -e "${source_dir}/bin/mihomo" ] || [ -e "${source_dir}/bin/xclash/mihomo" ]; then
          found="true"
        fi
      elif [ -e "${source_dir}/bin/${name}" ]; then
        found="true"
      fi
    fi

    ui_print "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    if [ "${found}" = "true" ]; then
      ui_print "— ${name} → ⭕ FOUND"
    else
      ui_print "— ${name} → ❌ NOT FOUND"
    fi
  }

  handle_download() {
    local bin="$1"
    local action=""
    case "${bin}" in
      yq) action="upyq" ;;
      curl) action="upcurl" ;;
      mihomo) action="all" ;;
    esac

    START_TIME=$(date +%s)
    while true; do
      NOW_TIME=$(date +%s)
      timeout 1 getevent -lc 1 2>&1 | grep KEY_VOLUME > "$TMPDIR/events"

      if [ $(( NOW_TIME - START_TIME )) -gt 9 ]; then
        ui_print "— No input detected after 10 seconds..."
        if [ "${bin}" = "mihomo" ]; then
          ui_print "— Download enabled for mihomo."
          /data/adb/clash/scripts/clash.tool ${action}
        else
          ui_print "— Download disabled for ${bin}."
        fi
        break
      elif grep -q KEY_VOLUMEUP "$TMPDIR/events"; then
        ui_print "— Download enabled."
        /data/adb/clash/scripts/clash.tool ${action}
        break
      elif grep -q KEY_VOLUMEDOWN "$TMPDIR/events"; then
        ui_print "— Download disabled."
        break
      fi
    done
  }

  for bin in yq curl mihomo; do
    timeout 1 getevent -cl >/dev/null
    check_bin "${bin}"
    ui_print "— Do you want to download or update ${bin}?"
    ui_print "— [ Vol UP(+): Yes ]"
    ui_print "— [ Vol DOWN(-): No ]"
    handle_download "${bin}"
    sleep 1
  done
}

find_bin
timeout 1 getevent -cl >/dev/null

restore_key_pair() {
  local backup_ini="$1"
  local target_ini="$2"
  local dst_key="$3"
  local src_key="$4"
  local line val esc_line

  line=$(grep -m 1 "^${dst_key}=" "${backup_ini}" 2>/dev/null)
  if [ -z "${line}" ] && [ -n "${src_key}" ]; then
    line=$(grep -m 1 "^${src_key}=" "${backup_ini}" 2>/dev/null)
  fi

  if [ -n "${line}" ]; then
    val="${line#*=}"
    esc_line=$(printf '%s\n' "${dst_key}=${val}" | sed -e 's/\\/\\\\/g; s/&/\\&/g; s/|/\\|/g')
    if grep -q "^${dst_key}=" "${target_ini}"; then
      sed -i "s|^${dst_key}=.*|${esc_line}|" "${target_ini}"
    else
      printf '%s=%s\n' "${dst_key}" "${val}" >> "${target_ini}"
    fi
    ui_print "— Restored: ${dst_key}"
  fi
}

restore_ini() {
  backup_ini="${source_dir}/settings.ini"
  target_ini="/data/adb/clash/settings.ini"

  keys="tproxy_port redir_port network_mode ipv6 dns_hijack use_ghproxy mihomo_stable interva_update run_crontab update_geo renew update_subscription custom_rules_subs cgroup_memcg memcg_limit cgroup_cpuset allow_cpu cgroup_blkio weight enable_network_service_control use_module_on_wifi_disconnect use_module_on_wifi use_ssid_matching use_wifi_list_mode wifi_ssids_list inotify_log_enabled"
  for key in ${keys}; do
    restore_key_pair "${backup_ini}" "${target_ini}" "${key}" ""
  done

  # Mapped keys (supports direct restore and legacy box_for_magisk migration)
  restore_key_pair "${backup_ini}" "${target_ini}" "clash_user_group" "box_user_group"
  restore_key_pair "${backup_ini}" "${target_ini}" "subscription_url_mihomo" "subscription_url_clash"
  restore_key_pair "${backup_ini}" "${target_ini}" "name_mihomo_config" "name_clash_config"
  restore_key_pair "${backup_ini}" "${target_ini}" "name_provide_mihomo_config" "name_provide_clash_config"
  restore_key_pair "${backup_ini}" "${target_ini}" "name_provide_mihomo_rules" "name_provide_clash_rules"

  if ! /system/bin/sh -n "${target_ini}" 2>/dev/null; then
    ui_print "! Restored settings.ini had a syntax error, reverting to default."
    cp -f "$TMPDIR/settings.ini.default" "${target_ini}"
  fi
}

apply_ini() {
  if [ -z "${source_dir}" ] || [ ! -f "${source_dir}/settings.ini" ]; then
    return 0
  fi

  ui_print "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  if [ "${backup_mode}" = "box" ]; then
    ui_print "— Would you like to migrate settings.ini from /data/adb/box?"
  else
    ui_print "— Would you like to restore previous settings.ini?"
  fi
  ui_print "— [ Vol UP(+): Yes ]"
  ui_print "— [ Vol DOWN(-): No ]"
  START_TIME=$(date +%s)
  while true; do
    NOW_TIME=$(date +%s)
    timeout 1 getevent -lc 1 2>&1 | grep KEY_VOLUME > "$TMPDIR/events"
    if [ $(( NOW_TIME - START_TIME )) -gt 9 ]; then
      ui_print "— Skipped restoring settings.ini"
      break
    elif grep -q KEY_VOLUMEUP "$TMPDIR/events"; then
      restore_ini
      break
    elif grep -q KEY_VOLUMEDOWN "$TMPDIR/events"; then
      ui_print "— Skipped restoring settings.ini"
      break
    fi
  done
}

apply_ini
timeout 1 getevent -cl >/dev/null

# Restore or migrate user configuration and binaries
if [ "${backup_mode}" != "none" ] && [ -n "${source_dir}" ]; then
  ui_print "— Restoring Mihomo configuration..."
  if [ -d "${source_dir}/mihomo" ]; then
    cp -rf "${source_dir}/mihomo/." "/data/adb/clash/mihomo/"
  elif [ -d "${source_dir}/clash" ]; then
    cp -rf "${source_dir}/clash/." "/data/adb/clash/mihomo/"
    rm -f "/data/adb/clash/mihomo/config_docs.yaml"
    ui_print "     ↳  Migrated ${source_dir}/clash → /data/adb/clash/mihomo"
  fi

  if [ ! -f "/data/adb/clash/bin/mihomo" ]; then
    if [ -f "${source_dir}/bin/mihomo" ]; then
      ui_print "— Restoring mihomo kernel..."
      cp -f "${source_dir}/bin/mihomo" "/data/adb/clash/bin/mihomo"
    elif [ -f "${source_dir}/bin/xclash/mihomo" ]; then
      ui_print "— Migrating mihomo kernel from legacy xclash..."
      cp -f "${source_dir}/bin/xclash/mihomo" "/data/adb/clash/bin/mihomo"
    fi
  fi

  for helper in curl yq; do
    if [ ! -f "/data/adb/clash/bin/${helper}" ] && [ -f "${source_dir}/bin/${helper}" ]; then
      ui_print "— Restoring ${helper}..."
      cp -f "${source_dir}/bin/${helper}" "/data/adb/clash/bin/${helper}"
    fi
  done

  if [ "${backup_mode}" = "clash" ] && [ -d "${source_dir}/run" ]; then
    ui_print "— Restoring runtime files..."
    cp -rf "${source_dir}/run/." "/data/adb/clash/run/"
  fi

  ui_print "— Restoring filter and cron lists..."
  for cfg in ap.list.cfg crontab.cfg gid.list.cfg package.list.cfg; do
    if [ -f "${source_dir}/${cfg}" ]; then
      ui_print "     ↳  ${cfg}"
      cp -f "${source_dir}/${cfg}" "/data/adb/clash/${cfg}"
    fi
  done

  # Re-apply executable permissions after restoring binaries
  [ -f "/data/adb/clash/bin/mihomo" ] && chmod 6755 "/data/adb/clash/bin/mihomo"
  [ -f "/data/adb/clash/bin/curl" ] && chmod 0700 "/data/adb/clash/bin/curl"
  [ -f "/data/adb/clash/bin/yq" ] && chmod 0700 "/data/adb/clash/bin/yq"

  if [ "${backup_mode}" = "clash" ]; then
    rm -rf "${source_dir}"
  elif [ "${backup_mode}" = "box" ]; then
    ui_print "— Legacy /data/adb/box was preserved as a backup; you may delete it after verifying."
  fi
fi

# Update module description if Mihomo binary is missing
[ ! -f /data/adb/clash/bin/mihomo ] && sed -Ei 's/^description=(\[.*][[:space:]]*)?/description=[ 😱 Module installed but manual Mihomo kernel download required ] /g' "$MODPATH/module.prop"

# Customize module name based on root manager
if [ "$KSU" = "true" ]; then
  sed -i "s/name=.*/name=Clash for KernelSU/g" "$MODPATH/module.prop"
elif [ "$APATCH" = "true" ]; then
  sed -i "s/name=.*/name=Clash for APatch/g" "$MODPATH/module.prop"
else
  sed -i "s/name=.*/name=Clash for Magisk/g" "$MODPATH/module.prop"
fi

unzip -o "$ZIPFILE" 'webroot/*' -d "$MODPATH" >&2

# Auto-install bundled native Android companion APK
install_companion_apk() {
  local bundled_apk="$MODPATH/apk/clash_for_magisk.apk"
  [ -f "${bundled_apk}" ] || return 0

  ui_print "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  ui_print "— Installing Clash for Magisk companion app..."
  mkdir -p /data/adb/clash/app
  cp -f "${bundled_apk}" /data/adb/clash/app/clash_for_magisk.apk
  chmod 0644 /data/adb/clash/app/clash_for_magisk.apk

  local bundle_ver
  bundle_ver=$(sed -n 's/^versionCode=//p' "$MODPATH/module.prop" | head -n 1)
  echo -n "${bundle_ver}" > /data/adb/clash/app/.bundle_version

  local tmp_apk="/data/local/tmp/clash_for_magisk.apk"
  cp -f "${bundled_apk}" "${tmp_apk}"
  chmod 0644 "${tmp_apk}"

  if pm install -r "${tmp_apk}" >/dev/null 2>&1; then
    echo -n "${bundle_ver}" > /data/adb/clash/app/.installed_version
    ui_print "— Companion app installed successfully."
  else
    ui_print "— Direct install deferred; will auto-install after reboot."
  fi
  rm -f "${tmp_apk}"
}

install_companion_apk

# Clean up temporary files
ui_print "— Cleaning up leftover files"
rm -rf /data/adb/clash/bin/.bin "$MODPATH/clash" "$MODPATH/cfm" "$MODPATH/clash_service.sh" "$MODPATH/apk"

ui_print ""
ln -sf "$MODPATH/system/bin/cfm" /dev/cfm
ui_print "— Shortcut '/dev/cfm' created."
ui_print "     ↳  You can now run: su -c /dev/cfm"
ui_print ""
ui_print "— Installation complete. Please reboot your device."
