# Clash for Root

[English](README.md) | 简体中文

基于 **Mihomo (Clash.Meta)** 内核的 Android Root 透明代理模块，支持 [Magisk](https://github.com/topjohnwu/Magisk)、[KernelSU](https://github.com/tiann/KernelSU) 和 [APatch](https://github.com/bmax121/APatch)，内置原生 Jetpack Compose + Material 3 配套 App。

> 详细中文配置指南见 [docs/index_zh.md](docs/index_zh.md)。

## 特性
- **纯 Mihomo 内核**：精简所有无关内核，目录与脚本统一指向 Mihomo（`/data/adb/clash`、CLI `/dev/cfr` 及兼容别名 `/dev/cfm`）。
- **原生 Android 配套 App（刷入自动安装）**：基于 Jetpack Compose + Material 3 构建，支持深色曜石 / 浅色瓷白 / Material You 动态取色与中英文双语：
  - **开箱即用新手引导**：概览页内置智能 4 步引导卡片（自动识别 Magisk / KernelSU / APatch 并一键直达授权、一键安装内核 + GeoX + Zashboard 且支持行内切换 `ghfast.top` 镜像、直达添加订阅、一键启动代理），完成后自动收起，老用户零干扰。
  - **概览仪表盘**：FlClash 风格 Bloom 启停按钮、出站模式热切换（规则 / 全局 / 直连）、WebSocket 实时上下行流量波浪曲线、连通性测速与 Mihomo 内核在线升级（稳定版 / Alpha + 可选 `ghfast.top` 加速）。
  - **代理策略组看板 & 专注选节点**：主路由链路面包屑、2 列策略组延迟健康度总览、点击弹出 88% 高度专注节点选择面板（单列完整节点名、子组下钻、一键测速、定位当前节点与顶部灵动悬浮提示）。
  - **实时流量请求监控**：通过 Mihomo `/connections` WebSocket 实时推送查看活跃与已关闭连接，支持按代理 / 直连 / 拦截筛选、按时间 / 实时网速 / 流量排序、查看完整转发链路与命中规则，以及单条/全部断开。
  - **多订阅管理与一键切换**：支持添加与管理多条远程/本地订阅，自动解析 `Subscription-Userinfo` 流量进度条与到期倒计时、`Content-Disposition` 自动命名、`mihomo -t` 校验通过后原子切换配置（失败自动回滚）。
  - **精细分流、自动化与高级覆写**：图形化应用分流黑白名单（兼容双开/多用户 UID）、独立 Wi-Fi 名单规则页（当前连接置顶一键开关）、专属「高级功能」页（拦截 App QUIC 且自动放行 Mihomo 自身的 Hysteria2/TUIC、热点共享代理、Cgroup 资源限制与诊断工具）、4 标签 **Mihomo 配置覆写编辑器**（三态通用/DNS/Sniffer/TUN 选项、可视化规则构建器且追加规则自动插入 `MATCH` 之前、自定义 Hosts、支持 `prepend-rules`/`append-rules` 的原始合并 YAML 与 `mihomo -t` 预览校验）、运行日志查看与内嵌 Zashboard 面板；模块刷入时自动安装（若刷入期受限则开机后自动补装）。
- **内置模块 WebUI**：同时保留 KernelSU / APatch WebUI 控制台。
- **多种代理模式**：支持 `tproxy`、`redirect`、`mixed`、`enhance`、`tun`。
- **网络与防断网加固**：无损拦截 App IPv6 泄漏（保留 VoLTE 与 5G 464XLAT）、可配置 DNS 劫持（兼容 AdGuard Home 共存）、Doze 防休眠定时调度与缩进感知 YAML 自动规范化。
- **平滑升级迁移**：安装时自动清理旧版 `clash_for_magisk`、`box_for_magisk` 与 `box_for_root` 模块，完整保留 `/data/adb/clash`（或迁移 `/data/adb/box`）中的 Mihomo 内核、配置、订阅及过滤列表。

## 界面预览

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/preview-overview.png" width="260" alt="概览仪表盘（深色）" />
      <br /><sub><b>概览仪表盘</b> · Bloom 启停与实时流量曲线</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/preview-proxies.png" width="260" alt="策略组看板与顶部灵动悬浮提示" />
      <br /><sub><b>策略组看板</b> · 链路总览与顶部悬浮提示</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/preview-node-picker.png" width="260" alt="专注选节点面板" />
      <br /><sub><b>专注选节点面板</b> · 单列完整名与一键测速</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/preview-requests.png" width="260" alt="实时流量请求监控" />
      <br /><sub><b>实时流量请求</b> · 分流筛选与链路追踪</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/preview-profiles.png" width="260" alt="多订阅管理与一键切换" />
      <br /><sub><b>多订阅切换</b> · 流量进度条与到期倒计时</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/preview-overview-light.png" width="260" alt="概览仪表盘（浅色主题）" />
      <br /><sub><b>浅色瓷白主题</b> · 支持深浅切换与动态取色</sub>
    </td>
  </tr>
</table>

<details>
<summary>查看更多页面预览（Wi-Fi 名单规则）</summary>
<br />
<p align="center">
  <img src="docs/images/preview-wifi-rules.png" width="260" alt="Wi-Fi 名单规则" />
</p>
</details>

## 安装
从 [Release](https://github.com/finalpi/clash_for_root/releases) 下载 `clash_for_root-*.zip`，在 Magisk / KernelSU / APatch 管理器中刷入（不支持 Recovery 刷入，KernelSU 需 versionCode ≥ `10670`）。

安装过程精简为 2 步中英双语音量键确认（是否开启 `ghfast.top` 加速、是否一键下载 Mihomo 内核 + GeoX + Zashboard，10 秒无操作按推荐默认值继续）。重启后打开 **Clash for Root** App，按首页新手引导完成 Root 授权、添加订阅与一键启动即可。

## 目录结构
- 模块目录：`/data/adb/modules/clash_for_root`
- 持久化数据与脚本：`/data/adb/clash`
- 主配置文件：`/data/adb/clash/settings.ini`（纯 `key=value` 配置；运行时辅助函数已拆至 `/data/adb/clash/scripts/clash.env`）
- Mihomo 内核：`/data/adb/clash/bin/mihomo`
- Mihomo 配置与数据：`/data/adb/clash/mihomo/config.yaml`（面板位于 `dashboard/`，多订阅缓存及覆写文件 `override-ui.json`/`override.yaml` 位于 `profiles/`，Geo 文件位于该目录）
- 运行日志与状态：`/data/adb/clash/run`

## 代理模式
在 `/data/adb/clash/settings.ini` 或配套 App 的「设置」页中配置 `network_mode`（默认 `tproxy`）：

| 模式 | 说明 |
| --- | --- |
| `tproxy` | TCP + UDP 全走 TProxy（默认） |
| `redirect` | Redirect 代理 TCP，UDP 直连 |
| `mixed` | Redirect 代理 TCP，TUN 代理 UDP |
| `enhance` | Redirect 代理 TCP，TProxy 代理 UDP |
| `tun` | 通过自动路由的 TUN 网卡代理 TCP + UDP |

## 服务控制与维护命令
通过快捷命令 `/dev/cfr`（同时保留 `/dev/cfm` 兼容别名）：
```bash
su -c /dev/cfr start
su -c /dev/cfr stop
su -c /dev/cfr help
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
su -c rm -rf /data/adb/modules/clash_for_root
su -c rm -f /dev/cfr /dev/cfm
```

## License
本项目基于 GPL-3.0 协议开源，详见 [LICENSE](LICENSE)。
