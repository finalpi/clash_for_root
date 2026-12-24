# Clash for Magisk

English | [简体中文](README_zh.md)

A **Mihomo (Clash.Meta)** transparent proxy module for rooted Android devices, supporting [Magisk](https://github.com/topjohnwu/Magisk), [KernelSU](https://github.com/tiann/KernelSU), and [APatch](https://github.com/bmax121/APatch), paired with a native Jetpack Compose + Material 3 companion app.

> Detailed Chinese configuration reference: [docs/index_zh.md](docs/index_zh.md)

## Features
- **Mihomo-Only Architecture**: Streamlined exclusively around Mihomo (`/data/adb/clash`, CLI `/dev/cfm`) with zero unused cores.
- **Native Android Companion App (Auto-Installed on Flash)**: Built with Jetpack Compose & Material 3, supporting Obsidian Dark, Porcelain Light, Android 12+ Material You Dynamic Color, and full English / Chinese localization:
  - **Overview Dashboard**: FlClash-inspired Bloom power toggle, hot-switch outbound modes (`Rule` / `Global` / `Direct`), live download/upload wave sparklines, connectivity latency checks, and online Mihomo core updates (Stable / Alpha + optional `ghfast.top` mirror).
  - **Strategy Group Board & Focus Node Picker**: Featured primary routing chain breadcrumbs, 2-column group latency health overview, and an 88%-height Focus Node Picker sheet with full-width node names, nested sub-group drill-down, one-tap speedtest, locate-active, and Dynamic Floating Pill Toast feedback.
  - **Live Proxy Traffic Requests Monitor**: Inspect real-time active and closed connections via Mihomo `/connections`, filter by `Active / Closed / All` and `Proxy / Direct / Reject`, sort by time / live speed / traffic, inspect full routing chains & matched rules, and close connections individually or in bulk.
  - **Multi-Subscription Manager & One-Tap Switching**: Manage multiple remote/local Mihomo profiles with automatic `Subscription-Userinfo` traffic quota bars & expiry countdowns, `Content-Disposition` auto-naming, `mihomo -t` validation before activation, and automatic rollback on failure.
  - **Fine-Grained Filtering & Automation**: Visual per-app blacklist/whitelist (`package.list.cfg`, including dual-app/secondary users), dedicated Wi-Fi SSID Rules screen (connected Wi-Fi pinned at top with 1-tap toggle), live runtime/core/network logs, and embedded Zashboard WebUI.
- **Built-in Module WebUI**: Retains the lightweight KernelSU / APatch WebUI console.
- **Multiple Proxy Modes**: Supports `tproxy`, `redirect`, `mixed`, `enhance`, and `tun`.
- **Network & Anti-Disconnect Hardening**: Safe non-destructive IPv6 app-leak blocking (preserves VoLTE/IMS & 5G 464XLAT), configurable DNS hijacking (AdGuard Home coexistence), Doze-resilient scheduled updates, and indentation-aware YAML normalization.
- **Seamless Upgrade Migration**: Automatically detects and migrates legacy `/data/adb/box` Mihomo kernels, configs, subscriptions, and filter lists into `/data/adb/clash`.

## Screenshots

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/en/preview-overview.png" width="260" alt="Overview Dashboard (Dark)" />
      <br /><sub><b>Overview</b> · Bloom toggle &amp; live wave traffic</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/en/preview-proxies.png" width="260" alt="Strategy Group Board & Floating Toast" />
      <br /><sub><b>Proxies Board</b> · Routing chain &amp; floating toast</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/en/preview-node-picker.png" width="260" alt="Focus Node Picker Sheet" />
      <br /><sub><b>Focus Node Picker</b> · Full names &amp; quick speedtest</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/en/preview-requests.png" width="260" alt="Live Traffic Requests Monitor" />
      <br /><sub><b>Traffic Requests</b> · Route filters &amp; live speed</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/en/preview-profiles.png" width="260" alt="Multi-Subscription Manager" />
      <br /><sub><b>Multi-Subscriptions</b> · Traffic quota &amp; 1-tap switch</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/en/preview-overview-light.png" width="260" alt="Overview Dashboard (Light)" />
      <br /><sub><b>Porcelain Light</b> · Dark / Light &amp; Material You</sub>
    </td>
  </tr>
</table>

<details>
<summary>More screenshots (Wi-Fi SSID Rules)</summary>
<br />
<p align="center">
  <img src="docs/images/en/preview-wifi-rules.png" width="260" alt="Wi-Fi SSID Rules" />
</p>
</details>

## Installation
Download `clash_for_magisk-*.zip` from [Releases](https://github.com/finalpi/clash_for_magisk/releases) and flash it in Magisk, KernelSU (versionCode ≥ `10670`), or APatch (recovery flashing is not supported).

During installation, use the volume keys to choose whether to enable the `ghfast.top` download mirror, download/update `yq` / `curl` / `mihomo` (including GeoX & Zashboard), and restore or migrate previous configurations. Reboot once installation completes. The companion APK installs automatically during flash (or on first boot if package installation is restricted during flash).

## Directory Layout
- Module directory: `/data/adb/modules/clash_for_magisk`
- Persistent data & scripts: `/data/adb/clash`
- Main module settings: `/data/adb/clash/settings.ini`
- Mihomo binary: `/data/adb/clash/bin/mihomo`
- Mihomo config & assets: `/data/adb/clash/mihomo/config.yaml` (`dashboard/` for WebUI, `profiles/` for multi-subscriptions, GeoX files in the same directory)
- Runtime logs & PID state: `/data/adb/clash/run`

## Proxy Modes
Configure `network_mode` in `/data/adb/clash/settings.ini` or in the companion app's **Settings** tab (default: `tproxy`):

| Mode | Description |
| --- | --- |
| `tproxy` | TCP + UDP via TProxy (default) |
| `redirect` | TCP via Redirect, UDP direct |
| `mixed` | TCP via Redirect, UDP via TUN |
| `enhance` | TCP via Redirect, UDP via TProxy |
| `tun` | TCP + UDP via auto-routed TUN interface |

## Service Control & Maintenance CLI
Use the shortcut `/dev/cfm`:
```bash
su -c /dev/cfm start
su -c /dev/cfm stop
su -c /dev/cfm help
```

Or invoke scripts directly:
```bash
# Start
su -c /data/adb/clash/scripts/clash.service start && su -c /data/adb/clash/scripts/clash.iptables enable

# Stop
su -c /data/adb/clash/scripts/clash.iptables disable && su -c /data/adb/clash/scripts/clash.service stop

# Maintenance tools (check / geox / subs / geosub / upkernel / upxui / upyq / upcurl / reload / all)
su -c /data/adb/clash/scripts/clash.tool help
```

Create `/data/adb/clash/manual` to switch to pure manual mode (disables auto-start on boot and module-toggle listeners).

## Uninstall
Remove the module in Magisk / KernelSU / APatch Manager to automatically clean up `/data/adb/clash` and boot scripts. To remove manually:
```bash
su -c rm -rf /data/adb/clash
su -c rm -rf /data/adb/service.d/clash_service.sh
su -c rm -rf /data/adb/ksu/service.d/clash_service.sh
su -c rm -rf /data/adb/modules/clash_for_magisk
su -c rm -f /dev/cfm
```

## License
Licensed under the GPL-3.0 License. See [LICENSE](LICENSE) for details.
