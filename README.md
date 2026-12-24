# Clash for Root

English | [简体中文](README_zh.md)

A **Mihomo (Clash.Meta)** transparent proxy module for rooted Android devices, supporting [Magisk](https://github.com/topjohnwu/Magisk), [KernelSU](https://github.com/tiann/KernelSU), and [APatch](https://github.com/bmax121/APatch), paired with a native Jetpack Compose + Material 3 companion app.

> Detailed Chinese configuration reference: [docs/index_zh.md](docs/index_zh.md)

## Features
- **Mihomo-Only Architecture**: Streamlined exclusively around Mihomo (`/data/adb/clash`, CLI `/dev/cfr` & legacy alias `/dev/cfm`) with zero unused cores.
- **Native Android Companion App (Auto-Installed on Flash)**: Built with Jetpack Compose & Material 3, supporting Obsidian Dark, Porcelain Light, Android 12+ Material You Dynamic Color, and full English / Chinese localization:
  - **Guided First-Time Setup**: Smart 4-step onboarding checklist on Overview (Root access with detected Magisk / KernelSU / APatch one-tap launcher, 1-tap Mihomo core + GeoX + Zashboard install with inline `ghfast.top` mirror toggle, direct subscription import, and 1-tap proxy start) that collapses cleanly once setup completes.
  - **Overview Dashboard**: FlClash-inspired Bloom power toggle, hot-switch outbound modes (`Rule` / `Global` / `Direct`), live WebSocket download/upload wave sparklines, connectivity latency checks, and online Mihomo core updates (Stable / Alpha + optional `ghfast.top` mirror).
  - **Strategy Group Board & Focus Node Picker**: Featured primary routing chain breadcrumbs, 2-column group latency health overview, and an 88%-height Focus Node Picker sheet with full-width node names, nested sub-group drill-down, one-tap speedtest, locate-active, and Dynamic Floating Pill Toast feedback.
  - **Live Proxy Traffic Requests Monitor**: Inspect real-time active and closed connections via Mihomo `/connections` WebSocket streaming, filter by `Active / Closed / All` and `Proxy / Direct / Reject`, sort by time / live speed / traffic, inspect full routing chains & matched rules, and close connections individually or in bulk.
  - **Multi-Subscription Manager & One-Tap Switching**: Manage multiple remote/local Mihomo profiles with automatic `Subscription-Userinfo` traffic quota bars & expiry countdowns, `Content-Disposition` auto-naming, `mihomo -t` validation before activation, and automatic rollback on failure.
  - **Fine-Grained Filtering, Automation & Advanced Overrides**: Visual per-app blacklist/whitelist (`package.list.cfg`, including dual-app/secondary users), dedicated Wi-Fi SSID Rules screen (connected Wi-Fi pinned at top with 1-tap toggle), dedicated **Advanced** settings (Block App QUIC with Hysteria2/TUIC UID exemption, Hotspot/Tethering proxy, Cgroup limits, diagnostics), and a 4-tab **Mihomo Config Override Editor** (tri-state General/DNS/Sniffer/TUN options, Guided Rule Builder with smart pre-`MATCH` append, Custom Hosts, raw merge YAML with `prepend-rules`/`append-rules`, and `mihomo -t` live preview), plus live logs and embedded Zashboard WebUI.
- **Built-in Module WebUI**: Retains the lightweight KernelSU / APatch WebUI console.
- **Multiple Proxy Modes**: Supports `tproxy`, `redirect`, `mixed`, `enhance`, and `tun`.
- **Network & Anti-Disconnect Hardening**: Safe non-destructive IPv6 app-leak blocking (preserves VoLTE/IMS & 5G 464XLAT), configurable DNS hijacking (AdGuard Home coexistence), Doze-resilient scheduled updates, and indentation-aware YAML normalization.
- **Seamless Upgrade Migration**: Automatically cleans up legacy `clash_for_magisk`, `box_for_magisk`, and `box_for_root` modules while preserving `/data/adb/clash` (or migrating `/data/adb/box`) kernels, configs, subscriptions, and filter lists.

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
Download `clash_for_root-*.zip` from [Releases](https://github.com/finalpi/clash_for_root/releases) and flash it in Magisk, KernelSU (versionCode ≥ `10670`), or APatch (recovery flashing is not supported).

During installation, 2 bilingual volume-key prompts let you enable the `ghfast.top` mirror and download the Mihomo core + GeoX + Zashboard UI in one step (both default sensibly after 10 seconds). Reboot once installation completes, then open **Clash for Root** — the built-in Quick Setup checklist guides you through granting Root access, adding your first subscription, and starting the proxy.

## Directory Layout
- Module directory: `/data/adb/modules/clash_for_root`
- Persistent data & scripts: `/data/adb/clash`
- Main module settings: `/data/adb/clash/settings.ini` (pure `key=value`; runtime helpers live in `/data/adb/clash/scripts/clash.env`)
- Mihomo binary: `/data/adb/clash/bin/mihomo`
- Mihomo config & assets: `/data/adb/clash/mihomo/config.yaml` (`dashboard/` for WebUI, `profiles/` for multi-subscriptions & `override-ui.json`/`override.yaml`, GeoX files in the same directory)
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
Use the shortcut `/dev/cfr` (legacy alias `/dev/cfm` is also kept):
```bash
su -c /dev/cfr start
su -c /dev/cfr stop
su -c /dev/cfr help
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
su -c rm -rf /data/adb/modules/clash_for_root
su -c rm -f /dev/cfr /dev/cfm
```

## License
Licensed under the GPL-3.0 License. See [LICENSE](LICENSE) for details.
