# Clash for Root 使用说明

## ⚠️ 注意事项
- 请确保配置文件不会造成流量循环，否则可能导致网络异常或重启。
- 仅在服务停止时手动修改 `/data/adb/clash/mihomo/config.yaml`，确保监听端口与 `/data/adb/clash/settings.ini` 中的 `tproxy_port`（`9898`）和 `redir_port`（`9797`）一致。

## 📦 安装与迁移
1. 通过 Magisk / KernelSU / APatch 管理器刷入 `clash_for_root-*.zip`（不支持 Recovery）。
2. 刷入时会自动安装内置的 **Clash for Root** 原生 Android App（如刷入环境限制 `pm install`，会在首次重启进入桌面后自动补装）。首次打开 App 即可通过内置「新手引导」完成 Root 授权（自动识别 Magisk / KernelSU / APatch）、一键下载内核与资源、添加订阅并启动代理。
3. 若设备此前安装过旧版 `clash_for_magisk`、`box_for_magisk` 或 `box_for_root`，刷入时会自动清理旧模块目录，完整保留 `/data/adb/clash`（或迁移 `/data/adb/box`）中的 Mihomo 内核、配置、订阅及过滤规则（原 `/data/adb/box` 会保留作备份，确认无误后可手动删除）。
4. 刷入后重启设备。

## 🔧 内核与面板更新
联网后可通过以下命令或 WebUI 更新：
```shell
# 更新 Mihomo 内核
su -c /data/adb/clash/scripts/clash.tool upkernel

# 更新 Zashboard 面板
su -c /data/adb/clash/scripts/clash.tool upxui

# 更新 Geo 数据库（Country.mmdb / GeoIP.dat / GeoSite.dat）
su -c /data/adb/clash/scripts/clash.tool geox

# 更新订阅
su -c /data/adb/clash/scripts/clash.tool subs

# 一次性更新全部（内核 + GeoX + 订阅 + 面板）
su -c /data/adb/clash/scripts/clash.tool all
```

## ⚙️ 常用配置

### 核心文件位置
- 主配置：`/data/adb/clash/settings.ini`（已精简为纯 `key=value` 配置，运行时函数与列表解析位于 `/data/adb/clash/scripts/clash.env`）
- Mihomo 内核：`/data/adb/clash/bin/mihomo`
- Mihomo 配置：`/data/adb/clash/mihomo/config.yaml`（原始订阅快照与高级覆写 `override-ui.json` / `override.yaml` 位于 `/data/adb/clash/mihomo/profiles/`）
- 运行日志：`/data/adb/clash/run/runs.log`、`/data/adb/clash/run/mihomo.log`

### 代理模式（`network_mode`）
在 `/data/adb/clash/settings.ini` 或 WebUI「配置」页中设置：
- `tproxy`：使用 TProxy 代理 TCP 和 UDP（默认）。
- `redirect`：重定向 TCP，UDP 直连。
- `mixed`：重定向 TCP，通过 TUN 转发 UDP。
- `enhance`：重定向 TCP，使用 TProxy 代理 UDP。
- `tun`：通过自动路由的 TUN 接口代理 TCP 和 UDP。

### 应用、进程与接口过滤
- **应用过滤**（`/data/adb/clash/package.list.cfg`）：
  - `mode:blacklist`（默认）：代理除列表外的所有应用。
  - `mode:whitelist`：仅代理列表中的应用。
  - 每行填写一个包名，可选用户 ID 前缀（如 `0:com.termux`）。
- **进程 GID 过滤**（`/data/adb/clash/gid.list.cfg`）：每行填写一个数字 GID，跟随 `package.list.cfg` 的黑/白名单模式。
- **网络接口过滤**（`/data/adb/clash/ap.list.cfg`）：`allow <prefix>` 包含接口，`ignore <prefix>` 排除接口。默认包含 `ap+`、`wlan+`、`rndis+`、`swlan+`、`ncm+`、`eth+`。
- 当在 `tproxy`/`redirect`/`mixed`/`enhance` 模式下启用了应用/GID 过滤或接口 `ignore` 规则，且 Mihomo 使用 `fake-ip` 模式时，启动脚本会自动切换为 `redir-host` 并开启 `sniffer`。

### Wi-Fi / SSID 自动控制
可在 WebUI「配置」页或 `settings.ini` 中配置：
- `enable_network_service_control`：开启按网络状态自动启停服务。
- `use_module_on_wifi_disconnect` / `use_module_on_wifi`：移动网络与 Wi-Fi 下的开关策略。
- `use_ssid_matching`、`use_wifi_list_mode`（`blacklist` / `whitelist`）、`wifi_ssids_list`：按 Wi-Fi SSID 规则自动开关。

### 定时更新与高级功能
可在配套 App「设置 → 高级功能」中直接图形化管理以下高级选项（也可在 `settings.ini` 中手动配置）：
- **Mihomo 配置覆写**：支持三态（跟随订阅 / 开启 / 关闭）全局覆写通用参数、DNS、嗅探、TUN、自定义规则（前置或智能插入 `MATCH` 之前）、Custom Hosts 及 `override.yaml`（支持 `prepend-rules`/`append-rules` 等语法）；订阅手动更新与后台定时更新会自动重新合并并通过 `mihomo -t` 校验。
- **拦截 App QUIC（`quic`）**：默认在 TProxy 与 TUN 模式下丢弃普通应用的 UDP 443 流量以强制回退 TCP，同时豁免 Mihomo 自身 UID/GID，确保 Hysteria2 / TUIC / DoQ 节点正常工作。
- **定时更新策略**：支持在 App 中设置 `auto_update_interval`（`6`/`12`/`24` 小时）与 `auto_update_wifi_only`（仅 Wi-Fi 更新），同时兼容 `settings.ini` 的 `run_crontab`、`update_geo`、`update_subscription`、`interva_update` 与 `/data/adb/clash/crontab.cfg`：
```shell
su -c /data/adb/clash/scripts/clash.service cron
su -c /data/adb/clash/scripts/clash.service kcron
```
- **Cgroup 资源限制与诊断**：支持通过 App 配置内存上限（`cgroup_memcg` / `memcg_limit`）、CPU 绑定（`cgroup_cpuset` / `allow_cpu`）与磁盘 I/O 权重（`cgroup_blkio` / `weight`），以及一键清理运行缓存和生成诊断报告。

## ▶️ 手动启停与快捷命令
创建 `/data/adb/clash/manual` 可关闭开机自启与管理器开关联动，改由手动控制：
```shell
# 快捷命令（同时兼容 /dev/cfm）
su -c /dev/cfr start
su -c /dev/cfr stop
su -c /dev/cfr s status
su -c /dev/cfr t check

# 直接调用脚本
su -c /data/adb/clash/scripts/clash.service start && su -c /data/adb/clash/scripts/clash.iptables enable
su -c /data/adb/clash/scripts/clash.iptables disable && su -c /data/adb/clash/scripts/clash.service stop
```

## 🗑️ 卸载
在 Root 管理器中卸载模块会自动删除 `/data/adb/clash` 与启动脚本。手动清理命令：
```shell
su -c rm -rf /data/adb/clash
su -c rm -rf /data/adb/service.d/clash_service.sh
su -c rm -rf /data/adb/ksu/service.d/clash_service.sh
su -c rm -rf /data/adb/modules/clash_for_root
su -c rm -f /dev/cfr /dev/cfm
```
