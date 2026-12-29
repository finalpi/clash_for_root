package com.finalpi.clashformagisk.data

import android.graphics.drawable.Drawable
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.finalpi.clashformagisk.R

@Immutable
data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
) {
    val isSuccess: Boolean get() = exitCode == 0
    val combinedOutput: String
        get() = listOf(stdout.trim(), stderr.trim()).filter { it.isNotEmpty() }.joinToString("\n")
}

@Immutable
data class ModuleStatus(
    val running: Boolean = false,
    val pid: String = "",
    val uptime: String = "",
    val core: String = "mihomo",
    val mode: String = "tproxy",
    val version: String = "",
    val configPath: String = "/data/adb/clash/mihomo/config.yaml",
    val panelUrl: String = "http://127.0.0.1:9090/ui/",
    val mihomoInstalled: Boolean = true,
    val hasValidConfig: Boolean = true,
    val manualMode: Boolean = false
)

@Immutable
data class ModuleSettings(
    val networkMode: String = "tproxy",
    val tproxyPort: Int = 9898,
    val redirPort: Int = 9797,
    val ipv6: Boolean = false,
    val dnsHijack: Boolean = true,
    val quicEnabled: Boolean = true,
    val renew: Boolean = true,
    val updateSubscription: Boolean = true,
    val runCrontab: Boolean = false,
    val autoUpdateIntervalHours: Int = 6,
    val autoUpdateWifiOnly: Boolean = false,
    val customRulesSubs: Boolean = false,
    val enableNetworkServiceControl: Boolean = false,
    val useModuleOnWifiDisconnect: Boolean = true,
    val useModuleOnWifi: Boolean = false,
    val useSsidMatching: Boolean = false,
    val useWifiListMode: String = "blacklist",
    val useGhproxy: Boolean = false,
    val mihomoStable: Boolean = true,
    val cgroupMemcg: Boolean = false,
    val memcgLimit: String = "100M",
    val cgroupCpuset: Boolean = false,
    val allowCpu: String = "0-7",
    val cgroupBlkio: Boolean = false,
    val blkioWeight: String = "900",
    val subscriptionUrls: List<String> = emptyList(),
    val wifiSsids: List<String> = emptyList()
)

@Immutable
data class HotspotProxyConfig(
    val allowInterfaces: List<String> = listOf("ap+", "swlan+", "wlan1", "wlan2", "rndis+", "ncm+", "eth+"),
    val ignoreInterfaces: List<String> = emptyList()
) {
    val enabled: Boolean get() = allowInterfaces.isNotEmpty()
}

@Immutable
data class CustomRuleEntry(
    val id: String,
    val rule: String,
    val enabled: Boolean = true
)

@Immutable
data class MihomoOverrideConfig(
    val enabled: Boolean = false,
    // Core & Performance (null = Follow subscription)
    val unifiedDelay: Boolean? = null,
    val tcpConcurrent: Boolean? = null,
    val findProcessMode: String = "",
    val globalClientFingerprint: String = "",
    val geodataMode: Boolean? = null,
    val geodataLoader: String = "",
    val storeSelected: Boolean? = null,
    val storeFakeIp: Boolean? = null,
    val allowLan: Boolean? = null,
    val logLevel: String = "",
    val keepAliveInterval: Int = 0,
    val mixedPort: Int = 0,
    val controllerPort: Int = 0,
    val controllerSecret: String = "",
    // DNS
    val dnsEnhancedMode: String = "",
    val dnsRespectRules: Boolean? = null,
    val dnsPreferH3: Boolean? = null,
    val dnsUseHosts: Boolean? = null,
    val dnsCacheAlgorithm: String = "",
    val dnsDefaultNameservers: List<String> = emptyList(),
    val dnsNameservers: List<String> = emptyList(),
    val dnsFallback: List<String> = emptyList(),
    val fakeIpFilterAppend: List<String> = emptyList(),
    // Domain Sniffer
    val snifferEnable: Boolean? = null,
    val snifferForceDnsMapping: Boolean? = null,
    val snifferParsePureIp: Boolean? = null,
    val snifferOverrideDestination: Boolean? = null,
    val snifferSkipDomains: List<String> = emptyList(),
    // TUN
    val tunStack: String = "",
    val tunMtu: Int = 0,
    val tunStrictRoute: Boolean? = null,
    // Routing Rules & Hosts
    val prependRules: List<CustomRuleEntry> = emptyList(),
    val appendRules: List<CustomRuleEntry> = emptyList(),
    val customHosts: Map<String, String> = emptyMap()
) {
    val activeFieldCount: Int
        get() {
            var count = 0
            if (unifiedDelay != null) count++
            if (tcpConcurrent != null) count++
            if (findProcessMode.isNotBlank()) count++
            if (globalClientFingerprint.isNotBlank()) count++
            if (geodataMode != null) count++
            if (geodataLoader.isNotBlank()) count++
            if (storeSelected != null) count++
            if (storeFakeIp != null) count++
            if (allowLan != null) count++
            if (logLevel.isNotBlank()) count++
            if (keepAliveInterval > 0) count++
            if (mixedPort > 0) count++
            if (controllerPort > 0) count++
            if (controllerSecret.isNotBlank()) count++
            if (dnsEnhancedMode.isNotBlank()) count++
            if (dnsRespectRules != null) count++
            if (dnsPreferH3 != null) count++
            if (dnsUseHosts != null) count++
            if (dnsCacheAlgorithm.isNotBlank()) count++
            if (dnsDefaultNameservers.isNotEmpty()) count++
            if (dnsNameservers.isNotEmpty()) count++
            if (dnsFallback.isNotEmpty()) count++
            if (fakeIpFilterAppend.isNotEmpty()) count++
            if (snifferEnable != null) count++
            if (snifferForceDnsMapping != null) count++
            if (snifferParsePureIp != null) count++
            if (snifferOverrideDestination != null) count++
            if (snifferSkipDomains.isNotEmpty()) count++
            if (tunStack.isNotBlank()) count++
            if (tunMtu > 0) count++
            if (tunStrictRoute != null) count++
            count += prependRules.count { it.enabled && it.rule.isNotBlank() }
            count += appendRules.count { it.enabled && it.rule.isNotBlank() }
            count += customHosts.size
            return count
        }
}

@Immutable
data class OverrideStoreData(
    val config: MihomoOverrideConfig = MihomoOverrideConfig(),
    val rawYaml: String = ""
) {
    val hasCustomYaml: Boolean
        get() = rawYaml.lineSequence().any { line ->
            val t = line.trim()
            t.isNotEmpty() && !t.startsWith("#")
        }
}

@Immutable
data class WifiNetworkInfo(
    val savedSsids: List<String> = emptyList(),
    val currentSsid: String = ""
)

@Immutable
data class KernelInfo(
    val current: String = "",
    val latest: String = "",
    val updateAvailable: Boolean = false,
    val channel: String = "stable",
    val checked: Boolean = false
)

@Immutable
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

@Immutable
data class ProxyNode(
    val name: String,
    val type: String,
    val delayMs: Int? = null,
    val isGroup: Boolean = false
)

@Immutable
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

@Immutable
data class ProxyOverview(
    val outboundMode: String = "rule",
    val groups: List<ProxyGroup> = emptyList(),
    val nodes: Map<String, ProxyNode> = emptyMap()
) {
    /**
     * Resolves a proxy group's active selection recursively down to the leaf proxy node
     * (e.g. "🚀 节点选择" -> "🇭🇰 香港节点" -> "香港 01"), guarded against cycles.
     */
    fun resolveLeafNode(startName: String, maxDepth: Int = 8): String {
        return resolveChain(startName, maxDepth).lastOrNull() ?: startName
    }

    /**
     * Returns the full routing chain starting from [startName] down to the leaf node.
     */
    fun resolveChain(startName: String, maxDepth: Int = 8): List<String> {
        val groupLookup = groups.associateBy { it.name }
        val chain = ArrayList<String>(4)
        var current = startName
        val visited = HashSet<String>()
        var depth = 0
        while (depth < maxDepth && current.isNotBlank() && visited.add(current)) {
            chain.add(current)
            val g = groupLookup[current] ?: break
            if (g.now.isBlank()) break
            current = g.now
            depth++
        }
        return chain
    }
}

@Immutable
data class TrafficState(
    val downBytesPerSec: Long = 0L,
    val upBytesPerSec: Long = 0L,
    val totalDownload: Long = 0L,
    val totalUpload: Long = 0L,
    val activeConnections: Int = 0,
    val downHistory: List<Long> = emptyList(),
    val upHistory: List<Long> = emptyList()
)

@Immutable
data class SiteLatency(
    val label: String,
    val url: String,
    val delayMs: Int? = null,
    val timedOut: Boolean = false,
    val loading: Boolean = false
)

enum class UnlockCategory {
    ALL,
    AI,
    STREAMING
}

enum class UnlockServiceId(
    val displayName: String,
    val badgeGlyph: String,
    val brandColorHex: Long,
    val category: UnlockCategory
) {
    CHATGPT("ChatGPT", "G", 0xFF10A37FL, UnlockCategory.AI),
    CLAUDE("Claude", "C", 0xFFD97757L, UnlockCategory.AI),
    GEMINI("Gemini", "✦", 0xFF4285F4L, UnlockCategory.AI),
    GROK("Grok", "X", 0xFF94A3B8L, UnlockCategory.AI),
    NETFLIX("Netflix", "N", 0xFFE50914L, UnlockCategory.STREAMING),
    YOUTUBE("YouTube", "▶", 0xFFFF0033L, UnlockCategory.STREAMING),
    DISNEY_PLUS("Disney+", "D+", 0xFF113CCFL, UnlockCategory.STREAMING),
    TIKTOK("TikTok", "♪", 0xFFFE2C55L, UnlockCategory.STREAMING)
}

enum class UnlockStatus {
    IDLE,
    TESTING,
    UNLOCKED,
    PARTIAL,
    UNSUPPORTED,
    BLOCKED,
    ERROR
}

enum class UnlockNote {
    NONE,
    FULL_ACCESS,
    ORIGINALS_ONLY,
    API_ONLY,
    REGION_RESTRICTED,
    IP_BANNED,
    WAF_CHALLENGE,
    RATE_LIMITED,
    NETWORK_ERROR
}

@Immutable
data class UnlockServiceResult(
    val id: UnlockServiceId,
    val status: UnlockStatus = UnlockStatus.IDLE,
    val regionCode: String = "",
    val note: UnlockNote = UnlockNote.NONE,
    val latencyMs: Int? = null,
    val detailText: String = ""
)

@Immutable
data class ExitNodeInfo(
    val ip: String = "",
    val regionCode: String = "",
    val colo: String = "",
    val loading: Boolean = false
)

@Immutable
data class AppFilterConfig(
    val mode: String = "blacklist", // blacklist or whitelist
    val selectedPackages: Set<String> = emptySet(),
    val preservedScopedEntries: Set<String> = emptySet() // Explicit user:package lines (e.g. 999:com.example)
)

@Immutable
data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val icon: Drawable? = null
)

@Immutable
data class ThemePrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val accentPreset: AccentPreset = AccentPreset.AURORA_MINT
)

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

enum class AccentPreset(@StringRes val labelRes: Int) {
    AURORA_MINT(R.string.accent_mint),
    OCEAN_COBALT(R.string.accent_cobalt),
    CYBER_AMETHYST(R.string.accent_amethyst),
    AMBER_GOLD(R.string.accent_amber)
}

enum class ProxyViewMode {
    BOARD,
    TABS
}

enum class ProxySortMode {
    DEFAULT,
    DELAY,
    NAME
}

enum class ToastTone {
    SUCCESS,
    INFO,
    WARNING,
    ERROR
}

@Immutable
data class ToastEvent(
    val id: Long,
    val message: String,
    val tone: ToastTone = ToastTone.INFO
)

@Immutable
data class ConnectionItem(
    val id: String,
    val host: String,
    val destinationIp: String = "",
    val destinationPort: String = "",
    val sourceIp: String = "",
    val sourcePort: String = "",
    val network: String = "TCP",
    val inboundType: String = "",
    val process: String = "",
    val rule: String = "",
    val rulePayload: String = "",
    val chains: List<String> = emptyList(), // Ordered group -> ... -> outbound leaf
    val uploadBytes: Long = 0L,
    val downloadBytes: Long = 0L,
    val uploadSpeed: Long = 0L,
    val downloadSpeed: Long = 0L,
    val startIso: String = "",
    val startEpochMs: Long = 0L,
    val active: Boolean = true
) {
    val displayTarget: String
        get() {
            val base = host.ifBlank { destinationIp.ifBlank { "—" } }
            return if (destinationPort.isNotBlank() && !base.endsWith(":$destinationPort")) {
                "$base:$destinationPort"
            } else {
                base
            }
        }

    val finalOutbound: String
        get() = chains.lastOrNull().orEmpty()

    val routeCategory: ConnectionRouteFilter
        get() {
            val leaf = finalOutbound.uppercase()
            return when {
                leaf == "DIRECT" -> ConnectionRouteFilter.DIRECT
                leaf.startsWith("REJECT") || leaf == "DROP" || leaf == "BLOCK" -> ConnectionRouteFilter.REJECT
                else -> ConnectionRouteFilter.PROXY
            }
        }

    val totalBytes: Long get() = uploadBytes + downloadBytes
    val totalSpeed: Long get() = uploadSpeed + downloadSpeed
}

@Immutable
data class ConnectionsSnapshot(
    val downloadTotal: Long = 0L,
    val uploadTotal: Long = 0L,
    val connections: List<ConnectionItem> = emptyList()
)

enum class ConnectionFilterTab {
    ACTIVE,
    CLOSED,
    ALL
}

enum class ConnectionRouteFilter {
    ALL,
    PROXY,
    DIRECT,
    REJECT
}

enum class ConnectionSortMode {
    TIME,
    TRAFFIC,
    SPEED
}

@Immutable
data class SubscriptionUsage(
    val upload: Long = 0L,
    val download: Long = 0L,
    val total: Long = 0L,
    val expireEpochSec: Long = 0L
) {
    val used: Long get() = (upload + download).coerceAtLeast(0L)
    val hasTraffic: Boolean get() = total > 0L
    val progress: Float
        get() = if (total > 0L) (used.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
}

@Immutable
data class SubscriptionProfile(
    val id: String,
    val name: String,
    val url: String = "",
    val isLocal: Boolean = false,
    val updatedAtMs: Long = 0L,
    val usage: SubscriptionUsage? = null,
    val webPageUrl: String = "",
    val updateIntervalHours: Int = 0,
    val nodeCount: Int = 0,
    val hasLocalFile: Boolean = false
) {
    val hostLabel: String
        get() = runCatching { java.net.URI(url).host.orEmpty() }.getOrDefault("")
}

enum class LogSource(@StringRes val labelRes: Int, val path: String) {
    RUNS(R.string.log_runs, "/data/adb/clash/run/runs.log"),
    MIHOMO(R.string.log_mihomo, "/data/adb/clash/run/mihomo.log"),
    NETSWITCH(R.string.log_netswitch, "/data/adb/clash/run/netswitch.log")
}
