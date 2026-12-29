package com.finalpi.clashformagisk.data

import android.content.Context
import com.finalpi.clashformagisk.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.EventListener
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.net.InetSocketAddress
import java.net.Proxy
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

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
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private val latencyClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(4, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .retryOnConnectionFailure(false)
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
                parseConnectionsJson(response.body?.string().orEmpty())
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Streams live `/connections` snapshots over a single persistent Mihomo WebSocket
     * (`ws://host:port/connections?interval=<ms>`), eliminating periodic HTTP polling overhead
     * and closing the socket in <1ms on coroutine cancellation.
     *
     * @return true if the socket opened and received data before closing, false on handshake/connect failure.
     */
    suspend fun streamConnectionsWebSocket(
        config: ControllerConfig,
        intervalMs: Int = 1000,
        onSnapshot: (ConnectionsSnapshot) -> Unit
    ): Boolean = suspendCancellableCoroutine { cont ->
        val urlBuilder = StringBuilder("ws://${config.host}:${config.port}/connections?interval=${intervalMs.coerceAtLeast(500)}")
        if (config.secret.isNotBlank()) {
            urlBuilder.append("&token=").append(java.net.URLEncoder.encode(config.secret, "UTF-8"))
        }
        val request = Request.Builder()
            .url(urlBuilder.toString())
            .withAuth(config)
            .build()

        var opened = false
        val ws = streamClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    opened = true
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    parseConnectionsJson(text)?.let(onSnapshot)
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(1000, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    if (cont.isActive) cont.resume(opened)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    if (cont.isActive) cont.resume(false)
                }
            }
        )
        cont.invokeOnCancellation {
            ws.close(1000, "cancelled")
            ws.cancel()
        }
    }

    /**
     * Streams live `/traffic` samples over Mihomo WebSocket (`ws://host:port/traffic`)
     * with zero blocked IO threads and <1ms cancellation on background/tab switch.
     */
    suspend fun streamTrafficWebSocket(
        config: ControllerConfig,
        onSample: (downBytesPerSec: Long, upBytesPerSec: Long) -> Unit
    ): Boolean = suspendCancellableCoroutine { cont ->
        val urlBuilder = StringBuilder("ws://${config.host}:${config.port}/traffic")
        if (config.secret.isNotBlank()) {
            urlBuilder.append("?token=").append(java.net.URLEncoder.encode(config.secret, "UTF-8"))
        }
        val request = Request.Builder()
            .url(urlBuilder.toString())
            .withAuth(config)
            .build()

        var opened = false
        val ws = streamClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    opened = true
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    if (text.isBlank()) return
                    runCatching {
                        val obj = JSONObject(text)
                        val up = obj.optLong("up", 0L).coerceAtLeast(0L)
                        val down = obj.optLong("down", 0L).coerceAtLeast(0L)
                        onSample(down, up)
                    }
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(1000, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    if (cont.isActive) cont.resume(opened)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    if (cont.isActive) cont.resume(false)
                }
            }
        )
        cont.invokeOnCancellation {
            ws.close(1000, "cancelled")
            ws.cancel()
        }
    }

    private fun parseConnectionsJson(raw: String): ConnectionsSnapshot? {
        if (raw.isBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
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
        }.getOrNull()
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
        val cancelHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { call.cancel() }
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
            cancelHandle?.dispose()
            call.cancel()
        }
    }

    /**
     * Unified-Delay 1-RTT connectivity probe (aligned with Mihomo `unified-delay` & FlClash/Shadowrocket):
     * 1. Opens a fresh connection on an isolated single-slot pool (eliminating stale-socket skew)
     *    to warm up DNS, TCP, TUN/proxy handshake, and optional TLS.
     * 2. Sends a lightweight `HEAD` over that newly warmed socket and measures strictly
     *    `EventListener.responseHeadersStart - requestHeadersStart` (pure 1-RTT HTTP round-trip,
     *    zero local SSL/Conscrypt cold-init or handshake inflation).
     * 3. Falls back cleanly to Request #1's pure HTTP TTFB if the server closes the connection early.
     */
    suspend fun probeSiteLatency(url: String): Int? = withContext(Dispatchers.IO) {
        val ephemeralPool = ConnectionPool(1, 5, TimeUnit.SECONDS)
        try {
            val warmupTracker = HttpRttEventListener()
            val probeClient = latencyClient.newBuilder()
                .connectionPool(ephemeralPool)
                .eventListener(warmupTracker)
                .build()

            val warmupReq = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "clash_for_root")
                .header("Connection", "keep-alive")
                .build()

            val warmupOk = try {
                probeClient.newCall(warmupReq).execute().use { response ->
                    response.code in 200..499
                }
            } catch (_: Exception) {
                false
            }
            if (!warmupOk) return@withContext null

            val rttTracker = HttpRttEventListener()
            val measureClient = probeClient.newBuilder()
                .eventListener(rttTracker)
                .build()

            val measureReq = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "clash_for_root")
                .header("Connection", "close")
                .build()

            val measuredMs = try {
                measureClient.newCall(measureReq).execute().use { response ->
                    if (response.code in 200..499 && !rttTracker.openedNewConnection) {
                        rttTracker.httpRttMs()
                    } else {
                        null
                    }
                }
            } catch (_: Exception) {
                null
            }

            measuredMs ?: warmupTracker.httpRttMs()
        } finally {
            ephemeralPool.evictAll()
        }
    }

    private class HttpRttEventListener : EventListener() {
        @Volatile var openedNewConnection: Boolean = false
        @Volatile private var reqStartNs: Long = 0L
        @Volatile private var respStartNs: Long = 0L
        @Volatile private var callStartNs: Long = 0L

        override fun callStart(call: Call) {
            callStartNs = System.nanoTime()
        }

        override fun connectStart(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy) {
            openedNewConnection = true
        }

        override fun requestHeadersStart(call: Call) {
            reqStartNs = System.nanoTime()
        }

        override fun responseHeadersStart(call: Call) {
            if (respStartNs == 0L) {
                respStartNs = System.nanoTime()
            }
        }

        fun httpRttMs(): Int? {
            val end = respStartNs
            val start = if (reqStartNs > 0L) reqStartNs else callStartNs
            if (end <= 0L || start <= 0L || end < start) return null
            return ((end - start) / 1_000_000L).toInt().coerceAtLeast(1)
        }
    }
}
