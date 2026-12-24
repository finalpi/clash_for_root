# Clash for Magisk

基于 **Mihomo (Clash.Meta)** 内核的 Android Root 透明代理模块，支持 [Magisk](https://github.com/topjohnwu/Magisk)、[KernelSU](https://github.com/tiann/KernelSU) 和 [APatch](https://github.com/bmax121/APatch)。

> 详细中文配置指南见 [docs/index_zh.md](docs/index_zh.md)。

## 特性
- **纯 Mihomo 内核**：精简所有无关内核，目录与脚本统一指向 Mihomo。
- **原生 Android 配套 App（刷入自动安装）**：基于 Jetpack Compose + Material 3 构建，支持原生节点切换与批量测速、出站模式热切换、实时流量曲线与连接统计、一键安全更新订阅（校验 + 失败自动回滚）、Mihomo 内核在线更新、图形化应用分流黑白名单、Wi-Fi/SSID 自动开关、日志查看与内嵌 Zashboard 面板；模块刷入时自动安装（若刷入期受限则开机后自动补装）。
- **内置模块 WebUI**：同时保留 KernelSU / APatch WebUI 控制台。
- **多种代理模式**：支持 `tproxy`、`redirect`、`mixed`、`enhance`、`tun`。
- **细粒度过滤**：支持应用黑白名单（`package.list.cfg`）、进程 GID 过滤（`gid.list.cfg`）、网络接口过滤（`ap.list.cfg`）。
- **自动化运维**：支持开机自启、模块开关监听、Wi-Fi/SSID 状态自动控制、定时更新 Geo 数据与订阅、可选 cgroup 资源限制。
- **平滑升级迁移**：安装时自动检测并迁移旧版 `/data/adb/box` 的 Mihomo 内核、配置、订阅及过滤列表到 `/data/adb/clash`。

## 安装
从 Release 下载 `clash_for_magisk-*.zip`，在 Magisk / KernelSU / APatch 管理器中刷入（不支持 Recovery 刷入，KernelSU 需 versionCode ≥ `10670`）。

安装过程会通过音量键询问是否启用 `ghfast.top` 下载加速、是否下载或更新 `yq` / `curl` / `mihomo`（含 GeoX 与 Zashboard 面板），以及是否恢复或迁移旧配置。安装完成后重启设备。

## 目录结构
- 模块目录：`/data/adb/modules/clash_for_magisk`
- 持久化数据与脚本：`/data/adb/clash`
- 主配置文件：`/data/adb/clash/settings.ini`
- Mihomo 内核：`/data/adb/clash/bin/mihomo`
- Mihomo 配置与数据：`/data/adb/clash/mihomo/config.yaml`（面板位于 `dashboard/`，Geo 文件位于该目录）
- 运行日志与状态：`/data/adb/clash/run`

## 代理模式
在 `/data/adb/clash/settings.ini` 中配置 `network_mode`（默认 `tproxy`）：

| 模式 | 说明 |
| --- | --- |
| `tproxy` | TCP + UDP 全走 TProxy（默认） |
| `redirect` | Redirect 代理 TCP，UDP 直连 |
| `mixed` | Redirect 代理 TCP，TUN 代理 UDP |
| `enhance` | Redirect 代理 TCP，TProxy 代理 UDP |
| `tun` | 通过自动路由的 TUN 网卡代理 TCP + UDP |

## 服务控制与维护命令
通过快捷命令 `/dev/cfm`：
```bash
su -c /dev/cfm start
su -c /dev/cfm stop
su -c /dev/cfm help
```

或直接调用脚本：
```bash
# 启动
su -c /data/adb/clash/scripts/clash.service start && su -c /data/adb/clash/scripts/clash.iptables enable

# 停止
su -c /data/adb/clash/scripts/clash.iptables disable && su -c /data/adb/clash/scripts/clash.service stop

# 工具命令（check / geox / subs / geosub / upkernel / upxui / upyq / upcurl / reload / all）
su -c /data/adb/clash/scripts/clash.tool help
```

创建 `/data/adb/clash/manual` 可进入纯手动模式（禁用开机自启与管理器开关监听）。

## 卸载
在 Magisk / KernelSU / APatch 管理器中卸载模块即可自动清理 `/data/adb/clash` 与启动脚本。如需手动清理：
```bash
su -c rm -rf /data/adb/clash
su -c rm -rf /data/adb/service.d/clash_service.sh
su -c rm -rf /data/adb/ksu/service.d/clash_service.sh
su -c rm -rf /data/adb/modules/clash_for_magisk
su -c rm -f /dev/cfm
```

## License
本项目基于 GPL-3.0 协议开源，详见 [LICENSE](LICENSE)。
