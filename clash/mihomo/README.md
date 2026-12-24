# Mihomo 配置参考

本模块使用 **Mihomo (Clash.Meta)** 作为唯一核心，配置文件位于 `/data/adb/clash/mihomo/config.yaml`。

## 官方文档
- [Mihomo Wiki](https://wiki.metacubex.one/)

## 示例配置 (YAML)

```yaml
mixed-port: 7890
allow-lan: true
mode: rule
log-level: info
external-controller: 0.0.0.0:9090
external-ui: ./dashboard

dns:
  enable: true
  listen: 0.0.0.0:1053
  enhanced-mode: fake-ip
  nameserver:
    - 223.5.5.5
    - 119.29.29.29

proxies:
  - name: "Example Proxy"
    type: vmess
    server: server.example.com
    port: 443
    uuid: abcdefgh-1234-5678-90ab-cdef12345678
    alterId: 0
    cipher: auto
    tls: true

proxy-groups:
  - name: "PROXY"
    type: select
    proxies:
      - "Example Proxy"
      - DIRECT

rules:
  - DOMAIN-SUFFIX,example.com,PROXY
  - MATCH,DIRECT
```
