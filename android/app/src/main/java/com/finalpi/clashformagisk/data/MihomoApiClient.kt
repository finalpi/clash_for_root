package com.finalpi.clashformagisk.data

import android.content.Context
import com.finalpi.clashformagisk.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

class MihomoApiClient(private val context: Context) {

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val apiClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    private val streamClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS)
        .build()

    private val latencyClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private fun Request.Builder.withAuth(config: ControllerConfig): Request.Builder {
        if (config.secret.isNotBlank()) {
            header("Authorization", "Bearer ${config.secret}")
        }
        return this
    }

    suspend fun getOutboundMode(config: ControllerConfig): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${config.baseUrl}/configs")
            .withAuth(config)
            .get()
            .build()
        apiClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            val body = response.body?.string().orEmpty()
            JSONObject(body).optString("mode", "rule").lowercase()
        }
    }

    suspend fun setOutboundMode(config: ControllerConfig, mode: String): Boolean = withContext(Dispatchers.IO) {
        val payload = JSONObject().put("mode", mode).toString()
        val request = Request.Builder()
            .url("${config.baseUrl}/configs")
            .withAuth(config)
            .patch(payload.toRequestBody(jsonMediaType))
            .build()
        apiClient.newCall(request).execute().use { it.isSuccessful }
    }

    suspend fun getProxyOverview(config: ControllerConfig): ProxyOverview = withContext(Dispatchers.IO) {
        val mode = runCatching { getOutboundMode(config) }.getOrDefault("rule")
        val request = Request.Builder()
            .url("${config.baseUrl}/proxies")
            .withAuth(config)
            .get()
            .build()

        apiClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error(context.getString(R.string.err_api_unreachable, response.code))
            val root = JSONObject(response.body?.string().orEmpty())
            val proxiesObj = root.optJSONObject("proxies") ?: JSONObject()

            val nodeMap = LinkedHashMap<String, ProxyNode>()
            val groupMap = LinkedHashMap<String, ProxyGroup>()
            val groupTypes = setOf("Selector", "URLTest", "Fallback", "LoadBalance", "Relay")

            val keys = proxiesObj.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                val item = proxiesObj.optJSONObject(name) ?: continue
                val type = item.optString("type", "Unknown")
                val history = item.optJSONArray("history")
                var latestDelay: Int? = null
                if (history != null && history.length() > 0) {
                    val last = history.optJSONObject(history.length() - 1)
                    val d = last?.optInt("delay", 0) ?: 0
                    if (d > 0) latestDelay = d
                }
                val isGroup = type in groupTypes || item.has("all")
                nodeMap[name] = ProxyNode(
                    name = name,
                    type = type,
                    delayMs = latestDelay,
                    isGroup = isGroup
                )

                if (item.has("all")) {
                    val allArray = item.optJSONArray("all")
                    val allList = mutableListOf<String>()
                    if (allArray != null) {
                        for (i in 0 until allArray.length()) {
                            val member = allArray.optString(i)
                            if (member.isNotEmpty()) allList.add(member)
                        }
                    }
                    groupMap[name] = ProxyGroup(
                        name = name,
                        type = type,
                        now = item.optString("now", ""),
                        all = allList
                    )
                }
            }

            // Order proxy groups using GLOBAL's member order (matches Zashboard / FlClash)
            val orderedGroups = mutableListOf<ProxyGroup>()
            val seen = HashSet<String>()
            val globalGroup = groupMap["GLOBAL"]
            if (mode == "global" && globalGroup != null) {
                orderedGroups.add(globalGroup)
                seen.add("GLOBAL")
            }
            globalGroup?.all?.forEach { memberName ->
                val group = groupMap[memberName]
                if (group != null && memberName != "GLOBAL" && seen.add(memberName)) {
                    orderedGroups.add(group)
                }
            }
            groupMap.values.forEach { group ->
                if (group.name != "GLOBAL" && seen.add(group.name)) {
                    orderedGroups.add(group)
                }
            }
            if (mode != "global" && globalGroup != null && seen.add("GLOBAL")) {
                orderedGroups.add(globalGroup)
            }

            ProxyOverview(
                outboundMode = mode,
                groups = orderedGroups,
                nodes = nodeMap
            )
        }
    }

    suspend fun selectProxy(
        config: ControllerConfig,
        groupName: String,
        nodeName: String
    ): Boolean = withContext(Dispatchers.IO) {
        val base = config.baseUrl.toHttpUrlOrNull() ?: return@withContext false
        val url = base.newBuilder()
            .addPathSegment("proxies")
            .addPathSegment(groupName)
            .build()
        val payload = JSONObject().put("name", nodeName).toString()
        val request = Request.Builder()
            .url(url)
            .withAuth(config)
            .put(payload.toRequestBody(jsonMediaType))
            .build()
        apiClient.newCall(request).execute().use { it.isSuccessful }
    }

    suspend fun testGroupDelay(
        config: ControllerConfig,
        groupName: String,
        testUrl: String = "https://www.gstatic.com/generate_204",
        timeoutMs: Int = 5000
    ): Map<String, Int> = withContext(Dispatchers.IO) {
        val base = config.baseUrl.toHttpUrlOrNull() ?: return@withContext emptyMap()
        val url = base.newBuilder()
            .addPathSegment("group")
            .addPathSegment(groupName)
            .addPathSegment("delay")
            .addQueryParameter("url", testUrl)
            .addQueryParameter("timeout", timeoutMs.toString())
            .build()
        val request = Request.Builder()
            .url(url)
            .withAuth(config)
            .get()
            .build()
        apiClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext emptyMap()
            val obj = JSONObject(response.body?.string().orEmpty())
            val map = LinkedHashMap<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = obj.optInt(key, -1)
            }
            map
        }
    }

    suspend fun testNodeDelay(
        config: ControllerConfig,
        nodeName: String,
        testUrl: String = "https://www.gstatic.com/generate_204",
        timeoutMs: Int = 5000
    ): Int = withContext(Dispatchers.IO) {
        val base = config.baseUrl.toHttpUrlOrNull() ?: return@withContext -1
        val url = base.newBuilder()
            .addPathSegment("proxies")
            .addPathSegment(nodeName)
            .addPathSegment("delay")
            .addQueryParameter("url", testUrl)
            .addQueryParameter("timeout", timeoutMs.toString())
            .build()
        val request = Request.Builder()
            .url(url)
            .withAuth(config)
            .get()
            .build()
        try {
            apiClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext -1
                JSONObject(response.body?.string().orEmpty()).optInt("delay", -1)
            }
        } catch (_: Exception) {
            -1
        }
    }

    suspend fun getConnectionsTotals(config: ControllerConfig): Triple<Long, Long, Int>? = withContext(Dispatchers.IO) {
        val snap = getConnectionsSnapshot(config) ?: return@withContext null
        Triple(snap.downloadTotal, snap.uploadTotal, snap.connections.size)
    }

    suspend fun getConnectionsSnapshot(config: ControllerConfig): ConnectionsSnapshot? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${config.baseUrl}/connections")
            .withAuth(config)
            .get()
            .build()
        try {
            apiClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val obj = JSONObject(response.body?.string().orEmpty())
                val downTotal = obj.optLong("downloadTotal", 0L)
                val upTotal = obj.optLong("uploadTotal", 0L)
                val arr = obj.optJSONArray("connections")
                val list = ArrayList<ConnectionItem>(arr?.length() ?: 0)
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val c = arr.optJSONObject(i) ?: continue
                        val meta = c.optJSONObject("metadata") ?: JSONObject()
                        val chainsArr = c.optJSONArray("chains")
                        val rawChains = ArrayList<String>(chainsArr?.length() ?: 0)
                        if (chainsArr != null) {
                            for (j in 0 until chainsArr.length()) {
                                val ch = chainsArr.optString(j)
                                if (ch.isNotBlank()) rawChains.add(ch)
                            }
                        }
                        // Mihomo returns chains leaf-first; reverse for intuitive group -> leaf display
                        val orderedChains = rawChains.asReversed()
                        val startIso = c.optString("start", "")
                        val host = meta.optString("host", "").ifBlank { meta.optString("sniffHost", "") }
                        val process = meta.optString("process", "").ifBlank {
                            meta.optString("processPath", "").substringAfterLast('/')
                        }
                        list.add(
                            ConnectionItem(
                                id = c.optString("id", ""),
                                host = host,
                                destinationIp = meta.optString("destinationIP", ""),
                                destinationPort = meta.optString("destinationPort", ""),
                                sourceIp = meta.optString("sourceIP", ""),
                                sourcePort = meta.optString("sourcePort", ""),
                                network = meta.optString("network", "tcp").uppercase(),
                                inboundType = meta.optString("type", ""),
                                process = process,
                                rule = c.optString("rule", ""),
                                rulePayload = c.optString("rulePayload", ""),
                                chains = orderedChains,
                                uploadBytes = c.optLong("upload", 0L),
                                downloadBytes = c.optLong("download", 0L),
                                startIso = startIso,
                                startEpochMs = parseIsoTimestampMs(startIso),
                                active = true
                            )
                        )
                    }
                }
                ConnectionsSnapshot(
                    downloadTotal = downTotal,
                    uploadTotal = upTotal,
                    connections = list
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun closeConnection(config: ControllerConfig, connectionId: String): Boolean = withContext(Dispatchers.IO) {
        val base = config.baseUrl.toHttpUrlOrNull() ?: return@withContext false
        val url = base.newBuilder()
            .addPathSegment("connections")
            .addPathSegment(connectionId)
            .build()
        val request = Request.Builder()
            .url(url)
            .withAuth(config)
            .delete()
            .build()
        runCatching { apiClient.newCall(request).execute().use { it.isSuccessful } }.getOrDefault(false)
    }

    suspend fun closeAllConnections(config: ControllerConfig): Boolean = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${config.baseUrl}/connections")
            .withAuth(config)
            .delete()
            .build()
        runCatching { apiClient.newCall(request).execute().use { it.isSuccessful } }.getOrDefault(false)
    }

    private fun parseIsoTimestampMs(iso: String): Long {
        if (iso.isBlank()) return System.currentTimeMillis()
        return runCatching { java.time.Instant.parse(iso).toEpochMilli() }
            .recoverCatching { java.time.OffsetDateTime.parse(iso).toInstant().toEpochMilli() }
            .getOrDefault(System.currentTimeMillis())
    }

    suspend fun streamTraffic(
        config: ControllerConfig,
        onSample: (downBytesPerSec: Long, upBytesPerSec: Long) -> Unit
    ) = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${config.baseUrl}/traffic")
            .withAuth(config)
            .get()
            .build()
        val call = streamClient.newCall(request)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) return@withContext
                val body = response.body ?: return@withContext
                BufferedReader(InputStreamReader(body.byteStream(), StandardCharsets.UTF_8)).use { reader ->
                    while (currentCoroutineContext().isActive) {
                        val line = reader.readLine() ?: break
                        if (line.isBlank()) continue
                        runCatching {
                            val obj = JSONObject(line)
                            val up = obj.optLong("up", 0L).coerceAtLeast(0L)
                            val down = obj.optLong("down", 0L).coerceAtLeast(0L)
                            onSample(down, up)
                        }
                    }
                }
            }
        } finally {
            call.cancel()
        }
    }

    suspend fun probeSiteLatency(url: String): Int? = withContext(Dispatchers.IO) {
        val startNs = System.nanoTime()
        val request = Request.Builder()
            .url(url)
            .head()
            .header("User-Agent", "clash_for_magisk")
            .build()
        try {
            latencyClient.newCall(request).execute().use { response ->
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
                if (response.code in 200..499) elapsedMs else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
