package com.finalpi.clashformagisk.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.finalpi.clashformagisk.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ModuleRepository(private val context: Context) {

    companion object {
        const val WEBUI_SERVICE = "/data/adb/clash/scripts/webui.service"
        const val CLASH_TOOL = "/data/adb/clash/scripts/clash.tool"
        const val MIHOMO_CONFIG = "/data/adb/clash/mihomo/config.yaml"
        const val PACKAGE_LIST_CFG = "/data/adb/clash/package.list.cfg"
        const val AP_LIST_CFG = "/data/adb/clash/ap.list.cfg"
    }

    val apiClient = MihomoApiClient(context)

    private fun rootError(): String = context.getString(R.string.err_root_exec)

    suspend fun checkRoot(): Boolean = RootShell.hasRoot()

    suspend fun fetchStatus(): Result<ModuleStatus> {
        val res = RootShell.exec("$WEBUI_SERVICE status", rootError())
        if (!res.isSuccess) return Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_status_failed) }))
        val pairs = RootShell.parseBase64Pairs(res.stdout)
        val mihomoInstalled = if (pairs.containsKey("mihomo_installed")) {
            pairs["mihomo_installed"] == "true"
        } else {
            true
        }
        val hasValidConfig = if (pairs.containsKey("has_valid_config")) {
            pairs["has_valid_config"] == "true"
        } else {
            true
        }
        return Result.success(
            ModuleStatus(
                running = pairs["running"] == "true",
                pid = pairs["pid"].orEmpty(),
                uptime = pairs["uptime"].orEmpty(),
                core = pairs["core"].orEmpty().ifBlank { "mihomo" },
                mode = pairs["mode"].orEmpty().ifBlank { "tproxy" },
                version = pairs["version"].orEmpty(),
                configPath = pairs["config_path"].orEmpty().ifBlank { MIHOMO_CONFIG },
                panelUrl = pairs["panel_url"].orEmpty().ifBlank { "http://127.0.0.1:9090/ui/" },
                mihomoInstalled = mihomoInstalled,
                hasValidConfig = hasValidConfig,
                manualMode = pairs["manual_mode"] == "true"
            )
        )
    }

    suspend fun fetchSettings(): Result<ModuleSettings> {
        val res = RootShell.exec("$WEBUI_SERVICE settings", rootError())
        if (!res.isSuccess) return Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_settings_failed) }))
        val p = RootShell.parseBase64Pairs(res.stdout)
        return Result.success(
            ModuleSettings(
                networkMode = p["network_mode"].orEmpty().ifBlank { "tproxy" },
                tproxyPort = p["tproxy_port"]?.toIntOrNull()?.takeIf { it in 1024..65535 } ?: 9898,
                redirPort = p["redir_port"]?.toIntOrNull()?.takeIf { it in 1024..65535 } ?: 9797,
                ipv6 = p["ipv6"] == "true",
                dnsHijack = p["dns_hijack"] != "disable",
                quicEnabled = p["quic"] != "disable",
                renew = p["renew"] == "true",
                updateSubscription = p["update_subscription"] == "true",
                runCrontab = p["run_crontab"] == "true",
                autoUpdateIntervalHours = p["auto_update_interval"]?.toIntOrNull()?.takeIf { it in listOf(6, 12, 24) } ?: 6,
                autoUpdateWifiOnly = p["auto_update_wifi_only"] == "true",
                customRulesSubs = p["custom_rules_subs"] == "true",
                enableNetworkServiceControl = p["enable_network_service_control"] == "true",
                useModuleOnWifiDisconnect = p["use_module_on_wifi_disconnect"] != "false",
                useModuleOnWifi = p["use_module_on_wifi"] == "true",
                useSsidMatching = p["use_ssid_matching"] == "true",
                useWifiListMode = p["use_wifi_list_mode"].orEmpty().ifBlank { "blacklist" },
                useGhproxy = p["use_ghproxy"] == "true",
                mihomoStable = p["mihomo_stable"] != "disable",
                cgroupMemcg = p["cgroup_memcg"] == "true",
                memcgLimit = p["memcg_limit"].orEmpty().ifBlank { "100M" },
                cgroupCpuset = p["cgroup_cpuset"] == "true",
                allowCpu = p["allow_cpu"].orEmpty().ifBlank { "0-7" },
                cgroupBlkio = p["cgroup_blkio"] == "true",
                blkioWeight = p["weight"].orEmpty().ifBlank { "900" },
                subscriptionUrls = p["subscription_urls"].orEmpty()
                    .lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList(),
                wifiSsids = p["wifi_ssids"].orEmpty()
                    .lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
            )
        )
    }

    suspend fun fetchKernelInfo(): Result<KernelInfo> {
        // Network curl lookup -> run isolated so it never blocks fast persistent root UI reads
        val res = RootShell.execIsolated("$WEBUI_SERVICE kernel-info", rootError())
        if (!res.isSuccess) return Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_kernel_check_failed) }))
        val p = RootShell.parseBase64Pairs(res.stdout)
        val current = p["current"].orEmpty()
        val latest = p["latest"].orEmpty()
        return Result.success(
            KernelInfo(
                current = current,
                latest = latest,
                updateAvailable = p["update_available"] == "true",
                channel = p["channel"].orEmpty().ifBlank { "stable" },
                checked = true
            )
        )
    }

    suspend fun fetchControllerConfig(): ControllerConfig {
        val cmd = """
            if [ -f "$MIHOMO_CONFIG" ]; then
              ctrl=$(awk '!/^ *#/ && /^external-controller:/ {gsub(/\r/, ""); sub(/^[^:]*:[[:space:]]*/, ""); gsub(/["'\'' ]/, ""); print; exit}' "$MIHOMO_CONFIG" 2>/dev/null)
              sec=$(awk '!/^ *#/ && /^secret:/ {gsub(/\r/, ""); sub(/^[^:]*:[[:space:]]*/, ""); gsub(/["'\'' ]/, ""); print; exit}' "$MIHOMO_CONFIG" 2>/dev/null)
              printf 'ctrl=%s\nsec=%s\n' "${'$'}ctrl" "${'$'}sec"
            fi
        """.trimIndent()
        val res = RootShell.exec(cmd)
        if (!res.isSuccess) return ControllerConfig()
        var ctrl = ""
        var secret = ""
        res.stdout.lineSequence().forEach { line ->
            when {
                line.startsWith("ctrl=") -> ctrl = line.removePrefix("ctrl=").trim()
                line.startsWith("sec=") -> secret = line.removePrefix("sec=").trim()
            }
        }
        val port = ctrl.substringAfterLast(':', "9090").toIntOrNull() ?: 9090
        return ControllerConfig(host = "127.0.0.1", port = port, secret = secret)
    }

    suspend fun fetchWifiNetworks(): Result<WifiNetworkInfo> {
        val res = RootShell.exec("$WEBUI_SERVICE saved-ssids", rootError())
        if (!res.isSuccess) return Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_saved_ssids_failed) }))
        val p = RootShell.parseBase64Pairs(res.stdout)
        val list = p["saved_ssids"].orEmpty()
            .lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        var current = p["current_ssid"].orEmpty().trim()
        // Fallback for devices still running an older webui.service without current_ssid emission
        if (current.isEmpty() && !p.containsKey("current_ssid")) {
            val statusRes = RootShell.exec(
                """cmd wifi status 2>/dev/null | busybox awk -F'"' '/Wifi is connected to "/ && ${'$'}2 != "" && ${'$'}2 != "<unknown ssid>" {print ${'$'}2; exit}'"""
            )
            if (statusRes.isSuccess) {
                current = statusRes.stdout.trim()
            }
        }
        return Result.success(WifiNetworkInfo(savedSsids = list, currentSsid = current))
    }

    suspend fun saveSetting(key: String, value: String): ShellResult {
        val encoded = RootShell.encodeBase64(value)
        return RootShell.exec("$WEBUI_SERVICE set $key $encoded")
    }

    suspend fun saveSubscriptions(urls: List<String>): ShellResult {
        val arg = if (urls.isEmpty()) "''" else urls.joinToString(",") { RootShell.encodeBase64(it) }
        return RootShell.exec("$WEBUI_SERVICE set-subscriptions $arg")
    }

    suspend fun saveSsids(ssids: List<String>): ShellResult {
        val arg = if (ssids.isEmpty()) "''" else ssids.joinToString(",") { RootShell.encodeBase64(it) }
        return RootShell.exec("$WEBUI_SERVICE set-ssids $arg")
    }

    /**
     * Persists only the modified fields (or all fields when [previous] is null) in a single
     * batched root invocation instead of 16 separate sequential `su` forks.
     */
    suspend fun saveAllSettings(
        settings: ModuleSettings,
        previous: ModuleSettings? = null
    ): Result<Unit> {
        val cmds = mutableListOf<String>()
        fun maybeSet(key: String, newVal: String, oldVal: String?) {
            if (previous == null || newVal != oldVal) {
                val encoded = RootShell.encodeBase64(newVal)
                cmds.add("\"$WEBUI_SERVICE\" set $key $encoded >/dev/null")
            }
        }

        maybeSet("network_mode", settings.networkMode, previous?.networkMode)
        maybeSet("tproxy_port", settings.tproxyPort.toString(), previous?.tproxyPort?.toString())
        maybeSet("redir_port", settings.redirPort.toString(), previous?.redirPort?.toString())
        maybeSet("ipv6", settings.ipv6.toString(), previous?.ipv6?.toString())
        maybeSet("dns_hijack", if (settings.dnsHijack) "enable" else "disable", previous?.let { if (it.dnsHijack) "enable" else "disable" })
        maybeSet("quic", if (settings.quicEnabled) "enable" else "disable", previous?.let { if (it.quicEnabled) "enable" else "disable" })
        maybeSet("renew", settings.renew.toString(), previous?.renew?.toString())
        maybeSet("update_subscription", settings.updateSubscription.toString(), previous?.updateSubscription?.toString())
        maybeSet("run_crontab", settings.runCrontab.toString(), previous?.runCrontab?.toString())
        maybeSet("auto_update_interval", settings.autoUpdateIntervalHours.toString(), previous?.autoUpdateIntervalHours?.toString())
        maybeSet("auto_update_wifi_only", settings.autoUpdateWifiOnly.toString(), previous?.autoUpdateWifiOnly?.toString())
        maybeSet("custom_rules_subs", settings.customRulesSubs.toString(), previous?.customRulesSubs?.toString())
        maybeSet("enable_network_service_control", settings.enableNetworkServiceControl.toString(), previous?.enableNetworkServiceControl?.toString())
        maybeSet("use_module_on_wifi_disconnect", settings.useModuleOnWifiDisconnect.toString(), previous?.useModuleOnWifiDisconnect?.toString())
        maybeSet("use_module_on_wifi", settings.useModuleOnWifi.toString(), previous?.useModuleOnWifi?.toString())
        maybeSet("use_ssid_matching", settings.useSsidMatching.toString(), previous?.useSsidMatching?.toString())
        maybeSet("use_wifi_list_mode", settings.useWifiListMode, previous?.useWifiListMode)
        maybeSet("use_ghproxy", settings.useGhproxy.toString(), previous?.useGhproxy?.toString())
        maybeSet("mihomo_stable", if (settings.mihomoStable) "enable" else "disable", previous?.let { if (it.mihomoStable) "enable" else "disable" })
        maybeSet("cgroup_memcg", settings.cgroupMemcg.toString(), previous?.cgroupMemcg?.toString())
        maybeSet("memcg_limit", settings.memcgLimit, previous?.memcgLimit)
        maybeSet("cgroup_cpuset", settings.cgroupCpuset.toString(), previous?.cgroupCpuset?.toString())
        maybeSet("allow_cpu", settings.allowCpu, previous?.allowCpu)
        maybeSet("cgroup_blkio", settings.cgroupBlkio.toString(), previous?.cgroupBlkio?.toString())
        maybeSet("weight", settings.blkioWeight, previous?.blkioWeight)

        if (previous == null || settings.subscriptionUrls != previous.subscriptionUrls) {
            val subArg = if (settings.subscriptionUrls.isEmpty()) "''"
            else settings.subscriptionUrls.joinToString(",") { RootShell.encodeBase64(it) }
            cmds.add("\"$WEBUI_SERVICE\" set-subscriptions $subArg >/dev/null")
        }
        if (previous == null || settings.wifiSsids != previous.wifiSsids) {
            val ssidArg = if (settings.wifiSsids.isEmpty()) "''"
            else settings.wifiSsids.joinToString(",") { RootShell.encodeBase64(it) }
            cmds.add("\"$WEBUI_SERVICE\" set-ssids $ssidArg >/dev/null")
        }

        if (cmds.isEmpty()) return Result.success(Unit)
        val batch = "set -e\n" + cmds.joinToString("\n")
        val res = RootShell.exec(batch, rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.settings_save_failed) }))
    }

    suspend fun setManualMode(manual: Boolean): Result<Unit> {
        val res = RootShell.exec("$WEBUI_SERVICE set-manual $manual", rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.settings_save_failed) }))
    }

    suspend fun fetchHotspotConfig(): Result<HotspotProxyConfig> {
        val res = RootShell.exec("if [ -f \"$AP_LIST_CFG\" ]; then cat \"$AP_LIST_CFG\"; fi", rootError())
        if (!res.isSuccess) return Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.settings_save_failed) }))
        val allows = LinkedHashSet<String>()
        val ignores = LinkedHashSet<String>()
        res.stdout.lineSequence().forEach { raw ->
            val line = raw.substringBefore('#').trim()
            if (line.startsWith("allow ")) {
                val iface = line.removePrefix("allow ").trim()
                if (iface.isNotEmpty()) allows.add(iface)
            } else if (line.startsWith("ignore ")) {
                val iface = line.removePrefix("ignore ").trim()
                if (iface.isNotEmpty()) ignores.add(iface)
            }
        }
        return Result.success(
            HotspotProxyConfig(
                allowInterfaces = allows.toList(),
                ignoreInterfaces = ignores.toList()
            )
        )
    }

    suspend fun saveHotspotConfig(config: HotspotProxyConfig): Result<Unit> {
        val content = buildString {
            appendLine("# Managed by Clash for Root app")
            appendLine("# Allow hotspot / downstream tethering interfaces")
            config.allowInterfaces.map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach {
                appendLine("allow $it")
            }
            appendLine("# Ignore specific outbound interfaces")
            config.ignoreInterfaces.map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach {
                appendLine("ignore $it")
            }
        }
        val b64 = RootShell.encodeBase64(content)
        val cmd = "printf '%s' '$b64' | busybox base64 -d > \"$AP_LIST_CFG\" && chmod 0644 \"$AP_LIST_CFG\""
        val res = RootShell.exec(cmd, rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.settings_save_failed) }))
    }

    suspend fun runServiceActionStream(action: String, onLine: (String) -> Unit): ShellResult {
        return RootShell.execStream("$WEBUI_SERVICE $action", onLine, rootError())
    }

    suspend fun runToolStream(subcommand: String, onLine: (String) -> Unit): ShellResult {
        return RootShell.execStream("$CLASH_TOOL $subcommand", onLine, rootError())
    }

    suspend fun fetchRawConfig(): Result<String> {
        val res = RootShell.exec("$WEBUI_SERVICE config", rootError())
        return if (res.isSuccess) Result.success(res.stdout)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_read_config_failed) }))
    }

    suspend fun fetchLogs(source: LogSource): Result<String> {
        val cmd = "if [ -f \"${source.path}\" ]; then tail -n 300 \"${source.path}\"; else echo \"__MISSING__\"; fi"
        val res = RootShell.exec(cmd, rootError())
        return if (res.isSuccess) {
            val out = res.stdout.trim()
            if (out == "__MISSING__") Result.success(context.getString(R.string.logs_file_missing, source.path))
            else Result.success(res.stdout)
        } else {
            Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_read_logs_failed) }))
        }
    }

    suspend fun fetchAppFilterConfig(): Result<AppFilterConfig> {
        val res = RootShell.exec("if [ -f \"$PACKAGE_LIST_CFG\" ]; then cat \"$PACKAGE_LIST_CFG\"; fi", rootError())
        if (!res.isSuccess) return Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_read_app_filter_failed) }))
        var mode = "blacklist"
        val packages = LinkedHashSet<String>()
        val scopedEntries = LinkedHashSet<String>()
        res.stdout.lineSequence().forEach { raw ->
            val line = raw.substringBefore('#').trim()
            if (line.isEmpty()) return@forEach
            if (line.startsWith("mode:")) {
                val parsed = line.removePrefix("mode:").trim()
                if (parsed == "whitelist" || parsed == "white") mode = "whitelist"
                else mode = "blacklist"
            } else if (line.contains('.')) {
                if (line.contains(':')) {
                    val userPrefix = line.substringBefore(':').trim()
                    val pkg = line.substringAfter(':').trim()
                    if (pkg.isNotEmpty()) {
                        if (userPrefix == "0") packages.add(pkg)
                        else scopedEntries.add("$userPrefix:$pkg")
                    }
                } else {
                    packages.add(line)
                }
            }
        }
        return Result.success(
            AppFilterConfig(
                mode = mode,
                selectedPackages = packages,
                preservedScopedEntries = scopedEntries
            )
        )
    }

    suspend fun saveAppFilterConfig(config: AppFilterConfig): Result<Unit> {
        val content = buildString {
            appendLine("# black/white list mode.")
            appendLine("mode:${config.mode}")
            appendLine("# Managed by Clash for Root app")
            config.selectedPackages.sorted().forEach { pkg ->
                appendLine(pkg)
            }
            config.preservedScopedEntries.sorted().forEach { entry ->
                appendLine(entry)
            }
        }
        val b64 = RootShell.encodeBase64(content)
        val cmd = "printf '%s' '$b64' | busybox base64 -d > \"$PACKAGE_LIST_CFG\" && chmod 0644 \"$PACKAGE_LIST_CFG\""
        val res = RootShell.exec(cmd, rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_save_app_filter_failed) }))
    }

    suspend fun loadInstalledApps(): List<InstalledAppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        apps.asSequence()
            .filter { it.packageName != context.packageName }
            .map { info ->
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                    (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                val label = runCatching { pm.getApplicationLabel(info).toString() }.getOrDefault(info.packageName)
                val icon = runCatching { pm.getApplicationIcon(info) }.getOrNull()
                InstalledAppItem(
                    packageName = info.packageName,
                    label = label,
                    isSystem = isSystem,
                    icon = icon
                )
            }
            .sortedWith(compareBy<InstalledAppItem> { it.isSystem }.thenBy { it.label.lowercase() })
            .toList()
    }
}
