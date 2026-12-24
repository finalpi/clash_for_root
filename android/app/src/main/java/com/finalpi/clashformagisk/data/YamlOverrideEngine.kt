package com.finalpi.clashformagisk.data

import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor
import org.yaml.snakeyaml.error.MarkedYAMLException
import org.yaml.snakeyaml.representer.Representer

/**
 * Native Mihomo YAML Override & Merge Engine.
 *
 * Precedence (lowest -> highest):
 * 1. Raw subscription snapshot (`profiles/<id>.yaml`) — never mutated in place.
 * 2. Visual override controls ([MihomoOverrideConfig]) — tri-state ("follow" leaves base intact).
 * 3. Raw custom merge YAML (`override.yaml`) — supports deep map merge plus Clash Verge Rev /
 *    Mihomo Party list-injection keys (`prepend-rules` / `+rules`, `append-rules` / `rules+`,
 *    `prepend-proxies`, `append-proxies`, `prepend-proxy-groups`, `append-proxy-groups`,
 *    and `append-fake-ip-filter`).
 */
object YamlOverrideEngine {

    private fun createYaml(): Yaml {
        val loaderOptions = LoaderOptions().apply {
            // Support very large multi-hundred-node subscription YAMLs with anchors
            codePointLimit = 32 * 1024 * 1024
            maxAliasesForCollections = 256
            isAllowDuplicateKeys = true
        }
        val dumperOptions = DumperOptions().apply {
            defaultFlowStyle = DumperOptions.FlowStyle.BLOCK
            indent = 2
            indicatorIndent = 0
            isAllowUnicode = true
            width = 4096
            lineBreak = DumperOptions.LineBreak.UNIX
        }
        val representer = Representer(dumperOptions).apply {
            defaultFlowStyle = DumperOptions.FlowStyle.BLOCK
        }
        return Yaml(SafeConstructor(loaderOptions), representer, dumperOptions)
    }

    /**
     * Validates standalone custom override YAML syntax before saving.
     */
    fun validateOverrideSyntax(rawOverrideYaml: String): Result<Unit> {
        if (rawOverrideYaml.isBlank()) return Result.success(Unit)
        return runCatching {
            val loaded = createYaml().load<Any?>(rawOverrideYaml)
            if (loaded != null && loaded !is Map<*, *>) {
                throw IllegalArgumentException("Override YAML root must be a key-value mapping")
            }
        }.fold(
            onSuccess = { Result.success(Unit) },
            onFailure = { Result.failure(IllegalArgumentException(formatYamlError(it))) }
        )
    }

    /**
     * Merges [baseYaml] with [uiConfig] and [rawOverrideYaml].
     * Returns [baseYaml] untouched when `[uiConfig.enabled] == false`.
     */
    fun merge(
        baseYaml: String,
        uiConfig: MihomoOverrideConfig,
        rawOverrideYaml: String
    ): Result<String> {
        if (!uiConfig.enabled) return Result.success(baseYaml)

        val hasUiChanges = uiConfig.activeFieldCount > 0
        val hasRawYaml = rawOverrideYaml.lineSequence().any { line ->
            val t = line.trim()
            t.isNotEmpty() && !t.startsWith("#")
        }
        if (!hasUiChanges && !hasRawYaml) return Result.success(baseYaml)

        return runCatching {
            val yaml = createYaml()
            val baseAny = yaml.load<Any?>(baseYaml)
            val root: LinkedHashMap<String, Any?> = when (baseAny) {
                null -> LinkedHashMap()
                is Map<*, *> -> copyMap(baseAny)
                else -> throw IllegalArgumentException("Base config.yaml root is not a valid YAML mapping")
            }

            // 1. Apply structured visual overrides
            if (hasUiChanges) {
                applyVisualOverrides(root, uiConfig)
            }

            // 2. Apply raw custom merge YAML (highest priority)
            if (hasRawYaml) {
                val patchAny = yaml.load<Any?>(rawOverrideYaml)
                if (patchAny != null) {
                    if (patchAny !is Map<*, *>) {
                        throw IllegalArgumentException("Override YAML root must be a key-value mapping")
                    }
                    applyRawPatch(root, copyMap(patchAny))
                }
            }

            yaml.dump(root)
        }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { Result.failure(IllegalArgumentException(formatYamlError(it))) }
        )
    }

    private fun applyVisualOverrides(root: LinkedHashMap<String, Any?>, cfg: MihomoOverrideConfig) {
        // Core & Performance
        cfg.unifiedDelay?.let { root["unified-delay"] = it }
        cfg.tcpConcurrent?.let { root["tcp-concurrent"] = it }
        if (cfg.findProcessMode.isNotBlank()) root["find-process-mode"] = cfg.findProcessMode
        if (cfg.globalClientFingerprint.isNotBlank()) root["global-client-fingerprint"] = cfg.globalClientFingerprint
        cfg.geodataMode?.let { root["geodata-mode"] = it }
        if (cfg.geodataLoader.isNotBlank()) root["geodata-loader"] = cfg.geodataLoader
        cfg.allowLan?.let { root["allow-lan"] = it }
        if (cfg.logLevel.isNotBlank()) root["log-level"] = cfg.logLevel
        if (cfg.keepAliveInterval > 0) root["keep-alive-interval"] = cfg.keepAliveInterval
        if (cfg.mixedPort in 1024..65535) root["mixed-port"] = cfg.mixedPort
        if (cfg.controllerPort in 1024..65535) root["external-controller"] = "0.0.0.0:${cfg.controllerPort}"
        if (cfg.controllerSecret.isNotBlank()) root["secret"] = cfg.controllerSecret

        if (cfg.storeSelected != null || cfg.storeFakeIp != null) {
            val profile = ensureSubMap(root, "profile")
            cfg.storeSelected?.let { profile["store-selected"] = it }
            cfg.storeFakeIp?.let { profile["store-fake-ip"] = it }
        }

        // DNS
        val hasDnsChanges = cfg.dnsEnhancedMode.isNotBlank() ||
            cfg.dnsRespectRules != null ||
            cfg.dnsPreferH3 != null ||
            cfg.dnsUseHosts != null ||
            cfg.dnsCacheAlgorithm.isNotBlank() ||
            cfg.dnsDefaultNameservers.isNotEmpty() ||
            cfg.dnsNameservers.isNotEmpty() ||
            cfg.dnsFallback.isNotEmpty() ||
            cfg.fakeIpFilterAppend.isNotEmpty()

        if (hasDnsChanges) {
            val dns = ensureSubMap(root, "dns")
            if (cfg.dnsEnhancedMode.isNotBlank()) dns["enhanced-mode"] = cfg.dnsEnhancedMode
            cfg.dnsRespectRules?.let { dns["respect-rules"] = it }
            cfg.dnsPreferH3?.let { dns["prefer-h3"] = it }
            cfg.dnsUseHosts?.let { dns["use-hosts"] = it }
            if (cfg.dnsCacheAlgorithm.isNotBlank()) dns["cache-algorithm"] = cfg.dnsCacheAlgorithm
            if (cfg.dnsDefaultNameservers.isNotEmpty()) dns["default-nameserver"] = ArrayList(cfg.dnsDefaultNameservers)
            if (cfg.dnsNameservers.isNotEmpty()) dns["nameserver"] = ArrayList(cfg.dnsNameservers)
            if (cfg.dnsFallback.isNotEmpty()) dns["fallback"] = ArrayList(cfg.dnsFallback)
            if (cfg.fakeIpFilterAppend.isNotEmpty()) {
                appendUniqueStrings(dns, "fake-ip-filter", cfg.fakeIpFilterAppend)
            }
        }

        // Domain Sniffer
        val hasSnifferChanges = cfg.snifferEnable != null ||
            cfg.snifferForceDnsMapping != null ||
            cfg.snifferParsePureIp != null ||
            cfg.snifferOverrideDestination != null ||
            cfg.snifferSkipDomains.isNotEmpty()

        if (hasSnifferChanges) {
            val sniffer = ensureSubMap(root, "sniffer")
            cfg.snifferEnable?.let { sniffer["enable"] = it }
            cfg.snifferForceDnsMapping?.let { sniffer["force-dns-mapping"] = it }
            cfg.snifferParsePureIp?.let { sniffer["parse-pure-ip"] = it }
            cfg.snifferOverrideDestination?.let { sniffer["override-destination"] = it }
            if (cfg.snifferEnable == true && !sniffer.containsKey("sniff")) {
                sniffer["sniff"] = defaultSniffBlock()
            }
            if (cfg.snifferSkipDomains.isNotEmpty()) {
                appendUniqueStrings(sniffer, "skip-domain", cfg.snifferSkipDomains)
            }
        }

        // TUN
        val hasTunChanges = cfg.tunStack.isNotBlank() || cfg.tunMtu > 0 || cfg.tunStrictRoute != null
        if (hasTunChanges) {
            val tun = ensureSubMap(root, "tun")
            if (cfg.tunStack.isNotBlank()) tun["stack"] = cfg.tunStack
            if (cfg.tunMtu in 1280..9000) tun["mtu"] = cfg.tunMtu
            cfg.tunStrictRoute?.let { tun["strict-route"] = it }
        }

        // Hosts
        if (cfg.customHosts.isNotEmpty()) {
            val hosts = ensureSubMap(root, "hosts")
            cfg.customHosts.forEach { (host, ip) ->
                val h = host.trim()
                val v = ip.trim()
                if (h.isNotEmpty() && v.isNotEmpty()) {
                    hosts[h] = v
                }
            }
        }

        // Custom Routing Rules
        val enabledPrepend = cfg.prependRules.filter { it.enabled && it.rule.isNotBlank() }.map { it.rule.trim() }
        val enabledAppend = cfg.appendRules.filter { it.enabled && it.rule.isNotBlank() }.map { it.rule.trim() }
        if (enabledPrepend.isNotEmpty()) {
            prependListItems(root, "rules", enabledPrepend)
        }
        if (enabledAppend.isNotEmpty()) {
            appendRulesBeforeMatch(root, enabledAppend)
        }
    }

    private fun applyRawPatch(root: LinkedHashMap<String, Any?>, patch: LinkedHashMap<String, Any?>) {
        patch.forEach { (key, value) ->
            when (key) {
                "prepend-rules", "+rules" -> {
                    val items = asMutableList(value)
                    if (items.isNotEmpty()) prependListItems(root, "rules", items)
                }
                "append-rules", "rules+" -> {
                    val items = asMutableList(value)
                    if (items.isNotEmpty()) appendRulesBeforeMatch(root, items)
                }
                "prepend-proxies", "+proxies" -> {
                    val items = asMutableList(value)
                    if (items.isNotEmpty()) prependListItems(root, "proxies", items)
                }
                "append-proxies", "proxies+" -> {
                    val items = asMutableList(value)
                    if (items.isNotEmpty()) appendListItems(root, "proxies", items)
                }
                "prepend-proxy-groups", "+proxy-groups" -> {
                    val items = asMutableList(value)
                    if (items.isNotEmpty()) prependListItems(root, "proxy-groups", items)
                }
                "append-proxy-groups", "proxy-groups+" -> {
                    val items = asMutableList(value)
                    if (items.isNotEmpty()) appendListItems(root, "proxy-groups", items)
                }
                "append-fake-ip-filter" -> {
                    val items = asMutableList(value).mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotEmpty() } }
                    if (items.isNotEmpty()) {
                        val dns = ensureSubMap(root, "dns")
                        appendUniqueStrings(dns, "fake-ip-filter", items)
                    }
                }
                else -> {
                    val existing = root[key]
                    if (existing is Map<*, *> && value is Map<*, *>) {
                        val merged = copyMap(existing)
                        deepMergeInto(merged, copyMap(value))
                        root[key] = merged
                    } else {
                        root[key] = deepCopyValue(value)
                    }
                }
            }
        }
    }

    private fun deepMergeInto(target: LinkedHashMap<String, Any?>, patch: LinkedHashMap<String, Any?>) {
        patch.forEach { (k, v) ->
            val cur = target[k]
            if (cur is Map<*, *> && v is Map<*, *>) {
                val merged = copyMap(cur)
                deepMergeInto(merged, copyMap(v))
                target[k] = merged
            } else {
                target[k] = deepCopyValue(v)
            }
        }
    }

    private fun ensureSubMap(root: LinkedHashMap<String, Any?>, key: String): LinkedHashMap<String, Any?> {
        val existing = root[key]
        val map = if (existing is Map<*, *>) copyMap(existing) else LinkedHashMap()
        root[key] = map
        return map
    }

    private fun appendUniqueStrings(map: LinkedHashMap<String, Any?>, key: String, additions: List<String>) {
        val current = asMutableList(map[key])
        val seen = current.mapTo(HashSet()) { it?.toString()?.trim().orEmpty() }
        additions.forEach { raw ->
            val trimmed = raw.trim()
            if (trimmed.isNotEmpty() && seen.add(trimmed)) {
                current.add(trimmed)
            }
        }
        map[key] = current
    }

    private fun prependListItems(root: LinkedHashMap<String, Any?>, key: String, items: List<Any?>) {
        val current = asMutableList(root[key])
        val next = ArrayList<Any?>(items.size + current.size)
        items.forEach { next.add(deepCopyValue(it)) }
        next.addAll(current)
        root[key] = next
    }

    private fun appendListItems(root: LinkedHashMap<String, Any?>, key: String, items: List<Any?>) {
        val current = asMutableList(root[key])
        items.forEach { current.add(deepCopyValue(it)) }
        root[key] = current
    }

    /**
     * Inserts appended rules immediately BEFORE a trailing `MATCH,...` / `FINAL,...` catch-all rule
     * so user rules actually execute instead of becoming dead rules below `MATCH`.
     */
    private fun appendRulesBeforeMatch(root: LinkedHashMap<String, Any?>, items: List<Any?>) {
        val current = asMutableList(root["rules"])
        val matchIdx = current.indexOfLast { entry ->
            val text = entry?.toString()?.trim().orEmpty().uppercase()
            text.startsWith("MATCH,") || text.startsWith("FINAL,")
        }
        val copied = items.map { deepCopyValue(it) }
        if (matchIdx >= 0) {
            current.addAll(matchIdx, copied)
        } else {
            current.addAll(copied)
        }
        root["rules"] = current
    }

    private fun defaultSniffBlock(): LinkedHashMap<String, Any?> {
        return linkedMapOf(
            "HTTP" to linkedMapOf("ports" to listOf(80, "8080-8880"), "override-destination" to true),
            "TLS" to linkedMapOf("ports" to listOf(443, 8443)),
            "QUIC" to linkedMapOf("ports" to listOf(443, 8443))
        )
    }

    private fun asMutableList(value: Any?): ArrayList<Any?> = when (value) {
        is List<*> -> ArrayList(value.map { deepCopyValue(it) })
        else -> ArrayList()
    }

    private fun copyMap(map: Map<*, *>): LinkedHashMap<String, Any?> {
        val out = LinkedHashMap<String, Any?>(map.size)
        map.forEach { (k, v) ->
            if (k != null) {
                out[k.toString()] = deepCopyValue(v)
            }
        }
        return out
    }

    private fun deepCopyValue(value: Any?): Any? = when (value) {
        is Map<*, *> -> copyMap(value)
        is List<*> -> ArrayList(value.map { deepCopyValue(it) })
        else -> value
    }

    private fun formatYamlError(t: Throwable): String {
        return if (t is MarkedYAMLException) {
            val mark = t.problemMark
            val lineInfo = if (mark != null) " (line ${mark.line + 1}, col ${mark.column + 1})" else ""
            "YAML syntax error$lineInfo: ${t.problem ?: t.message}"
        } else {
            t.message ?: "Failed to merge YAML override"
        }
    }
}
