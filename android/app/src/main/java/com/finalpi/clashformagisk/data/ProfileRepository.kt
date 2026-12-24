package com.finalpi.clashformagisk.data

import android.content.Context
import com.finalpi.clashformagisk.R
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLDecoder
import java.util.Locale
import java.util.UUID

/**
 * Multi-subscription profile store backed by `/data/adb/clash/mihomo/profiles/`:
 * - `manifest.json`: named profile metadata, activeProfileId, parsed Subscription-Userinfo quotas.
 * - `<id>.yaml`: validated Mihomo configuration snapshot for instant atomic switching.
 *
 * Fully backwards-compatible with existing `settings.ini` (`subscription_url_mihomo`) and CLI tools.
 */
class ProfileRepository(private val context: Context) {

    companion object {
        const val CLASH_DIR = "/data/adb/clash"
        const val MIHOMO_DIR = "$CLASH_DIR/mihomo"
        const val PROFILES_DIR = "$MIHOMO_DIR/profiles"
        const val MANIFEST_PATH = "$PROFILES_DIR/manifest.json"
        const val MIHOMO_CONFIG = "$MIHOMO_DIR/config.yaml"
        const val MIHOMO_BIN = "$CLASH_DIR/bin/mihomo"
        const val CLASH_SERVICE = "$CLASH_DIR/scripts/clash.service"
        const val WEBUI_SERVICE = "$CLASH_DIR/scripts/webui.service"
    }

    private fun rootError(): String = context.getString(R.string.err_root_exec)

    data class ProfilesStoreData(
        val profiles: List<SubscriptionProfile>,
        val activeProfileId: String?
    )

    suspend fun loadProfiles(legacyUrls: List<String>): Result<ProfilesStoreData> {
        val cmd = """
            mkdir -p "$PROFILES_DIR" 2>/dev/null
            if [ -f "$MANIFEST_PATH" ]; then
              printf 'MANIFEST_B64='
              busybox base64 "$MANIFEST_PATH" | tr -d '\n'
              printf '\n'
            fi
            if [ -s "$MIHOMO_CONFIG" ] && grep -Eq '^[[:space:]]*[^#[:space:]][^:]*:' "$MIHOMO_CONFIG"; then
              printf 'HAS_ACTIVE_CONFIG=1\n'
            else
              printf 'HAS_ACTIVE_CONFIG=0\n'
            fi
            printf 'YAML_IDS='
            for f in "$PROFILES_DIR"/*.yaml; do
              [ -f "${'$'}f" ] || continue
              base="${'$'}{f##*/}"
              printf '%s,' "${'$'}{base%.yaml}"
            done
            printf '\n'
        """.trimIndent()

        val res = RootShell.exec(cmd, rootError())
        if (!res.isSuccess) {
            return Result.failure(
                IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_profiles_load_failed) })
            )
        }

        var manifestJson = ""
        var hasActiveConfig = false
        val existingYamlIds = HashSet<String>()

        res.stdout.lineSequence().forEach { line ->
            when {
                line.startsWith("MANIFEST_B64=") -> {
                    val b64 = line.removePrefix("MANIFEST_B64=").trim()
                    if (b64.isNotEmpty()) {
                        manifestJson = RootShell.decodeBase64(b64)
                    }
                }
                line.startsWith("HAS_ACTIVE_CONFIG=") -> {
                    hasActiveConfig = line.removePrefix("HAS_ACTIVE_CONFIG=").trim() == "1"
                }
                line.startsWith("YAML_IDS=") -> {
                    line.removePrefix("YAML_IDS=").split(',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .forEach { existingYamlIds.add(it) }
                }
            }
        }

        if (manifestJson.isNotBlank()) {
            val parsed = parseManifest(manifestJson, existingYamlIds)
            if (parsed.profiles.isNotEmpty()) {
                return Result.success(parsed)
            }
        }

        // First-run seamless migration from legacy settings.ini subscription_url_mihomo / config.yaml
        val migrated = mutableListOf<SubscriptionProfile>()
        var migratedActiveId: String? = null
        val now = System.currentTimeMillis()
        val realLegacyUrls = legacyUrls
            .map { it.trim() }
            .filter { url ->
                url.isNotEmpty() && !url.startsWith("http://127.0.0.1:12345/api/file/mihomo", ignoreCase = true)
            }

        if (realLegacyUrls.isNotEmpty()) {
            realLegacyUrls.forEachIndexed { idx, url ->
                val id = generateId()
                val host = extractHost(url)
                val name = host.ifBlank { context.getString(R.string.sub_item_title, idx + 1) }
                val isFirst = idx == 0
                if (isFirst) migratedActiveId = id
                migrated.add(
                    SubscriptionProfile(
                        id = id,
                        name = name,
                        url = url,
                        isLocal = false,
                        updatedAtMs = if (isFirst && hasActiveConfig) now else 0L,
                        hasLocalFile = isFirst && hasActiveConfig
                    )
                )
            }
            // Snapshot current config.yaml as the active migrated profile's cached file
            if (migratedActiveId != null && hasActiveConfig) {
                val target = "$PROFILES_DIR/$migratedActiveId.yaml"
                RootShell.exec("""cp -p "$MIHOMO_CONFIG" "$target" 2>/dev/null && chmod 0644 "$target" 2>/dev/null""")
                val count = countNodesInYaml(target)
                if (count > 0 && migrated.isNotEmpty()) {
                    migrated[0] = migrated[0].copy(nodeCount = count)
                }
            }
        } else if (hasActiveConfig) {
            val id = generateId()
            migratedActiveId = id
            val target = "$PROFILES_DIR/$id.yaml"
            RootShell.exec("""cp -p "$MIHOMO_CONFIG" "$target" 2>/dev/null && chmod 0644 "$target" 2>/dev/null""")
            val count = countNodesInYaml(target)
            migrated.add(
                SubscriptionProfile(
                    id = id,
                    name = context.getString(R.string.profile_default_local_name),
                    url = "",
                    isLocal = true,
                    updatedAtMs = now,
                    nodeCount = count,
                    hasLocalFile = true
                )
            )
        }

        if (migrated.isNotEmpty()) {
            saveManifest(migrated, migratedActiveId)
        }

        return Result.success(ProfilesStoreData(migrated, migratedActiveId))
    }

    suspend fun saveManifest(profiles: List<SubscriptionProfile>, activeProfileId: String?): Result<Unit> {
        val json = serializeManifest(profiles, activeProfileId)
        val b64 = RootShell.encodeBase64(json)
        val tmp = "$MANIFEST_PATH.tmp.$$"
        val cmd = """
            mkdir -p "$PROFILES_DIR" &&
            printf '%s' '$b64' | busybox base64 -d > "$tmp" &&
            mv "$tmp" "$MANIFEST_PATH" &&
            chmod 0644 "$MANIFEST_PATH"
        """.trimIndent()
        val res = RootShell.exec(cmd, rootError())
        return if (res.isSuccess) Result.success(Unit)
        else Result.failure(IllegalStateException(res.combinedOutput.ifBlank { context.getString(R.string.err_profiles_save_failed) }))
    }

    /**
     * Downloads a remote subscription via Root curl (supporting both http & https cleanly),
     * captures HTTP response headers for Subscription-Userinfo & Content-Disposition,
     * validates the YAML with `mihomo -t`, and atomically caches `<id>.yaml`.
     */
    suspend fun downloadAndValidateProfile(
        profile: SubscriptionProfile,
        preserveUserName: Boolean
    ): Result<SubscriptionProfile> {
        val url = profile.url.trim()
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException(context.getString(R.string.sub_url_invalid)))
        }
        val safeId = sanitizeId(profile.id)
        val urlB64 = RootShell.encodeBase64(url)
        val destYaml = "$PROFILES_DIR/$safeId.yaml"

        val cmd = """
            mkdir -p "$PROFILES_DIR" || exit 1
            URL=$(printf '%s' '$urlB64' | busybox base64 -d)
            TMP_YAML="$PROFILES_DIR/${safeId}.download.${'$'}${'$'}.yaml"
            TMP_HDR="$PROFILES_DIR/${safeId}.headers.${'$'}${'$'}.txt"
            TMP_VAL="$PROFILES_DIR/${safeId}.val.${'$'}${'$'}.log"
            trap 'rm -f "${'$'}TMP_YAML" "${'$'}TMP_HDR" "${'$'}TMP_VAL"' EXIT

            CURL_BIN=$(command -v curl 2>/dev/null)
            [ -x "${'$'}CURL_BIN" ] || CURL_BIN="$CLASH_DIR/bin/curl"
            if [ -x "${'$'}CURL_BIN" ]; then
              "${'$'}CURL_BIN" --fail --silent --show-error --location --insecure \
                --connect-timeout 12 --max-time 45 \
                --user-agent "ClashMeta/1.19 clash_for_root" \
                -D "${'$'}TMP_HDR" \
                --output "${'$'}TMP_YAML" \
                "${'$'}URL" 2>&1 || {
                  echo "ERR_STAGE=DOWNLOAD"
                  exit 10
                }
            else
              busybox wget --no-check-certificate -U "ClashMeta/1.19 clash_for_root" -O "${'$'}TMP_YAML" "${'$'}URL" 2>&1 || {
                echo "ERR_STAGE=DOWNLOAD"
                exit 10
              }
            fi

            if [ ! -s "${'$'}TMP_YAML" ]; then
              echo "ERR_STAGE=EMPTY"
              exit 11
            fi
            busybox sed -i 's/\r$//' "${'$'}TMP_YAML" 2>/dev/null || sed -i 's/\r$//' "${'$'}TMP_YAML"

            if [ -x "$MIHOMO_BIN" ]; then
              if ! "$MIHOMO_BIN" -t -d "$MIHOMO_DIR" -f "${'$'}TMP_YAML" > "${'$'}TMP_VAL" 2>&1; then
                echo "ERR_STAGE=VALIDATE"
                tail -n 6 "${'$'}TMP_VAL"
                exit 12
              fi
            fi

            mv "${'$'}TMP_YAML" "$destYaml" || exit 13
            chmod 0644 "$destYaml" 2>/dev/null || true

            NODE_COUNT=$(busybox awk '
              /^proxies:[[:space:]]*$/ { in_p = 1; next }
              in_p && /^[^[:space:]#]/ { in_p = 0 }
              in_p && /^[[:space:]]*-[[:space:]]+/ { c++ }
              END { printf "%d", c + 0 }
            ' "$destYaml" 2>/dev/null)

            printf 'NODE_COUNT=%s\n' "${'$'}{NODE_COUNT:-0}"
            if [ -f "${'$'}TMP_HDR" ]; then
              printf 'HEADERS_B64='
              busybox base64 "${'$'}TMP_HDR" | tr -d '\n'
              printf '\n'
            fi
        """.trimIndent()

        // Network download (up to 45s) -> isolated su so fast UI root reads stay instant
        val res = RootShell.execIsolated(cmd, rootError())
        if (!res.isSuccess) {
            val combined = res.combinedOutput
            val friendly = when {
                combined.contains("ERR_STAGE=VALIDATE") -> {
                    val detail = combined.substringAfter("ERR_STAGE=VALIDATE").trim().lines().lastOrNull().orEmpty()
                    if (detail.isNotBlank()) context.getString(R.string.profile_err_validate_detail, detail)
                    else context.getString(R.string.profile_err_validate)
                }
                combined.contains("ERR_STAGE=EMPTY") -> context.getString(R.string.profile_err_empty)
                combined.contains("ERR_STAGE=DOWNLOAD") -> context.getString(R.string.profile_err_download)
                else -> combined.lines().lastOrNull { it.isNotBlank() } ?: context.getString(R.string.profile_err_download)
            }
            return Result.failure(IllegalStateException(friendly))
        }

        var nodeCount = profile.nodeCount
        var headersText = ""
        res.stdout.lineSequence().forEach { line ->
            when {
                line.startsWith("NODE_COUNT=") -> {
                    nodeCount = line.removePrefix("NODE_COUNT=").trim().toIntOrNull() ?: nodeCount
                }
                line.startsWith("HEADERS_B64=") -> {
                    val b64 = line.removePrefix("HEADERS_B64=").trim()
                    if (b64.isNotEmpty()) headersText = RootShell.decodeBase64(b64)
                }
            }
        }

        val headers = parseFinalHeaders(headersText)
        val usage = parseSubscriptionUserinfo(headers["subscription-userinfo"]) ?: profile.usage
        val headerName = parseDispositionFileName(headers["content-disposition"])
        val webPageUrl = headers["profile-web-page-url"]?.trim().orEmpty().ifBlank { profile.webPageUrl }
        val updateInterval = headers["profile-update-interval"]?.trim()?.toIntOrNull() ?: profile.updateIntervalHours

        val resolvedName = when {
            preserveUserName && profile.name.isNotBlank() -> profile.name
            !headerName.isNullOrBlank() -> headerName
            profile.name.isNotBlank() -> profile.name
            else -> extractHost(url).ifBlank { profile.id }
        }

        return Result.success(
            profile.copy(
                name = resolvedName,
                updatedAtMs = System.currentTimeMillis(),
                usage = usage,
                webPageUrl = webPageUrl,
                updateIntervalHours = updateInterval,
                nodeCount = nodeCount,
                hasLocalFile = true
            )
        )
    }

    /**
     * Atomically installs `<id>.yaml` (merged with [overrideData] when enabled) into
     * `/data/adb/clash/mihomo/config.yaml`, clears `cache.db` if `fake-ip-range` changed,
     * validates with `mihomo -t`, restarts Mihomo safely with rollback on failure,
     * and syncs `subscription_url_mihomo` in `settings.ini` for CLI parity.
     * The untouched raw subscription snapshot `<id>.yaml` is never mutated.
     */
    suspend fun activateProfile(
        profile: SubscriptionProfile,
        mihomoRunning: Boolean,
        overrideData: OverrideStoreData = OverrideStoreData()
    ): Result<Unit> {
        val safeId = sanitizeId(profile.id)
        val srcYaml = "$PROFILES_DIR/$safeId.yaml"

        val shouldMerge = overrideData.config.enabled &&
            (overrideData.config.activeFieldCount > 0 || overrideData.hasCustomYaml)

        val installResult = if (shouldMerge) {
            val baseText = readProfileYaml(profile.id).getOrElse {
                return Result.failure(it)
            }
            val merged = YamlOverrideEngine.merge(baseText, overrideData.config, overrideData.rawYaml)
                .getOrElse { return Result.failure(it) }
            installYamlContentAtomically(merged, mihomoRunning)
        } else {
            installYamlFileAtomically(srcYaml, mihomoRunning)
        }

        if (installResult.isFailure) return installResult

        // Sync active subscription URL into settings.ini so CLI tools stay aligned
        if (!profile.isLocal && profile.url.isNotBlank()) {
            val arg = RootShell.encodeBase64(profile.url)
            RootShell.exec("$WEBUI_SERVICE set-subscriptions $arg")
        }

        return Result.success(Unit)
    }

    /**
     * Re-applies [overrideData] onto the active profile snapshot (or a preserved local base snapshot)
     * and atomically updates `/data/adb/clash/mihomo/config.yaml`.
     */
    suspend fun reapplyOverride(
        activeProfile: SubscriptionProfile?,
        mihomoRunning: Boolean,
        overrideData: OverrideStoreData
    ): Result<Unit> {
        if (activeProfile != null && activeProfile.hasLocalFile) {
            return activateProfile(activeProfile, mihomoRunning, overrideData)
        }
        val baseSnapshot = "$PROFILES_DIR/local_base.yaml"
        val ensureRes = RootShell.exec(
            """
            mkdir -p "$PROFILES_DIR"
            if [ ! -s "$baseSnapshot" ] && [ -s "$MIHOMO_CONFIG" ]; then
              cp -p "$MIHOMO_CONFIG" "$baseSnapshot" && chmod 0644 "$baseSnapshot"
            fi
            [ -s "$baseSnapshot" ]
            """.trimIndent(),
            rootError()
        )
        if (!ensureRes.isSuccess) {
            return Result.failure(IllegalStateException(context.getString(R.string.err_read_config_failed)))
        }
        val shouldMerge = overrideData.config.enabled &&
            (overrideData.config.activeFieldCount > 0 || overrideData.hasCustomYaml)
        return if (shouldMerge) {
            val rawBase = RootShell.exec("""cat "$baseSnapshot"""", rootError())
            if (!rawBase.isSuccess) return Result.failure(IllegalStateException(context.getString(R.string.err_read_config_failed)))
            val merged = YamlOverrideEngine.merge(rawBase.stdout, overrideData.config, overrideData.rawYaml)
                .getOrElse { return Result.failure(it) }
            installYamlContentAtomically(merged, mihomoRunning)
        } else {
            installYamlFileAtomically(baseSnapshot, mihomoRunning)
        }
    }

    /**
     * Computes a non-destructive preview of the final merged YAML for the active profile.
     */
    suspend fun previewMergedYaml(
        activeProfileId: String?,
        overrideData: OverrideStoreData
    ): Result<String> {
        val baseText = if (!activeProfileId.isNullOrBlank()) {
            readProfileYaml(activeProfileId).getOrElse {
                val fallback = RootShell.exec("""if [ -s "$MIHOMO_CONFIG" ]; then cat "$MIHOMO_CONFIG"; else exit 1; fi""", rootError())
                if (fallback.isSuccess) fallback.stdout else return Result.failure(it)
            }
        } else {
            val baseSnapshot = "$PROFILES_DIR/local_base.yaml"
            val res = RootShell.exec(
                """if [ -s "$baseSnapshot" ]; then cat "$baseSnapshot"; elif [ -s "$MIHOMO_CONFIG" ]; then cat "$MIHOMO_CONFIG"; else exit 1; fi""",
                rootError()
            )
            if (res.isSuccess) res.stdout else return Result.failure(IllegalStateException(context.getString(R.string.err_read_config_failed)))
        }
        return YamlOverrideEngine.merge(baseText, overrideData.config, overrideData.rawYaml)
    }

    private suspend fun installYamlContentAtomically(yamlContent: String, mihomoRunning: Boolean): Result<Unit> {
        val b64 = RootShell.encodeBase64(yamlContent)
        val tmpPath = "$PROFILES_DIR/.override_candidate.${System.currentTimeMillis()}.yaml"
        val writeRes = RootShell.exec(
            """
            mkdir -p "$PROFILES_DIR" &&
            printf '%s' '$b64' | busybox base64 -d > "$tmpPath" &&
            chmod 0644 "$tmpPath"
            """.trimIndent(),
            rootError()
        )
        if (!writeRes.isSuccess) {
            return Result.failure(IllegalStateException(writeRes.combinedOutput.ifBlank { context.getString(R.string.profile_err_activate) }))
        }
        return try {
            installYamlFileAtomically(tmpPath, mihomoRunning)
        } finally {
            RootShell.exec("""rm -f "$tmpPath" 2>/dev/null""")
        }
    }

    private suspend fun installYamlFileAtomically(srcYaml: String, mihomoRunning: Boolean): Result<Unit> {
        val restartFlag = if (mihomoRunning) "1" else "0"
        val cmd = """
            if [ ! -s "$srcYaml" ]; then
              echo "ERR_STAGE=MISSING_FILE"
              exit 20
            fi
            if [ -x "$MIHOMO_BIN" ]; then
              TMP_VAL="$PROFILES_DIR/.val.${'$'}${'$'}.log"
              if ! "$MIHOMO_BIN" -t -d "$MIHOMO_DIR" -f "$srcYaml" > "${'$'}TMP_VAL" 2>&1; then
                echo "ERR_STAGE=VALIDATE"
                tail -n 6 "${'$'}TMP_VAL"
                rm -f "${'$'}TMP_VAL"
                exit 21
              fi
              rm -f "${'$'}TMP_VAL"
            fi

            OLD_FAKE_IP=""
            NEW_FAKE_IP=""
            if [ -f "$MIHOMO_CONFIG" ]; then
              OLD_FAKE_IP=$(busybox awk '!/^ *#/ && /fake-ip-range:/ { print $2; exit }' "$MIHOMO_CONFIG" 2>/dev/null)
              cp -p "$MIHOMO_CONFIG" "${MIHOMO_CONFIG}.profile-bak" || exit 22
            fi
            NEW_FAKE_IP=$(busybox awk '!/^ *#/ && /fake-ip-range:/ { print $2; exit }' "$srcYaml" 2>/dev/null)

            cp -p "$srcYaml" "${MIHOMO_CONFIG}.swap.${'$'}${'$'}" && mv "${MIHOMO_CONFIG}.swap.${'$'}${'$'}" "$MIHOMO_CONFIG" || exit 23
            chmod 0644 "$MIHOMO_CONFIG" 2>/dev/null || true

            if [ -n "${'$'}OLD_FAKE_IP" ] && [ -n "${'$'}NEW_FAKE_IP" ] && [ "${'$'}OLD_FAKE_IP" != "${'$'}NEW_FAKE_IP" ]; then
              rm -f "$MIHOMO_DIR/cache.db"
            fi

            if [ "$restartFlag" = "1" ]; then
              if ! "$CLASH_SERVICE" restart >/dev/null 2>&1 || [ -z "$(busybox pidof mihomo 2>/dev/null)" ]; then
                if [ -f "${MIHOMO_CONFIG}.profile-bak" ]; then
                  cp -p "${MIHOMO_CONFIG}.profile-bak" "$MIHOMO_CONFIG"
                  "$CLASH_SERVICE" restart >/dev/null 2>&1 || true
                fi
                echo "ERR_STAGE=RESTART"
                exit 24
              fi
            fi
        """.trimIndent()

        val res = RootShell.execIsolated(cmd, rootError())
        if (!res.isSuccess) {
            val combined = res.combinedOutput
            val msg = when {
                combined.contains("ERR_STAGE=VALIDATE") -> {
                    val detail = combined.substringAfter("ERR_STAGE=VALIDATE").trim().lines().lastOrNull().orEmpty()
                    if (detail.isNotBlank()) context.getString(R.string.profile_err_validate_detail, detail)
                    else context.getString(R.string.profile_err_validate)
                }
                combined.contains("ERR_STAGE=RESTART") -> context.getString(R.string.profile_err_restart_rollback)
                else -> combined.ifBlank { context.getString(R.string.profile_err_activate) }
            }
            return Result.failure(IllegalStateException(msg))
        }
        return Result.success(Unit)
    }

    suspend fun readProfileYaml(profileId: String): Result<String> {
        val safeId = sanitizeId(profileId)
        val path = "$PROFILES_DIR/$safeId.yaml"
        val res = RootShell.exec(
            """if [ -f "$path" ]; then cat "$path"; else exit 1; fi""",
            rootError()
        )
        return if (res.isSuccess) Result.success(res.stdout)
        else Result.failure(IllegalStateException(context.getString(R.string.err_read_config_failed)))
    }

    suspend fun deleteProfileFile(profileId: String) {
        val safeId = sanitizeId(profileId)
        RootShell.exec("""rm -f "$PROFILES_DIR/$safeId.yaml" 2>/dev/null""")
    }

    private suspend fun countNodesInYaml(path: String): Int {
        val res = RootShell.exec(
            """busybox awk '/^proxies:[[:space:]]*$/ { in_p = 1; next } in_p && /^[^[:space:]#]/ { in_p = 0 } in_p && /^[[:space:]]*-[[:space:]]+/ { c++ } END { printf "%d", c + 0 }' "$path" 2>/dev/null"""
        )
        return res.stdout.trim().toIntOrNull() ?: 0
    }

    private fun parseManifest(raw: String, existingYamlIds: Set<String>): ProfilesStoreData {
        return runCatching {
            val root = JSONObject(raw)
            val activeId = root.optString("activeProfileId", "").ifBlank { null }
            val arr = root.optJSONArray("profiles") ?: JSONArray()
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    if (id.isEmpty()) continue
                    val usageObj = obj.optJSONObject("usage")
                    val usage = if (usageObj != null) {
                        SubscriptionUsage(
                            upload = usageObj.optLong("upload", 0L),
                            download = usageObj.optLong("download", 0L),
                            total = usageObj.optLong("total", 0L),
                            expireEpochSec = usageObj.optLong("expireEpochSec", 0L)
                        )
                    } else null
                    add(
                        SubscriptionProfile(
                            id = id,
                            name = obj.optString("name", ""),
                            url = obj.optString("url", ""),
                            isLocal = obj.optBoolean("isLocal", false),
                            updatedAtMs = obj.optLong("updatedAtMs", 0L),
                            usage = usage,
                            webPageUrl = obj.optString("webPageUrl", ""),
                            updateIntervalHours = obj.optInt("updateIntervalHours", 0),
                            nodeCount = obj.optInt("nodeCount", 0),
                            hasLocalFile = id in existingYamlIds
                        )
                    )
                }
            }
            val validActive = if (activeId != null && list.any { it.id == activeId }) activeId else list.firstOrNull()?.id
            ProfilesStoreData(list, validActive)
        }.getOrDefault(ProfilesStoreData(emptyList(), null))
    }

    private fun serializeManifest(profiles: List<SubscriptionProfile>, activeProfileId: String?): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("activeProfileId", activeProfileId ?: "")
        val arr = JSONArray()
        profiles.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("url", p.url)
            obj.put("isLocal", p.isLocal)
            obj.put("updatedAtMs", p.updatedAtMs)
            obj.put("webPageUrl", p.webPageUrl)
            obj.put("updateIntervalHours", p.updateIntervalHours)
            obj.put("nodeCount", p.nodeCount)
            p.usage?.let { u ->
                obj.put(
                    "usage",
                    JSONObject().apply {
                        put("upload", u.upload)
                        put("download", u.download)
                        put("total", u.total)
                        put("expireEpochSec", u.expireEpochSec)
                    }
                )
            }
            arr.put(obj)
        }
        root.put("profiles", arr)
        return root.toString(2)
    }

    /**
     * Parses the final HTTP response block from `curl -D` (which may contain multiple redirect blocks).
     * Duplicate / mixed-case headers are normalized cleanly.
     */
    private fun parseFinalHeaders(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        val blocks = raw.replace("\r\n", "\n").split("\n\n").filter { it.isNotBlank() }
        val result = LinkedHashMap<String, String>()
        // Scan all blocks in order so later redirect hops override earlier ones while preserving headers set on final hop
        blocks.forEach { block ->
            val lines = block.lines()
            if (lines.firstOrNull()?.startsWith("HTTP/", ignoreCase = true) == true) {
                lines.drop(1).forEach { line ->
                    val colon = line.indexOf(':')
                    if (colon > 0) {
                        val key = line.substring(0, colon).trim().lowercase(Locale.US)
                        val value = line.substring(colon + 1).trim()
                        if (value.isNotEmpty()) {
                            result[key] = value
                        }
                    }
                }
            }
        }
        return result
    }

    /**
     * Robust `Subscription-Userinfo` parser (handles missing spaces after `;`, case-insensitivity,
     * and floating-point byte counts like `upload=21679083060.1`).
     */
    private fun parseSubscriptionUserinfo(raw: String?): SubscriptionUsage? {
        if (raw.isNullOrBlank()) return null
        val map = HashMap<String, Long>()
        raw.split(';').forEach { part ->
            val eq = part.indexOf('=')
            if (eq <= 0) return@forEach
            val k = part.substring(0, eq).trim().lowercase(Locale.US)
            val vStr = part.substring(eq + 1).trim()
            val parsed = vStr.toLongOrNull()
                ?: vStr.toDoubleOrNull()?.takeIf { it.isFinite() }?.toLong()
            if (parsed != null) {
                map[k] = parsed.coerceAtLeast(0L)
            }
        }
        val upload = map["upload"] ?: 0L
        val download = map["download"] ?: 0L
        val total = map["total"] ?: 0L
        val expire = map["expire"] ?: 0L
        return if (total > 0L || expire > 0L || upload > 0L || download > 0L) {
            SubscriptionUsage(upload = upload, download = download, total = total, expireEpochSec = expire)
        } else null
    }

    /**
     * Extracts human-readable subscription title from HTTP `Content-Disposition`
     * (supporting RFC 5987 `filename*=UTF-8''...` and standard `filename="..."`).
     */
    private fun parseDispositionFileName(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val utf8Regex = Regex("""filename\*\s*=\s*(?:UTF-8|utf-8)''([^;\r\n]+)""")
        val utf8Match = utf8Regex.find(raw)?.groupValues?.getOrNull(1)?.trim()
        val decoded = if (!utf8Match.isNullOrBlank()) {
            runCatching { URLDecoder.decode(utf8Match, "UTF-8") }.getOrDefault(utf8Match)
        } else {
            val stdRegex = Regex("""filename\s*=\s*"?([^";\r\n]+)"?""")
            val stdMatch = stdRegex.find(raw)?.groupValues?.getOrNull(1)?.trim()
            stdMatch?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
        }
        return decoded
            ?.trim()
            ?.removeSuffix(".yaml")
            ?.removeSuffix(".yml")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    private fun extractHost(url: String): String {
        return runCatching { URI(url).host.orEmpty() }.getOrDefault("")
    }

    private fun sanitizeId(id: String): String = id.replace(Regex("[^a-zA-Z0-9_-]"), "")

    fun generateId(): String = "p_" + UUID.randomUUID().toString().replace("-", "").take(12)
}
