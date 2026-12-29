#### Changelog v1.18.0 - 30-12-26
- Upgrade Overview **Connectivity** probing to **Unified-Delay 1-RTT** (`Plan A`, aligned with Mihomo `unified-delay` / FlClash / Shadowrocket): replaces cold HTTPS full-homepage probes with 4 lightweight HTTP/204 targets (`Baidu`, `Cloudflare`, `Google`, `YouTube`) using per-probe isolated single-slot OkHttp connection pools and `EventListener` two-step Keep-Alive timing (`requestHeadersStart -> responseHeadersStart`, eliminating DNS/TCP/TLS handshake & Conscrypt cold-init inflation), scoped `network_security_config.xml` cleartext exceptions, synced `webui.service` 1-RTT `curl` probes, and progressive single-tile tap-to-retest
- Add a native **Streaming & AI Unlock Check** engine (`UnlockChecker`) and flagship Overview card inspired by FlClash, Stash, and Surge:
  - Concurrently probes **AI** (`ChatGPT`, `Claude`, `Gemini`, `Grok`) and **Streaming** (`Netflix` Full vs Originals Only, `YouTube` Premium, `Disney+` GraphQL, `TikTok`) strictly on demand with bounded body reads and isolated `StateFlow<UnlockUiState>` updates
  - Displays a live **Exit Node & Unlock Health Strip** (Cloudflare trace country flag, edge colo, tap-to-mask privacy Exit IP, and animated segmented unlock distribution bar), spring-gliding `All / AI / Media` category switcher, symmetrical 2-column brand-coded Bento tiles, and an interactive **Unlock Detail Bottom Sheet** with per-service single retest
- Add full English & Simplified Chinese i18n coverage plus 8 unit tests (`UnlockCheckerTest`) covering region extraction, flag rendering, IP masking, and unlock classifiers

#### Changelog v1.17.1 - 25-12-26
- Force **GitHub mirror downloads & kernel checks** (`use_ghproxy="true"`) to bypass active transparent proxy rules (`TPROXY` / `REDIRECT` / `ENHANCE` / `MIXED` / `TUN` + `fake-ip`) and connect directly to healthy GitHub mirrors (`gh-proxy.com` → `gh-proxy.org` → `ghproxy.net` with automatic failover & HTML block-page rejection, replacing dead `ghfast.top`): combines Mihomo `uid:gid` identity bypass (`busybox setuidgid`), physical upstream NIC source-IP binding (`-4 --interface`), pure-IP direct domestic DNS resolution (`223.5.5.5` / `223.6.6.6` / `1.12.12.12` / `119.29.29.29` → `--resolve`, zero `netd` Fake-IP pollution), temp-file streaming (Android `mksh` `ARG_MAX` safe), and `busybox timeout` guards; adds `tests/gh-direct-bypass-test.sh` to CI
- Fix `RollingNumberText` baseline misalignment where separator characters (`h`, `:`, `.`) floated an entire line above digits (`8h12`, `05:30`, `1.23 MB/s`) by replacing `Box(alignByBaseline())` (which does not propagate `FirstBaseline`) with a custom `BaselineAnchoredSlot` layout that explicitly publishes the static anchor's immutable `FirstBaseline` while clipping & isolating animated digits
- Format BusyBox / Toybox `ps -o etime` uptime cleanly (`8h12` → `8h 12m`, `2d05` → `2d 05h`) with monotonic seconds hints so rolling digits always advance smoothly across unit boundaries (`59:59` → `1h 00m`)
- Optimize Overview animation power efficiency without losing visual polish: cache `BloomPowerButton` and `BloomCardBackdrop` scalloped paths & gradients via `drawWithCache`, defer all rotation/pulse reads to the Draw/GraphicsLayer phase (`StatusPulseDot`, `MiniAreaSparkline`, `BloomPowerButton`, `BloomCardBackdrop`), and pause all infinite animations automatically whenever the Activity is not `RESUMED` (zero screen-off / `Top Sleeping` CPU burn)

#### Changelog v1.17.0 - 25-12-26
- Rebuild `RollingNumberText` after Apple iOS `numericText()` motion physics: eliminate baseline misalignment between digits and Latin/CJK units (`MB/s`, `KB/s`, `连接`) via `PlatformTextStyle(includeFontPadding = false)` + phantom `FirstBaseline` anchors; replace bouncy springs with silky exponential deceleration (`CubicBezierEasing(0.16, 1, 0.3, 1)`), subtle optical scaling (`0.84x <-> 1.0x`), whole-number delta direction (fixing `9 -> 10` backwards roll), smooth width morphing, and soft top/bottom `DstIn` edge feathering
- Refine **Overview** Bento dashboard hierarchy (inspired by Revolut / Stash iOS / Apple Fitness): add a clean version & mode micro-subtitle under the header, lift `PID` into a subtle status chip so the `35sp` feathered Uptime odometer anchors the Hero card cleanly, redesign the Active Node Bento widget with top-right latency pill & 2-line node breathing room, add concise action subtitles on Update Sub / Restart tiles, and give twin Live Traffic tiles exact optical alignment above unobstructed waveforms
- Unify the **Sliding Capsule** interaction language across **Proxies** outbound mode, **Settings** theme & network selectors, **Requests**, **Override Editor**, and **Logs**; add a Direct-mode banner, vertical aurora gradient on the Primary Routing card, selected node left glow bar & animated per-node latency chips in **Proxies**
- Tint **Requests** route filter chips (`Proxy` / `Direct` / `Reject`) with their own semantic colors, dynamically sync **Profiles → Scheduled background update** subtitle with the user's configured `6/12/24h` interval & Wi-Fi-only setting, add live status badges (`Active` override / `Update` kernel) in **Settings → Tools**, and add scroll-reactive hairline top bar dividers (`ScrollAwareTopBarDivider`) on sub-screens

#### Changelog v1.16.0 - 25-12-26
- Add native Android 13–16 **1:1 Predictive Back Gesture** (`PredictiveBackContainer` + `enableOnBackInvokedCallback="true"`) across all Compose sub-screens (`Advanced`, `Config Override`, `App Filter`, `Wi-Fi Rules`, `Logs`) with live edge-swipe scaling, corner rounding, and spring cancel bounce-back
- Redesign **Overview → Live Traffic** cards to completely eliminate waveform/text overlap (pinning cumulative traffic cleanly at top-right and giving the pulsing area wave its own unobstructed lower stage) and add mechanical per-digit **Rolling Odometer** animations (`RollingNumberText`) for live speeds, active connections, and Hero uptime
- Upgrade the **Floating Capsule Navigation Dock** with **Liquid Scrubbing** (drag horizontally across all 5 tabs with elastic squash-and-stretch pill morphing, inner glass sheen, and boundary haptics) plus a soft top viewport fade scrim beneath the status bar
- Refine color hierarchy and focus: replace the solid neon Hero outbound bar with a frosted recessed `SlidingPillTabs` track, upgrade the 9-lobed `BloomPowerButton` to a dual-color aurora gradient with specular inner disc highlight, and refine selected proxy node rows/cards to tinted luminous borders so country flags and colored latency pills remain 100% readable
- Add **Zero-Flash Liquid Theme Morph** (`ColorScheme.animated()`) for silky Dark/Light transitions plus 4 curated flagship Accent Palettes (**Aurora Mint**, **Ocean Cobalt**, **Cyber Amethyst**, **Amber Gold**) in **Settings → Appearance**
- Polish high-frequency micro-interactions: auto-focusing elastic search bars in **Proxies** and **Requests**, real-time relative bandwidth micro-bars on high-speed active connections, semantic signal dots on **Overview → Connectivity**, and unified `28dp` rounded corners & slim drag handles across all bottom sheets

#### Changelog v1.15.1 - 25-12-26
- Upgrade bottom navigation to a **Floating Capsule Navigation Dock** with specular glass rim, soft bottom gradient scrim, spring-gliding active pill indicator, live emerald running dot on Overview, preserved scroll positions across all 5 tabs, and tap-active-tab smooth scroll-to-top
- Sync Android system status & navigation bar icon contrast (`WindowInsetsControllerCompat`) automatically when switching Dark / Light themes in-app, and add full gesture-navigation bottom bar clearance across sub-screens (`OverrideEditor`, `AppFilter`, `WifiRules`, `Advanced`, `Logs`)
- Add precision top-lit **specular card rims** (`specularCardBorder`) for frosted OLED depth in Obsidian Dark and crisp architectural contrast in Porcelain Light
- Elevate signature motion & telemetry visuals: dual-orb aurora `BloomCardBackdrop` (zero idle GPU spin when stopped), standby breathing ring + expanding start **Shockwave Ripple Ring** on `BloomPowerButton`, pulsing luminous live-head dot & reference hairlines on `MiniAreaSparkline`, and real elastic finger-tracking swipe-to-dismiss + 2dp countdown progress hairline on `FloatingPillToastHost`
- Add physics-driven **`SlidingPillTabs`** segmented controls for **Requests** (`Active / Closed / All`), **Config Override** (4 tabs), and **Logs**, plus micro-interaction polish across `LatencyPill`, `GroupLatencyChip`, `FeaturedRoutingHeroCard`, `StrategyGroupTile` testing pulse border, Proxyman-style left semantic route bars on `ConnectionRequestCard`, active subscription aurora corner glow, animated Network Mode descriptions, and zero Kotlin deprecation warnings

#### Changelog v1.15.0 - 25-12-26
- Streamline module body configuration without losing functionality: extract runtime path constants, `.cfg` list parsers, and logging helpers out of `clash/settings.ini` into `clash/scripts/clash.env`, shrinking `settings.ini` to ~60 pure `key=value` lines while staying 100% backwards-compatible with existing setups
- Upgrade QUIC blocking in `clash.iptables` to a dedicated `CLASH_QUIC_BLOCK` chain that exempts Mihomo's own UID/GID (preventing Hysteria2 / TUIC / DoQ breakage on UDP 443) and applies consistently across both TProxy and TUN modes; remove obsolete `bond0`/`bond1` MTU 9000 tweaking from `clash.tool`
- Add a native **Mihomo YAML Config Override Engine** (`YamlOverrideEngine`, powered by SnakeYAML `SafeConstructor` with a 32 MiB parsing cap) integrated into a unified subscription + background auto-update pipeline: raw subscription snapshots stay untouched while visual overrides (`override-ui.json`) and raw merge YAML (`override.yaml`, supporting Clash Verge Rev / Mihomo Party `prepend-rules`/`+rules`, `append-rules`/`rules+` smartly inserted before trailing `MATCH`, `prepend/append-proxies`, `prepend/append-proxy-groups`, `append-fake-ip-filter`, and recursive map merge) are merged, validated via `mihomo -t`, and atomically swapped with automatic rollback
- Add a dedicated **Settings → Advanced** screen for power users: Config Override master switch & editor entry, Block App QUIC toggle, Auto-Start on Boot (`/data/adb/clash/manual`), Hotspot / Tethering Proxy interface manager (`ap.list.cfg`), Transparent Proxy Ports (`tproxy_port`/`redir_port`), configurable Auto-Update cadence (`6h`/`12h`/`24h` + Wi-Fi-only), Cgroup resource limits (Memory / CPU / Block I/O), and Maintenance & Diagnostics tools (`Clear Cache`, `Diagnostics Report`)
- Add a 4-tab **Config Override Editor** (**General** / **DNS & Sniff** / **Rules** / **YAML**) inspired by Mihomo Party, FlClash, Clash Verge Rev, and CMFA: tri-state (`Follow / On / Off`) controls that never overwrite unspecified subscription fields, Guided Rule Builder (Prepend / Append before `MATCH`), Custom Hosts editor, Raw Merge YAML editor with ready-to-use templates, and live `mihomo -t` Validate & Merged YAML Preview

#### Changelog v1.14.1 - 25-12-26
- Simplify **Profiles → Auto-Update** from 4 legacy script switches (`Subscription updates`, `Overwrite config`, `Sync subscription rules`, `Scheduled updates`) into a single plain-language **Scheduled background update** toggle that automatically aligns `run_crontab`, `update_subscription`, and `renew`
- Redesign **Settings → Wi-Fi Automation** to eliminate the counter-intuitive hidden dependency between `Enable on Wi-Fi` and SSID lists: replace 3 overlapping booleans with a clear **Enable on mobile data** toggle plus a mutually exclusive 2×2 **When connected to Wi-Fi** scene grid (**Always On** / **Always Pause** / **Exclude Selected** / **Selected Only**) with instant save (no Mihomo restart required) and a cleaner Wi-Fi List picker without redundant toggles
- Simplify **Settings → Network**: highlight **TProxy (Recommended)** and **TUN (Compatible)** up front with a dynamic plain-language description box for each mode, tuck legacy `Redirect / Mixed / Enhance` under an expandable **More** toggle, and clarify `IPv6 Proxy` and `Intercept System DNS` copy
- Replace confusing dual **Save** vs **Save & Restart** buttons with context-aware single actions: instant **Save List** for Wi-Fi rules (no restart needed) and smart **Apply Changes** / **Save Changes** for Network & App Filter (automatically restarts only when Mihomo is already running)
- Polish jargon and raw file/URL subtitles across **Settings**, **App Filter**, and **Profiles** (`Bypass selected apps` / `Proxy selected only`, `GeoX Rules`, built-in Zashboard subtitle)

#### Changelog v1.14.0 - 25-12-26
- Rename project & module branding to **Clash for Root** (`clash_for_root`, CLI `/dev/cfr` with `/dev/cfm` compatibility alias) to reflect full Magisk, KernelSU, and APatch support, while preserving the Android `applicationId` and automatically migrating legacy `clash_for_magisk` / `box_for_magisk` / `box_for_root` installations without duplicating icons or losing Root grants
- Add an intelligent **Quick Setup Checklist** card on the Overview screen for fresh installations (auto-detects installed Magisk / KernelSU / KernelSU Next / SukiSU / APatch with 1-tap launcher + Superuser hint, 1-tap Mihomo core + GeoX + Zashboard install with inline `ghfast.top` mirror chip, direct jump into the Add Subscription sheet, and 1-tap start) that collapses cleanly once ready and stays completely hidden for existing users
- Add pre-flight start & quick-update guards so tapping Start or Update Subscription before installing the core or adding a subscription opens the exact required step with a clear floating pill toast instead of a raw shell error
- Streamline `customize.sh` flash experience to 2 clear bilingual (EN/ZH) volume-key prompts with safe unattended defaults (auto-download core + assets on fresh install; preserve existing binary and `settings.ini` by default on upgrades)
- Clean default `settings.ini` (remove fake `127.0.0.1:12345` subscription URLs and placeholder Wi-Fi SSIDs; enable `update_geo`, `renew`, and `update_subscription` by default), fix manual `clash.tool geox`, filter legacy placeholders on profile migration, emit `mihomo_installed` & `has_valid_config` in `webui.service status`, skip noisy boot startup errors on unconfigured fresh installs, and avoid auto-probing connectivity while idle without a config

#### Changelog v1.13.1 - 25-12-26
- Upgrade `RootShell` to a persistent interactive `su` session (subshell-isolated with automatic recovery) while keeping slow network/restart actions on isolated processes, eliminating repeated `su` fork overhead
- Batch `saveAllSettings` into a single diffed root invocation so toggling settings writes only changed keys
- Switch live `/traffic` and `/connections` monitoring to persistent OkHttp WebSockets (`ws://.../traffic` and `ws://.../connections?interval=...`) with automatic HTTP fallback and `<1ms` teardown on cancellation
- Add foreground/background + active-tab viewport lifecycle control so all live WebSocket streams pause immediately when backgrounded or viewing non-telemetry tabs (zero background wakeups)

#### Changelog v1.13.0 - 24-12-26
- Overhaul native Android companion app architecture and Material 3 design system: isolated `StateFlow` slices (eliminating 1Hz root recomposition storms), Obsidian Dark & Porcelain Light tonal ladders, Seal-inspired Shared Axis motion, FlClash 9-lobed Bloom power toggle, M3 Connected button groups, and shimmer loading skeletons
- Redesign **Proxies** screen with a Strategy Group Board (primary routing chain hero card, 2-column latency health overview) and an 88%-height Focus Node Picker sheet supporting full-width 1-column node names, nested sub-group breadcrumb drill-down, one-tap speedtest, locate-active, and inline start transition
- Add real-time **Requests** traffic monitor tab backed by Mihomo `/connections` with per-connection live speed calculation, Active/Closed/All tabs, Proxy/Direct/Reject route filters, search, pause/resume, sort cycling, detailed routing chain inspection sheet, and single/bulk disconnect
- Redesign **Profiles** screen into a full Multi-Subscription Manager (`/data/adb/clash/mihomo/profiles/`) with automatic legacy migration, HTTP `Subscription-Userinfo` quota bars & expiry countdowns, `Content-Disposition` auto-naming, clipboard URL auto-detection, one-tap validated switching with rollback, and `settings.ini` sync
- Replace Material `Snackbar` with a Dynamic Floating Top Pill Toast (`FloatingPillToastHost` + `SheetToastPortal` floating above modal bottom sheets), and add a dedicated **Wi-Fi SSID Rules** manager backed by live `current_ssid` detection in `webui.service`
- Fix BusyBox `awk` compatibility in `prepare_mihomo` (`clash.service`) that prevented startup on KernelSU BusyBox `v1.36.1.1`
- Fix blank embedded Zashboard WebView by enforcing `MATCH_PARENT` `LayoutParams` for `h-dvh` layouts and isolating the WebView from `AnimatedContent` alpha layers
- Update documentation to English-first I18N (`README.md` + `README_zh.md`) with localized UI preview screenshots

#### Changelog v1.12.2 - 24-12-26
- Replace companion app launcher icon with the new Aurora Cat-Ear Portal design across all Android densities (`mdpi`–`xxxhdpi` WebP adaptive foreground, legacy & round icons)
- Add native Android 13+ `<monochrome>` themed vector icon layer for Material You launchers

#### Changelog v1.12.1 - 24-12-26
- Replace destructive `sysctl disable_ipv6=1` with a non-destructive `ip6tables` `CLASH_IPV6_BLOCK` chain that preserves Android VoLTE/IMS (`uid 1001`), 5G 464XLAT (`uid 1029`), and Wi-Fi SLAAC while blocking app IPv6 leaks
- Prevent IPv6 prefix/privacy-address change loopback storms via `addrtype --dst-type LOCAL` and kernel prefix routes, fix `block_ipv6_dns` so it exempts Mihomo and bypassed apps, and sync `ipv6: true` in `prepare_mihomo` when IPv6 is enabled
- Harden `clash.tool`: route `upxui` through `upfile` with staged extraction and `index.html` check so failed updates never wipe the dashboard, validate extracted Mihomo binaries (`-v`) with automatic backup rollback on restart failure, and mask sensitive query tokens before logging
- Fix whitelist DNS hijacking and add TCP port 53 redirection, plus expose a configurable `dns_hijack` (`enable`/`disable`) setting across `settings.ini`, `webui.service`, and the Android app for conflict-free AdGuard Home coexistence
- Auto-resolve dual-app/secondary Android user UIDs (`999`, `10`, etc.) in `find_packages_uid` and preserve explicit `user:package` lines in the companion app
- Add AndroidX `WorkManager` Doze-resilient scheduled updates alongside `crond`, add 5-second TUN device wait loop, support cgroup v2 without mutating system `foreground`/`top-app` CPU masks, set default TUN MTU to `1500`, replace Android-incompatible `- system` DNS entries, exclude `tailscale*` interfaces, auto-detect active Wi-Fi interfaces in `ctr.utils`, and append `netswitch.log`

#### Changelog v1.12.0 - 24-12-26
- Refactor the module into a dedicated Mihomo-only distribution renamed to `clash_for_magisk` (`/data/adb/clash`, CLI `cfm`) with automatic migration from legacy `/data/adb/box` installations
- Fix post-subscription-update network and DNS blackouts: indentation-aware YAML normalization (`prepare_mihomo`), separated IPv4/IPv6 ip-rule preferences, `198.18.0.0/15` and tunnel-interface exemptions, graceful stop with `service.lock` and OOM protection, and config validation with rollback before applying subscriptions
- Add Mihomo Stable / Alpha channel switching and optional `ghfast.top` GitHub mirror controls across `settings.ini`, `clash.tool`, and `webui.service`
- Add a native Android companion app (Jetpack Compose + Material 3) with full English/Chinese I18N, automatic installation on module flash/boot, live traffic monitoring, native proxy group switching and latency tests, subscription & core updates, Wi-Fi/SSID rules, per-app filtering, logs, and embedded dashboard
- Update GitHub Actions release workflow to run script/WebUI tests, build the companion APK, and publish both the flashable module ZIP and standalone APK

#### Changelog v1.11.7 - 05-11-26
- Execute WebUI commands asynchronously after painting button and dialog feedback
- Stream live service and subscription logs into the operation dialog
- Make manual Clash subscription updates download a single full configuration with HTTP errors and timeouts handled
- Validate downloaded Mihomo configuration before installation and restore the previous configuration if restart fails
- Add regression coverage for asynchronous bridge events and subscription failure paths

#### Changelog v1.11.6 - 05-11-26
- Add visible tap animation and loading feedback to WebUI buttons
- List Android saved Wi-Fi networks for one-tap SSID rule selection
- Keep manual SSID entry and allow saved-network chips to be toggled
- Remove post-write content comparison from subscription, SSID and quick-setting saves

#### Changelog v1.11.5 - 05-11-26
- Avoid fully loading settings.ini before simple subscription and SSID writes
- Return verified subscription and SSID values from the same root command that writes them
- Reduce dedicated Clash/Mihomo subscription saving from three root calls to one
- Fix the false “subscription write verification failed” result after a successful write
- Replace only the target line without spawning a process for every settings.ini line

#### Changelog v1.11.4 - 05-11-26
- Add a dedicated Clash/Mihomo subscription save action with write-after-read verification
- Keep Clash subscriptions isolated from other core configurations
- Add module network-state controls and editable SSID blacklist/whitelist settings
- Verify all quick settings and SSID values after writing settings.ini
- Make “Save and apply” the primary action and keep “Save only” explicit

#### Changelog v1.11.3 - 05-11-26
- Render local service status and current kernel version before network requests
- Run latest-version and latency checks through the asynchronous KernelSU process bridge
- Cache the latest stable Mihomo version for instant display on later visits
- Delay background network checks until after the first WebUI frame

#### Changelog v1.11.2 - 05-11-26
- Fix latest Mihomo version lookup on Android without storing the large GitHub response in an argument
- Show the exact settings.ini subscription source and add a manual reload action
- Stop production WebUI from silently falling back to demo subscription data
- Add a bottom Mihomo tab with an embedded dashboard and an external fallback
- Bust cached WebUI assets after module upgrades

#### Changelog v1.11.1 - 05-11-26
- Add live download and upload speed monitoring with a one-minute trend chart
- Add HTTPS access latency checks for Baidu, Google and YouTube
- Show the installed and latest stable Mihomo versions in the WebUI
- Add one-tap Mihomo kernel update with live progress output
- Use the official latest stable Mihomo release endpoint for kernel updates

#### Changelog v1.11.0 - 05-11-26
- Add a mobile-first module WebUI for service status and controls
- Add quick settings for core, network mode, IPv6, subscription and cron options
- Add subscription update, raw configuration viewer and runtime log viewer
- Publish a verified flashable ZIP and SHA-256 checksum from GitHub Actions

#### Changelog v1.10.2 - 05-09-25
- fix(scripts): use `/system/bin/sh` and add `curl` timeout options in box.tool
- fix: escape special characters in restore_ini sed replacement
- box.tool(subs): extend protocol detection & clarify error log
- feat: support Base64 subscription(clash/momo) file in box.tool
- refactor(settings): move GID list to separate gid.list.cfg
- Add restore and apply settings.ini functionality
- box: switch sing-box to single config file

#### Changelog v1.10.1 - 23-08-25
- fix: Improve SSID retrieval accuracy during network switching (network control)
