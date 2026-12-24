package com.finalpi.clashformagisk.data

import android.content.Context
import com.finalpi.clashformagisk.R
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Root-backed persistence for Mihomo Config Overrides:
 * - `/data/adb/clash/mihomo/override-ui.json`: structured visual override controls
 * - `/data/adb/clash/mihomo/override.yaml`: raw Clash Verge Rev / Mihomo Party merge YAML
 */
class OverrideRepository(private val context: Context) {

    companion object {
        const val MIHOMO_DIR = "/data/adb/clash/mihomo"
        const val UI_JSON_PATH = "$MIHOMO_DIR/override-ui.json"
        const val RAW_YAML_PATH = "$MIHOMO_DIR/override.yaml"
        const val MIHOMO_BIN = "/data/adb/clash/bin/mihomo"
    }

    private fun rootError(): String = context.getString(R.string.err_root_exec)

    suspend fun load(): Result<OverrideStoreData> {
        val cmd = """
            if [ -f "$UI_JSON_PATH" ]; then
              printf 'UI_B64='
              busybox base64 "$UI_JSON_PATH" | tr -d '\n'
              printf '\n'
            fi
            if [ -f "$RAW_YAML_PATH" ]; then
              printf 'YAML_B64='
              busybox base64 "$RAW_YAML_PATH" | tr -d '\n'
              printf '\n'
            fi
        """.trimIndent()
        val res = RootShell.exec(cmd, rootError())
        if (!res.isSuccess) {
            return Result.failure(
                IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_override_load_failed) })
            )
        }
        var uiJson = ""
        var rawYaml = ""
        res.stdout.lineSequence().forEach { line ->
            when {
                line.startsWith("UI_B64=") -> {
                    val b64 = line.removePrefix("UI_B64=").trim()
                    if (b64.isNotEmpty()) uiJson = RootShell.decodeBase64(b64)
                }
                line.startsWith("YAML_B64=") -> {
                    val b64 = line.removePrefix("YAML_B64=").trim()
                    if (b64.isNotEmpty()) rawYaml = RootShell.decodeBase64(b64)
                }
            }
        }
        val config = if (uiJson.isNotBlank()) parseConfig(uiJson) else MihomoOverrideConfig()
        return Result.success(OverrideStoreData(config = config, rawYaml = rawYaml))
    }

    suspend fun save(data: OverrideStoreData): Result<Unit> {
        val jsonB64 = RootShell.encodeBase64(serializeConfig(data.config))
        val yamlB64 = RootShell.encodeBase64(data.rawYaml)
        val cmd = """
            mkdir -p "$MIHOMO_DIR" &&
            printf '%s' '$jsonB64' | busybox base64 -d > "${UI_JSON_PATH}.tmp.${'$'}${'$'}" &&
            mv "${UI_JSON_PATH}.tmp.${'$'}${'$'}" "$UI_JSON_PATH" &&
            chmod 0644 "$UI_JSON_PATH" &&
            printf '%s' '$yamlB64' | busybox base64 -d > "${RAW_YAML_PATH}.tmp.${'$'}${'$'}" &&
            mv "${RAW_YAML_PATH}.tmp.${'$'}${'$'}" "$RAW_YAML_PATH" &&
            chmod 0644 "$RAW_YAML_PATH"
        """.trimIndent()
        val res = RootShell.exec(cmd, rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_override_save_failed) }))
    }

    /**
     * Validates a candidate merged YAML against the real `mihomo -t` binary without mutating config.yaml.
     */
    suspend fun validateMergedWithMihomo(mergedYaml: String): Result<Unit> {
        val b64 = RootShell.encodeBase64(mergedYaml)
        val cmd = """
            TMP_CFG="$MIHOMO_DIR/.override-check.${'$'}${'$'}.yaml"
            trap 'rm -f "${'$'}TMP_CFG"' EXIT
            printf '%s' '$b64' | busybox base64 -d > "${'$'}TMP_CFG" || exit 1
            if [ -x "$MIHOMO_BIN" ]; then
              "$MIHOMO_BIN" -t -d "$MIHOMO_DIR" -f "${'$'}TMP_CFG" 2>&1
            else
              echo "mihomo binary not installed; skipped core check"
            fi
        """.trimIndent()
        val res = RootShell.execIsolated(cmd, rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(
            IllegalStateException(
                res.combinedOutput.lines().lastOrNull { it.isNotBlank() }
                    ?: context.getString(R.string.profile_err_validate)
            )
        )
    }

    private fun parseConfig(raw: String): MihomoOverrideConfig {
        return runCatching {
            val o = JSONObject(raw)
            fun optTri(key: String): Boolean? = when {
                !o.has(key) || o.isNull(key) -> null
                else -> o.optBoolean(key)
            }
            fun optStrList(key: String): List<String> {
                val arr = o.optJSONArray(key) ?: return emptyList()
                return buildList {
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i, "").trim()
                        if (s.isNotEmpty()) add(s)
                    }
                }
            }
            fun optRules(key: String): List<CustomRuleEntry> {
                val arr = o.optJSONArray(key) ?: return emptyList()
                return buildList {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val rule = item.optString("rule", "").trim()
                        if (rule.isEmpty()) continue
                        add(
                            CustomRuleEntry(
                                id = item.optString("id", "").ifBlank { newRuleId() },
                                rule = rule,
                                enabled = item.optBoolean("enabled", true)
                            )
                        )
                    }
                }
            }
            val hostsMap = LinkedHashMap<String, String>()
            o.optJSONObject("customHosts")?.let { hObj ->
                val keys = hObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = hObj.optString(k, "").trim()
                    if (k.isNotBlank() && v.isNotEmpty()) hostsMap[k] = v
                }
            }

            MihomoOverrideConfig(
                enabled = o.optBoolean("enabled", false),
                unifiedDelay = optTri("unifiedDelay"),
                tcpConcurrent = optTri("tcpConcurrent"),
                findProcessMode = o.optString("findProcessMode", ""),
                globalClientFingerprint = o.optString("globalClientFingerprint", ""),
                geodataMode = optTri("geodataMode"),
                geodataLoader = o.optString("geodataLoader", ""),
                storeSelected = optTri("storeSelected"),
                storeFakeIp = optTri("storeFakeIp"),
                allowLan = optTri("allowLan"),
                logLevel = o.optString("logLevel", ""),
                keepAliveInterval = o.optInt("keepAliveInterval", 0),
                mixedPort = o.optInt("mixedPort", 0),
                controllerPort = o.optInt("controllerPort", 0),
                controllerSecret = o.optString("controllerSecret", ""),
                dnsEnhancedMode = o.optString("dnsEnhancedMode", ""),
                dnsRespectRules = optTri("dnsRespectRules"),
                dnsPreferH3 = optTri("dnsPreferH3"),
                dnsUseHosts = optTri("dnsUseHosts"),
                dnsCacheAlgorithm = o.optString("dnsCacheAlgorithm", ""),
                dnsDefaultNameservers = optStrList("dnsDefaultNameservers"),
                dnsNameservers = optStrList("dnsNameservers"),
                dnsFallback = optStrList("dnsFallback"),
                fakeIpFilterAppend = optStrList("fakeIpFilterAppend"),
                snifferEnable = optTri("snifferEnable"),
                snifferForceDnsMapping = optTri("snifferForceDnsMapping"),
                snifferParsePureIp = optTri("snifferParsePureIp"),
                snifferOverrideDestination = optTri("snifferOverrideDestination"),
                snifferSkipDomains = optStrList("snifferSkipDomains"),
                tunStack = o.optString("tunStack", ""),
                tunMtu = o.optInt("tunMtu", 0),
                tunStrictRoute = optTri("tunStrictRoute"),
                prependRules = optRules("prependRules"),
                appendRules = optRules("appendRules"),
                customHosts = hostsMap
            )
        }.getOrDefault(MihomoOverrideConfig())
    }

    private fun serializeConfig(c: MihomoOverrideConfig): String {
        val o = JSONObject()
        fun putTri(key: String, v: Boolean?) {
            if (v != null) o.put(key, v)
        }
        fun putList(key: String, list: List<String>) {
            o.put(key, JSONArray(list))
        }
        fun putRules(key: String, list: List<CustomRuleEntry>) {
            val arr = JSONArray()
            list.forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("rule", r.rule)
                        put("enabled", r.enabled)
                    }
                )
            }
            o.put(key, arr)
        }

        o.put("version", 1)
        o.put("enabled", c.enabled)
        putTri("unifiedDelay", c.unifiedDelay)
        putTri("tcpConcurrent", c.tcpConcurrent)
        o.put("findProcessMode", c.findProcessMode)
        o.put("globalClientFingerprint", c.globalClientFingerprint)
        putTri("geodataMode", c.geodataMode)
        o.put("geodataLoader", c.geodataLoader)
        putTri("storeSelected", c.storeSelected)
        putTri("storeFakeIp", c.storeFakeIp)
        putTri("allowLan", c.allowLan)
        o.put("logLevel", c.logLevel)
        o.put("keepAliveInterval", c.keepAliveInterval)
        o.put("mixedPort", c.mixedPort)
        o.put("controllerPort", c.controllerPort)
        o.put("controllerSecret", c.controllerSecret)
        o.put("dnsEnhancedMode", c.dnsEnhancedMode)
        putTri("dnsRespectRules", c.dnsRespectRules)
        putTri("dnsPreferH3", c.dnsPreferH3)
        putTri("dnsUseHosts", c.dnsUseHosts)
        o.put("dnsCacheAlgorithm", c.dnsCacheAlgorithm)
        putList("dnsDefaultNameservers", c.dnsDefaultNameservers)
        putList("dnsNameservers", c.dnsNameservers)
        putList("dnsFallback", c.dnsFallback)
        putList("fakeIpFilterAppend", c.fakeIpFilterAppend)
        putTri("snifferEnable", c.snifferEnable)
        putTri("snifferForceDnsMapping", c.snifferForceDnsMapping)
        putTri("snifferParsePureIp", c.snifferParsePureIp)
        putTri("snifferOverrideDestination", c.snifferOverrideDestination)
        putList("snifferSkipDomains", c.snifferSkipDomains)
        o.put("tunStack", c.tunStack)
        o.put("tunMtu", c.tunMtu)
        putTri("tunStrictRoute", c.tunStrictRoute)
        putRules("prependRules", c.prependRules)
        putRules("appendRules", c.appendRules)
        val hostsObj = JSONObject()
        c.customHosts.forEach { (k, v) -> hostsObj.put(k, v) }
        o.put("customHosts", hostsObj)
        return o.toString(2)
    }

    fun newRuleId(): String = "r_" + UUID.randomUUID().toString().replace("-", "").take(8)
}
