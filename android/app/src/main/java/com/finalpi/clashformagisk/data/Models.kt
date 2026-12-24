package com.finalpi.clashformagisk.data

import android.graphics.drawable.Drawable
import androidx.annotation.StringRes
import com.finalpi.clashformagisk.R

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
) {
    val isSuccess: Boolean get() = exitCode == 0
    val combinedOutput: String
        get() = listOf(stdout.trim(), stderr.trim()).filter { it.isNotEmpty() }.joinToString("\n")
}

data class ModuleStatus(
    val running: Boolean = false,
    val pid: String = "",
    val uptime: String = "",
    val core: String = "mihomo",
    val mode: String = "tproxy",
    val version: String = "",
    val configPath: String = "/data/adb/clash/mihomo/config.yaml",
    val panelUrl: String = "http://127.0.0.1:9090/ui/"
)

data class ModuleSettings(
    val networkMode: String = "tproxy",
    val ipv6: Boolean = false,
    val dnsHijack: Boolean = true,
    val renew: Boolean = false,
    val updateSubscription: Boolean = false,
    val runCrontab: Boolean = false,
    val customRulesSubs: Boolean = false,
    val enableNetworkServiceControl: Boolean = false,
    val useModuleOnWifiDisconnect: Boolean = true,
    val useModuleOnWifi: Boolean = false,
    val useSsidMatching: Boolean = false,
    val useWifiListMode: String = "blacklist",
    val useGhproxy: Boolean = false,
    val mihomoStable: Boolean = true,
    val subscriptionUrls: List<String> = emptyList(),
    val wifiSsids: List<String> = emptyList()
)

data class KernelInfo(
    val current: String = "",
    val latest: String = "",
    val updateAvailable: Boolean = false,
    val channel: String = "stable",
    val checked: Boolean = false
)

data class ControllerConfig(
    val host: String = "127.0.0.1",
    val port: Int = 9090,
    val secret: String = ""
) {
    val baseUrl: String get() = "http://$host:$port"
    val dashboardUrl: String
        get() = if (secret.isNotBlank()) {
            "$baseUrl/ui/?hostname=$host&port=$port&secret=${java.net.URLEncoder.encode(secret, "UTF-8")}"
        } else {
            "$baseUrl/ui/"
        }
}

data class ProxyNode(
    val name: String,
    val type: String,
    val delayMs: Int? = null,
    val isGroup: Boolean = false
)

data class ProxyGroup(
    val name: String,
    val type: String,
    val now: String,
    val all: List<String>
) {
    val isSelectable: Boolean
        get() = type.equals("Selector", ignoreCase = true) ||
            type.equals("Fallback", ignoreCase = true) ||
            type.equals("URLTest", ignoreCase = true)
}

data class ProxyOverview(
    val outboundMode: String = "rule",
    val groups: List<ProxyGroup> = emptyList(),
    val nodes: Map<String, ProxyNode> = emptyMap()
)

data class TrafficState(
    val downBytesPerSec: Long = 0L,
    val upBytesPerSec: Long = 0L,
    val totalDownload: Long = 0L,
    val totalUpload: Long = 0L,
    val activeConnections: Int = 0,
    val downHistory: List<Long> = emptyList(),
    val upHistory: List<Long> = emptyList()
)

data class SiteLatency(
    val label: String,
    val url: String,
    val delayMs: Int? = null,
    val timedOut: Boolean = false,
    val loading: Boolean = false
)

data class AppFilterConfig(
    val mode: String = "blacklist", // blacklist or whitelist
    val selectedPackages: Set<String> = emptySet(),
    val preservedScopedEntries: Set<String> = emptySet() // Explicit user:package lines (e.g. 999:com.example)
)

data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val icon: Drawable? = null
)

enum class LogSource(@StringRes val labelRes: Int, val path: String) {
    RUNS(R.string.log_runs, "/data/adb/clash/run/runs.log"),
    MIHOMO(R.string.log_mihomo, "/data/adb/clash/run/mihomo.log"),
    NETSWITCH(R.string.log_netswitch, "/data/adb/clash/run/netswitch.log")
}
