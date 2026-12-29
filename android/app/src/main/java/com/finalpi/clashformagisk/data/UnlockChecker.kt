package com.finalpi.clashformagisk.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Lightweight, non-intrusive Streaming & AI Unlock Detection Engine inspired by
 * oneclickvirt/UnlockTests, FlClash, and Shadowrocket unlock probes.
 *
 * All requests run strictly on-demand (never auto-fired in background) with strict
 * timeouts and bounded body reads so large HTML pages cannot spike mobile RAM.
 */
class UnlockChecker {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(false)
        .build()

    private val noRedirectClient: OkHttpClient = client.newBuilder()
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    suspend fun probeExitNodeInfo(): ExitNodeInfo = withContext(Dispatchers.IO) {
        val trace = fetchCloudflareTrace("https://www.cloudflare.com/cdn-cgi/trace")
        if (trace != null) {
            ExitNodeInfo(
                ip = trace.ip,
                regionCode = trace.loc,
                colo = trace.colo,
                loading = false
            )
        } else {
            ExitNodeInfo(loading = false)
        }
    }

    suspend fun probeService(id: UnlockServiceId): UnlockServiceResult = withContext(Dispatchers.IO) {
        val startNs = System.nanoTime()
        val result = runCatching {
            when (id) {
                UnlockServiceId.CHATGPT -> probeChatGPT()
                UnlockServiceId.CLAUDE -> probeClaude()
                UnlockServiceId.GEMINI -> probeGemini()
                UnlockServiceId.GROK -> probeGrok()
                UnlockServiceId.NETFLIX -> probeNetflix()
                UnlockServiceId.YOUTUBE -> probeYouTube()
                UnlockServiceId.DISNEY_PLUS -> probeDisneyPlus()
                UnlockServiceId.TIKTOK -> probeTikTok()
            }
        }.getOrElse { err ->
            UnlockServiceResult(
                id = id,
                status = UnlockStatus.ERROR,
                note = UnlockNote.NETWORK_ERROR,
                detailText = err.message?.take(64).orEmpty()
            )
        }
        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
        result.copy(latencyMs = result.latencyMs ?: elapsedMs)
    }

    private fun probeChatGPT(): UnlockServiceResult {
        val req = browserRequest("https://chatgpt.com/").build()
        val webOutcome = runCatching {
            client.newCall(req).execute().use { resp ->
                resp.code to resp.readBoundedText(MAX_BODY_MEDIUM)
            }
        }.getOrNull()

        if (webOutcome != null) {
            val (code, body) = webOutcome
            if (code == 451) {
                val loc = fetchCloudflareTrace("https://chatgpt.com/cdn-cgi/trace")?.loc.orEmpty()
                return UnlockServiceResult(
                    id = UnlockServiceId.CHATGPT,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = loc,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = "HTTP 451"
                )
            }
            if (code == 429) {
                val loc = fetchCloudflareTrace("https://chatgpt.com/cdn-cgi/trace")?.loc.orEmpty()
                return UnlockServiceResult(
                    id = UnlockServiceId.CHATGPT,
                    status = UnlockStatus.BLOCKED,
                    regionCode = loc,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (code == 200 && isChatGptWebUnlocked(body)) {
                val loc = parseChatGptCountryGroup(body)
                    .ifEmpty { fetchCloudflareTrace("https://chatgpt.com/cdn-cgi/trace")?.loc.orEmpty() }
                if (loc.isNotEmpty() && loc in OPENAI_UNSUPPORTED_REGIONS) {
                    return UnlockServiceResult(
                        id = UnlockServiceId.CHATGPT,
                        status = UnlockStatus.UNSUPPORTED,
                        regionCode = loc,
                        note = UnlockNote.REGION_RESTRICTED
                    )
                }
                return UnlockServiceResult(
                    id = UnlockServiceId.CHATGPT,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = loc,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "Web"
                )
            }
            if (containsUnsupportedCountryError(body)) {
                val loc = fetchCloudflareTrace("https://chatgpt.com/cdn-cgi/trace")?.loc.orEmpty()
                return UnlockServiceResult(
                    id = UnlockServiceId.CHATGPT,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = loc,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
        }

        // Fallback: Cloudflare trace + OpenAI compliance & API endpoints when Web triggers CF JS challenge
        val traceLoc = fetchCloudflareTrace("https://chatgpt.com/cdn-cgi/trace")?.loc.orEmpty()
        if (traceLoc.isNotEmpty() && traceLoc in OPENAI_UNSUPPORTED_REGIONS) {
            return UnlockServiceResult(
                id = UnlockServiceId.CHATGPT,
                status = UnlockStatus.UNSUPPORTED,
                regionCode = traceLoc,
                note = UnlockNote.REGION_RESTRICTED
            )
        }

        val policyReq = browserRequest("https://api.openai.com/compliance/cookie_requirements")
            .header("Accept", "application/json")
            .header("Origin", "https://platform.openai.com")
            .header("Referer", "https://platform.openai.com/")
            .build()
        val policyDenied = runCatching {
            client.newCall(policyReq).execute().use { resp ->
                val text = resp.readBoundedText(MAX_BODY_SMALL)
                resp.code == 451 || containsUnsupportedCountryError(text)
            }
        }.getOrDefault(false)
        if (policyDenied) {
            return UnlockServiceResult(
                id = UnlockServiceId.CHATGPT,
                status = UnlockStatus.UNSUPPORTED,
                regionCode = traceLoc,
                note = UnlockNote.REGION_RESTRICTED
            )
        }

        val apiReq = browserRequest("https://api.openai.com/v1/models")
            .header("Accept", "application/json")
            .build()
        val apiCodeAndBody = runCatching {
            client.newCall(apiReq).execute().use { resp ->
                resp.code to resp.readBoundedText(MAX_BODY_SMALL)
            }
        }.getOrNull()

        if (apiCodeAndBody != null) {
            val (apiCode, apiBody) = apiCodeAndBody
            if (containsUnsupportedCountryError(apiBody) || apiCode == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CHATGPT,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = traceLoc,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
            if (apiCode == 401 && apiBody.contains("\"error\"") && !isWafChallenge(apiBody)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CHATGPT,
                    status = UnlockStatus.PARTIAL,
                    regionCode = traceLoc,
                    note = UnlockNote.API_ONLY,
                    detailText = "API OK · Web WAF"
                )
            }
        }

        val webCode = webOutcome?.first ?: 0
        val webBody = webOutcome?.second.orEmpty()
        return when {
            webOutcome == null -> UnlockServiceResult(
                id = UnlockServiceId.CHATGPT,
                status = UnlockStatus.ERROR,
                regionCode = traceLoc,
                note = UnlockNote.NETWORK_ERROR
            )
            isWafChallenge(webBody) -> UnlockServiceResult(
                id = UnlockServiceId.CHATGPT,
                status = UnlockStatus.BLOCKED,
                regionCode = traceLoc,
                note = UnlockNote.WAF_CHALLENGE,
                detailText = "HTTP $webCode"
            )
            else -> UnlockServiceResult(
                id = UnlockServiceId.CHATGPT,
                status = UnlockStatus.BLOCKED,
                regionCode = traceLoc,
                note = UnlockNote.IP_BANNED,
                detailText = "HTTP $webCode"
            )
        }
    }

    private fun probeClaude(): UnlockServiceResult {
        val req = browserRequest("https://claude.ai/login").build()
        val loginOutcome = runCatching {
            noRedirectClient.newCall(req).execute().use { resp ->
                Triple(resp.code, resp.header("Location").orEmpty(), resp.readBoundedText(MAX_BODY_SMALL))
            }
        }.getOrNull()

        val traceLoc = fetchCloudflareTrace("https://claude.ai/cdn-cgi/trace")?.loc.orEmpty()

        if (loginOutcome != null) {
            val (code, location, body) = loginOutcome
            if (code in 300..399 && location.contains("/app-unavailable-in-region", ignoreCase = true)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = traceLoc,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
            if (code == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = traceLoc,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = "HTTP 451"
                )
            }
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.BLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (code == 200 && !isWafChallenge(body) && body.contains("claude", ignoreCase = true)) {
                if (traceLoc.isNotEmpty() && traceLoc in CLAUDE_UNSUPPORTED_REGIONS) {
                    return UnlockServiceResult(
                        id = UnlockServiceId.CLAUDE,
                        status = UnlockStatus.UNSUPPORTED,
                        regionCode = traceLoc,
                        note = UnlockNote.REGION_RESTRICTED
                    )
                }
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "Web"
                )
            }
        }

        if (traceLoc.isNotEmpty() && traceLoc in CLAUDE_UNSUPPORTED_REGIONS) {
            return UnlockServiceResult(
                id = UnlockServiceId.CLAUDE,
                status = UnlockStatus.UNSUPPORTED,
                regionCode = traceLoc,
                note = UnlockNote.REGION_RESTRICTED
            )
        }

        // Verify Anthropic API when claude.ai/login serves a Cloudflare JS challenge to non-browser TLS
        val apiReq = Request.Builder()
            .url("https://api.anthropic.com/v1/models")
            .header("anthropic-version", "2023-06-01")
            .header("Accept", "application/json")
            .get()
            .build()
        val apiOutcome = runCatching {
            client.newCall(apiReq).execute().use { resp ->
                resp.code to resp.readBoundedText(MAX_BODY_SMALL)
            }
        }.getOrNull()

        if (apiOutcome != null) {
            val (apiCode, apiBody) = apiOutcome
            if ((apiCode == 401 && apiBody.contains("authentication_error")) || apiCode == 200) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "API / Web"
                )
            }
            if (apiCode == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = traceLoc,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
            if (apiCode == 403) {
                return UnlockServiceResult(
                    id = UnlockServiceId.CLAUDE,
                    status = UnlockStatus.BLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.IP_BANNED,
                    detailText = "API 403"
                )
            }
        }

        return if (loginOutcome == null && apiOutcome == null) {
            UnlockServiceResult(
                id = UnlockServiceId.CLAUDE,
                status = UnlockStatus.ERROR,
                regionCode = traceLoc,
                note = UnlockNote.NETWORK_ERROR
            )
        } else {
            UnlockServiceResult(
                id = UnlockServiceId.CLAUDE,
                status = UnlockStatus.BLOCKED,
                regionCode = traceLoc,
                note = UnlockNote.WAF_CHALLENGE,
                detailText = "HTTP ${loginOutcome?.first ?: apiOutcome?.first ?: 0}"
            )
        }
    }

    private fun probeGemini(): UnlockServiceResult {
        val req = browserRequest("https://gemini.google.com/").build()
        return client.newCall(req).execute().use { resp ->
            val code = resp.code
            val body = resp.readBoundedText(MAX_BODY_LARGE)
            classifyGeminiResponse(code, body)
        }
    }

    private fun probeGrok(): UnlockServiceResult {
        val traceLoc = fetchCloudflareTrace("https://grok.com/cdn-cgi/trace")?.loc.orEmpty()
        if (traceLoc.isNotEmpty() && traceLoc in GROK_UNSUPPORTED_REGIONS) {
            return UnlockServiceResult(
                id = UnlockServiceId.GROK,
                status = UnlockStatus.UNSUPPORTED,
                regionCode = traceLoc,
                note = UnlockNote.REGION_RESTRICTED
            )
        }

        val webReq = browserRequest("https://grok.com/").build()
        val webOutcome = runCatching {
            noRedirectClient.newCall(webReq).execute().use { resp ->
                resp.code to resp.readBoundedText(MAX_BODY_SMALL)
            }
        }.getOrNull()

        if (webOutcome != null) {
            val (code, body) = webOutcome
            if (code == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GROK,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = traceLoc,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = "HTTP 451"
                )
            }
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GROK,
                    status = UnlockStatus.BLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if ((code == 200 || code in 301..308) && !isWafChallenge(body)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GROK,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "Web"
                )
            }
        }

        // Fallback to xAI model API when grok.com serves a Cloudflare JS challenge
        val apiReq = Request.Builder()
            .url("https://api.x.ai/v1/models")
            .header("Accept", "application/json")
            .get()
            .build()
        val apiOutcome = runCatching {
            client.newCall(apiReq).execute().use { resp ->
                resp.code to resp.readBoundedText(MAX_BODY_SMALL)
            }
        }.getOrNull()

        if (apiOutcome != null) {
            val (apiCode, apiBody) = apiOutcome
            if ((apiCode == 401 && (apiBody.contains("unauthenticated") || apiBody.contains("error"))) || apiCode == 200) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GROK,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = traceLoc,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "API / Web"
                )
            }
            if (apiCode == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GROK,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = traceLoc,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
        }

        return if (webOutcome == null && apiOutcome == null) {
            UnlockServiceResult(
                id = UnlockServiceId.GROK,
                status = UnlockStatus.ERROR,
                regionCode = traceLoc,
                note = UnlockNote.NETWORK_ERROR
            )
        } else {
            UnlockServiceResult(
                id = UnlockServiceId.GROK,
                status = UnlockStatus.BLOCKED,
                regionCode = traceLoc,
                note = if (isWafChallenge(webOutcome?.second.orEmpty())) UnlockNote.WAF_CHALLENGE else UnlockNote.IP_BANNED,
                detailText = "HTTP ${webOutcome?.first ?: apiOutcome?.first ?: 0}"
            )
        }
    }

    private fun probeNetflix(): UnlockServiceResult {
        val licensedUrls = listOf(
            "https://www.netflix.com/title/70143836", // Breaking Bad (licensed non-original)
            "https://www.netflix.com/title/81280792"  // LEGO Ninjago (licensed non-original)
        )
        var detectedRegion = ""
        var forbiddenCount = 0
        var checkedAny = false

        for (url in licensedUrls) {
            val outcome = runCatching {
                client.newCall(browserRequest(url).build()).execute().use { resp ->
                    resp.code to resp.readBoundedText(MAX_BODY_MEDIUM)
                }
            }.getOrNull() ?: continue
            checkedAny = true
            val (code, body) = outcome
            if (detectedRegion.isEmpty()) {
                detectedRegion = parseNetflixRegion(body)
            }
            if (code == 403 || code == 451) {
                forbiddenCount++
                continue
            }
            if (code == 200 && isNetflixTitleAvailable(body)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.NETFLIX,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = detectedRegion,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "Full Library"
                )
            }
        }

        if (!checkedAny) {
            return UnlockServiceResult(
                id = UnlockServiceId.NETFLIX,
                status = UnlockStatus.ERROR,
                note = UnlockNote.NETWORK_ERROR
            )
        }
        if (forbiddenCount == licensedUrls.size) {
            return UnlockServiceResult(
                id = UnlockServiceId.NETFLIX,
                status = UnlockStatus.BLOCKED,
                regionCode = detectedRegion,
                note = UnlockNote.IP_BANNED,
                detailText = "HTTP 403"
            )
        }

        // Check Netflix Original title (Test Patterns) to distinguish Originals Only vs Blocked
        val originalOutcome = runCatching {
            client.newCall(browserRequest("https://www.netflix.com/title/80018499").build()).execute().use { resp ->
                Triple(resp.code, resp.request.url.encodedPath, resp.readBoundedText(MAX_BODY_MEDIUM))
            }
        }.getOrNull()

        if (originalOutcome != null) {
            val (code, finalPath, body) = originalOutcome
            if (detectedRegion.isEmpty()) {
                detectedRegion = parseNetflixRegion(body)
                    .ifEmpty { parseNetflixRegionFromPath(finalPath) }
            }
            if (code == 403 || code == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.NETFLIX,
                    status = UnlockStatus.BLOCKED,
                    regionCode = detectedRegion,
                    note = UnlockNote.IP_BANNED,
                    detailText = "HTTP $code"
                )
            }
            if (code == 200 && isNetflixTitleAvailable(body)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.NETFLIX,
                    status = UnlockStatus.PARTIAL,
                    regionCode = detectedRegion,
                    note = UnlockNote.ORIGINALS_ONLY,
                    detailText = "Originals Only"
                )
            }
        }

        return UnlockServiceResult(
            id = UnlockServiceId.NETFLIX,
            status = UnlockStatus.UNSUPPORTED,
            regionCode = detectedRegion,
            note = UnlockNote.REGION_RESTRICTED
        )
    }

    private fun probeYouTube(): UnlockServiceResult {
        val req = browserRequest("https://www.youtube.com/premium")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        return client.newCall(req).execute().use { resp ->
            val code = resp.code
            val body = resp.readBoundedText(MAX_BODY_LARGE)
            classifyYouTubeResponse(code, body)
        }
    }

    private fun probeDisneyPlus(): UnlockServiceResult {
        val deviceAuth = "Bearer $DISNEY_PUBLIC_AUTH"
        val tokenAuth = DISNEY_PUBLIC_AUTH

        // Step 1: Acquire device assertion
        val devicePayload = """{"deviceFamily":"browser","applicationRuntime":"chrome","deviceProfile":"windows","attributes":{}}"""
        val deviceReq = browserRequest("https://disney.api.edge.bamgrid.com/devices")
            .header("authorization", deviceAuth)
            .post(devicePayload.toRequestBody(JSON_MEDIA_TYPE))
            .build()
        val assertion = client.newCall(deviceReq).execute().use { resp ->
            val code = resp.code
            val body = resp.readBoundedText(MAX_BODY_SMALL)
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (code == 403 || body.contains("403 ERROR")) {
                return UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.IP_BANNED,
                    detailText = "HTTP $code"
                )
            }
            runCatching { JSONObject(body).optString("assertion") }.getOrDefault("")
        }
        if (assertion.isBlank()) {
            return UnlockServiceResult(
                id = UnlockServiceId.DISNEY_PLUS,
                status = UnlockStatus.UNSUPPORTED,
                note = UnlockNote.REGION_RESTRICTED
            )
        }

        // Step 2: Exchange assertion for refresh token
        val formBody = FormBody.Builder()
            .add("grant_type", "urn:ietf:params:oauth:grant-type:token-exchange")
            .add("latitude", "0")
            .add("longitude", "0")
            .add("platform", "browser")
            .add("subject_token", assertion)
            .add("subject_token_type", "urn:bamtech:params:oauth:token-type:device")
            .build()
        val tokenReq = browserRequest("https://disney.api.edge.bamgrid.com/token")
            .header("authorization", tokenAuth)
            .post(formBody)
            .build()
        val refreshToken = client.newCall(tokenReq).execute().use { resp ->
            val code = resp.code
            val body = resp.readBoundedText(MAX_BODY_SMALL)
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (code == 403 || body.contains("forbidden-location", ignoreCase = true)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.UNSUPPORTED,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = "forbidden-location"
                )
            }
            runCatching { JSONObject(body).optString("refresh_token") }.getOrDefault("")
        }
        if (refreshToken.isBlank()) {
            return UnlockServiceResult(
                id = UnlockServiceId.DISNEY_PLUS,
                status = UnlockStatus.UNSUPPORTED,
                note = UnlockNote.REGION_RESTRICTED
            )
        }

        // Step 3: GraphQL session refresh returns authoritative `inSupportedLocation` & `countryCode`
        val gqlPayload = JSONObject()
            .put(
                "query",
                "mutation refreshToken(\$input: RefreshTokenInput!) { refreshToken(refreshToken: \$input) { activeSession { sessionId } } }"
            )
            .put("variables", JSONObject().put("input", JSONObject().put("refreshToken", refreshToken)))
            .toString()
        val gqlReq = browserRequest("https://disney.api.edge.bamgrid.com/graph/v1/device/graphql")
            .header("authorization", tokenAuth)
            .post(gqlPayload.toRequestBody(JSON_MEDIA_TYPE))
            .build()
        return client.newCall(gqlReq).execute().use { resp ->
            val code = resp.code
            val body = resp.readBoundedText(MAX_BODY_SMALL)
            classifyDisneyGraphResponse(code, body)
        }
    }

    private fun probeTikTok(): UnlockServiceResult {
        val primary = probeTikTokEndpoint("https://www.tiktok.com/explore")
        return if (primary.status == UnlockStatus.ERROR || primary.status == UnlockStatus.BLOCKED) {
            val fallback = probeTikTokEndpoint("https://www.tiktok.com/")
            if (fallback.status == UnlockStatus.UNLOCKED || fallback.status == UnlockStatus.UNSUPPORTED) fallback else primary
        } else {
            primary
        }
    }

    private fun probeTikTokEndpoint(endpoint: String): UnlockServiceResult {
        val req = browserRequest(endpoint).build()
        return client.newCall(req).execute().use { resp ->
            val finalPath = resp.request.url.encodedPath
            val code = resp.code
            val body = resp.readBoundedText(MAX_BODY_LARGE)
            classifyTikTokResponse(code, finalPath, body)
        }
    }

    private fun fetchCloudflareTrace(traceUrl: String): CloudflareTrace? {
        val req = browserRequest(traceUrl).build()
        return runCatching {
            client.newCall(req).execute().use { resp ->
                if (resp.code != 200) return@use null
                parseCloudflareTrace(resp.readBoundedText(MAX_BODY_TINY))
            }
        }.getOrNull()
    }

    private fun browserRequest(url: String): Request.Builder =
        Request.Builder()
            .url(url)
            .header("User-Agent", CHROME_UA)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")

    private fun Response.readBoundedText(maxBytes: Int): String {
        val body = this.body ?: return ""
        val stream = body.byteStream()
        val out = ByteArrayOutputStream(minOf(maxBytes, 16 * 1024))
        val buffer = ByteArray(8192)
        var total = 0
        while (total < maxBytes) {
            val toRead = minOf(buffer.size, maxBytes - total)
            val n = stream.read(buffer, 0, toRead)
            if (n <= 0) break
            out.write(buffer, 0, n)
            total += n
        }
        return out.toString(StandardCharsets.UTF_8.name())
    }

    internal data class CloudflareTrace(
        val ip: String,
        val loc: String,
        val colo: String
    )

    companion object {
        private const val CHROME_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        private const val DISNEY_PUBLIC_AUTH =
            "ZGlzbmV5JmJyb3dzZXImMS4wLjA.Cu56AgSfBTDag5NiRA81oLHkDZfu5L3CKadnefEAY84"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private const val MAX_BODY_TINY = 16 * 1024
        private const val MAX_BODY_SMALL = 160 * 1024
        private const val MAX_BODY_MEDIUM = 280 * 1024
        private const val MAX_BODY_LARGE = 450 * 1024

        private val OPENAI_UNSUPPORTED_REGIONS = setOf("CN", "HK", "MO", "RU", "BY", "KP", "IR", "SY", "CU", "VE")
        private val CLAUDE_UNSUPPORTED_REGIONS = setOf("CN", "HK", "MO", "RU", "BY", "KP", "IR", "SY", "CU")
        private val GEMINI_UNSUPPORTED_REGIONS = setOf("CN", "HK", "MO", "RU", "BY", "KP", "IR", "SY", "CU")
        private val GROK_UNSUPPORTED_REGIONS = setOf("CN", "HK", "MO", "RU", "BY", "KP", "IR", "SY", "CU")
        private val TIKTOK_UNSUPPORTED_REGIONS = setOf("CN", "HK")

        private val CHATGPT_TITLE_REGEX = Regex("""<title\b[^>]*>\s*ChatGPT(?:\s*:[^<]*)?\s*</title>""", RegexOption.IGNORE_CASE)
        private val CHATGPT_COUNTRY_REGEX = Regex(""""clientCountryGroup"\s*:\s*"([a-zA-Z]{2})"""")
        private val GEMINI_REGION_REGEX = Regex(""",2,1,200,"([A-Z]{3})"""")
        private val NETFLIX_REGION_REGEXES = listOf(
            Regex(""""country"\s*:\s*"([A-Z]{2})""""),
            Regex(""""requestCountry"\s*:\s*\{\s*"id"\s*:\s*"([A-Z]{2})""""),
            Regex(""""preferredLocale"\s*:\s*\{\s*"country"\s*:\s*"([A-Z]{2})""""),
            Regex("""data-country\s*=\s*"([A-Z]{2})"""")
        )
        private val YOUTUBE_REGION_REGEXES = listOf(
            Regex(""""countryCode"\s*:\s*"([A-Z]{2})""""),
            Regex(""""INNERTUBE_CONTEXT_GL"\s*:\s*"([A-Z]{2})""""),
            Regex(""""gl"\s*:\s*"([A-Z]{2})"""")
        )
        private val DISNEY_SUPPORTED_REGEX = Regex(""""inSupportedLocation"\s*:\s*(true|false)""")
        private val DISNEY_COUNTRY_REGEX = Regex(""""countryCode"\s*:\s*"([A-Z]{2})"""")
        private val TIKTOK_APP_CONTEXT_REGION_REGEX = Regex(""""webapp\.app-context"\s*:\s*\{[^{}]{0,600}"region"\s*:\s*"([a-zA-Z]{2})"""")
        private val TIKTOK_FALLBACK_REGION_REGEX = Regex(""""region"\s*:\s*"([a-zA-Z]{2})"""")

        private val WAF_KEYWORDS = listOf(
            "just a moment",
            "attention required",
            "cf-chl",
            "checking your browser",
            "access denied",
            "unusual traffic"
        )

        private val ALPHA3_TO_ALPHA2 = mapOf(
            "USA" to "US", "JPN" to "JP", "SGP" to "SG", "GBR" to "GB", "TWN" to "TW",
            "HKG" to "HK", "CHN" to "CN", "MAC" to "MO", "KOR" to "KR", "DEU" to "DE",
            "FRA" to "FR", "CAN" to "CA", "AUS" to "AU", "NLD" to "NL", "IND" to "IN",
            "BRA" to "BR", "RUS" to "RU", "TUR" to "TR", "ARG" to "AR", "MEX" to "MX",
            "IDN" to "ID", "THA" to "TH", "VNM" to "VN", "MYS" to "MY", "PHL" to "PH",
            "ITA" to "IT", "ESP" to "ES", "SWE" to "SE", "CHE" to "CH", "POL" to "PL",
            "NOR" to "NO", "FIN" to "FI", "DNK" to "DK", "BEL" to "BE", "AUT" to "AT",
            "IRL" to "IE", "PRT" to "PT", "NZL" to "NZ", "ZAF" to "ZA", "ARE" to "AE",
            "SAU" to "SA", "ISR" to "IL", "UKR" to "UA", "CZE" to "CZ", "ROU" to "RO",
            "HUN" to "HU", "GRC" to "GR", "CHL" to "CL", "COL" to "CO", "PER" to "PE",
            "PAK" to "PK", "BGD" to "BD", "NGA" to "NG", "EGY" to "EG", "BLR" to "BY",
            "PRK" to "KP", "IRN" to "IR", "SYR" to "SY", "CUB" to "CU", "LUX" to "LU",
            "EST" to "EE", "LVA" to "LV", "LTU" to "LT", "BGR" to "BG", "HRV" to "HR",
            "SVK" to "SK", "SVN" to "SI", "ISL" to "IS", "KAZ" to "KZ", "KHM" to "KH",
            "LAO" to "LA", "MMR" to "MM", "NPL" to "NP", "LKA" to "LK", "VEN" to "VE"
        )

        /** Converts a 2-letter ISO-3166 country code (e.g. "US") into its Unicode flag emoji ("🇺🇸"). */
        fun countryCodeToFlag(code: String): String {
            val upper = normalizeCountryCode(code)
            if (upper.length != 2) return ""
            val first = 0x1F1E6 + (upper[0] - 'A')
            val second = 0x1F1E6 + (upper[1] - 'A')
            return String(Character.toChars(first)) + String(Character.toChars(second))
        }

        /** Privacy-friendly IP masking for screenshots (e.g. 154.23.45.67 -> 154.23.*.*). */
        fun maskIpAddress(ip: String): String {
            val trimmed = ip.trim()
            if (trimmed.isEmpty()) return ""
            if (trimmed.contains('.')) {
                val parts = trimmed.split('.')
                if (parts.size == 4) return "${parts[0]}.${parts[1]}.*.*"
            }
            if (trimmed.contains(':')) {
                val parts = trimmed.split(':').filter { it.isNotEmpty() }
                if (parts.size >= 3) return "${parts[0]}:${parts[1]}:••••:${parts.last()}"
            }
            return trimmed.take(4) + "••••"
        }

        internal fun normalizeCountryCode(raw: String): String {
            val upper = raw.trim().uppercase(Locale.US)
            if (upper.length != 2 || upper == "XX" || upper == "T1") return ""
            return if (upper[0] in 'A'..'Z' && upper[1] in 'A'..'Z') upper else ""
        }

        internal fun alpha3ToAlpha2(code: String): String {
            val upper = code.trim().uppercase(Locale.US)
            if (upper.length == 2) return normalizeCountryCode(upper)
            return ALPHA3_TO_ALPHA2[upper].orEmpty()
        }

        internal fun parseCloudflareTrace(body: String): CloudflareTrace? {
            var ip = ""
            var loc = ""
            var colo = ""
            body.lineSequence().forEach { line ->
                when {
                    line.startsWith("ip=") -> ip = line.removePrefix("ip=").trim()
                    line.startsWith("loc=") -> loc = normalizeCountryCode(line.removePrefix("loc="))
                    line.startsWith("colo=") -> colo = line.removePrefix("colo=").trim().uppercase(Locale.US)
                }
            }
            return if (ip.isNotEmpty() || loc.isNotEmpty()) CloudflareTrace(ip, loc, colo) else null
        }

        internal fun isWafChallenge(body: String): Boolean {
            if (body.isBlank()) return false
            val lower = body.lowercase(Locale.US)
            return WAF_KEYWORDS.any { lower.contains(it) }
        }

        internal fun containsUnsupportedCountryError(body: String): Boolean {
            val lower = body.lowercase(Locale.US)
            return lower.contains("unsupported_country") ||
                lower.contains("unsupported_country_region_territory") ||
                lower.contains("not available in your country")
        }

        internal fun isChatGptWebUnlocked(body: String): Boolean {
            if (isWafChallenge(body)) return false
            return CHATGPT_TITLE_REGEX.containsMatchIn(body) &&
                (body.contains("chatgpt.com") || body.contains("openai") || body.contains("__reactRouterContext"))
        }

        internal fun parseChatGptCountryGroup(body: String): String {
            val match = CHATGPT_COUNTRY_REGEX.find(body)?.groupValues?.getOrNull(1).orEmpty()
            return normalizeCountryCode(match)
        }

        internal fun isNetflixTitleAvailable(body: String): Boolean {
            if (body.contains("Oh no!", ignoreCase = false)) return false
            return body.contains("property=\"og:video\"") ||
                body.contains("data-uia=\"episodes\"") ||
                body.contains("data-uia=\"episode-title\"") ||
                body.contains("playableVideo") ||
                body.contains("data-uia=\"title-info")
        }

        internal fun parseNetflixRegion(body: String): String {
            for (regex in NETFLIX_REGION_REGEXES) {
                val found = regex.find(body)?.groupValues?.getOrNull(1)
                val normalized = found?.let(::normalizeCountryCode).orEmpty()
                if (normalized.isNotEmpty()) return normalized
            }
            return ""
        }

        internal fun parseNetflixRegionFromPath(path: String): String {
            val firstSegment = path.trim('/').substringBefore('/')
            if (firstSegment.isBlank() || firstSegment.equals("title", ignoreCase = true)) return ""
            val candidate = firstSegment.substringBefore('-')
            return normalizeCountryCode(candidate)
        }

        internal fun classifyGeminiResponse(code: Int, body: String): UnlockServiceResult {
            if (code == 403 || code == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.IP_BANNED,
                    detailText = "HTTP $code"
                )
            }
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (code != 200) {
                return UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.UNSUPPORTED,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = "HTTP $code"
                )
            }
            val alpha3 = GEMINI_REGION_REGEX.find(body)?.groupValues?.getOrNull(1).orEmpty()
            val region = alpha3ToAlpha2(alpha3)
            val featureEnabled = body.contains("45631641,null,true") || body.contains("45617354,null,true")
            return when {
                region.isNotEmpty() && region in GEMINI_UNSUPPORTED_REGIONS -> UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = region,
                    note = UnlockNote.REGION_RESTRICTED
                )
                region.isNotEmpty() -> UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = region,
                    note = UnlockNote.FULL_ACCESS
                )
                featureEnabled -> UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.UNLOCKED,
                    note = UnlockNote.FULL_ACCESS
                )
                else -> UnlockServiceResult(
                    id = UnlockServiceId.GEMINI,
                    status = UnlockStatus.UNSUPPORTED,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
        }

        internal fun classifyYouTubeResponse(code: Int, body: String): UnlockServiceResult {
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.YOUTUBE,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (body.contains("www.google.cn")) {
                return UnlockServiceResult(
                    id = UnlockServiceId.YOUTUBE,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = "CN",
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
            var region = ""
            for (regex in YOUTUBE_REGION_REGEXES) {
                val candidate = regex.find(body)?.groupValues?.getOrNull(1).orEmpty()
                val normalized = normalizeCountryCode(candidate)
                if (normalized.isNotEmpty()) {
                    region = normalized
                    break
                }
            }
            if (body.contains("Premium is not available in your country", ignoreCase = true)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.YOUTUBE,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = region,
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
            val hasPurchaseUi = body.contains("premiumPurchaseButton") ||
                body.contains("manageSubscriptionButton") ||
                body.contains("/month") ||
                body.contains("/月")
            return if (code == 200 && (hasPurchaseUi || (region.isNotEmpty() && region != "CN"))) {
                UnlockServiceResult(
                    id = UnlockServiceId.YOUTUBE,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = region,
                    note = UnlockNote.FULL_ACCESS,
                    detailText = "Premium"
                )
            } else {
                UnlockServiceResult(
                    id = UnlockServiceId.YOUTUBE,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = region,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = if (code != 200) "HTTP $code" else ""
                )
            }
        }

        internal fun classifyDisneyGraphResponse(code: Int, body: String): UnlockServiceResult {
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            val supported = DISNEY_SUPPORTED_REGEX.find(body)?.groupValues?.getOrNull(1)
            val region = normalizeCountryCode(DISNEY_COUNTRY_REGEX.find(body)?.groupValues?.getOrNull(1).orEmpty())
            return when {
                supported == "true" -> UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.UNLOCKED,
                    regionCode = region,
                    note = UnlockNote.FULL_ACCESS
                )
                supported == "false" -> UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = region,
                    note = UnlockNote.REGION_RESTRICTED
                )
                code == 403 -> UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.BLOCKED,
                    regionCode = region,
                    note = UnlockNote.IP_BANNED,
                    detailText = "HTTP 403"
                )
                else -> UnlockServiceResult(
                    id = UnlockServiceId.DISNEY_PLUS,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = region,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = if (code != 200) "HTTP $code" else ""
                )
            }
        }

        internal fun classifyTikTokResponse(code: Int, finalPath: String, body: String): UnlockServiceResult {
            if (finalPath.trimEnd('/').equals("/hk/notfound", ignoreCase = true)) {
                return UnlockServiceResult(
                    id = UnlockServiceId.TIKTOK,
                    status = UnlockStatus.UNSUPPORTED,
                    regionCode = "HK",
                    note = UnlockNote.REGION_RESTRICTED
                )
            }
            if (code == 429) {
                return UnlockServiceResult(
                    id = UnlockServiceId.TIKTOK,
                    status = UnlockStatus.BLOCKED,
                    note = UnlockNote.RATE_LIMITED,
                    detailText = "HTTP 429"
                )
            }
            if (code == 451) {
                return UnlockServiceResult(
                    id = UnlockServiceId.TIKTOK,
                    status = UnlockStatus.UNSUPPORTED,
                    note = UnlockNote.REGION_RESTRICTED,
                    detailText = "HTTP 451"
                )
            }
            if (code == 200) {
                val regionMatch = TIKTOK_APP_CONTEXT_REGION_REGEX.find(body)
                    ?: TIKTOK_FALLBACK_REGION_REGEX.find(body)
                val region = normalizeCountryCode(regionMatch?.groupValues?.getOrNull(1).orEmpty())
                if (region.isNotEmpty()) {
                    return if (region in TIKTOK_UNSUPPORTED_REGIONS) {
                        UnlockServiceResult(
                            id = UnlockServiceId.TIKTOK,
                            status = UnlockStatus.UNSUPPORTED,
                            regionCode = region,
                            note = UnlockNote.REGION_RESTRICTED
                        )
                    } else {
                        UnlockServiceResult(
                            id = UnlockServiceId.TIKTOK,
                            status = UnlockStatus.UNLOCKED,
                            regionCode = region,
                            note = UnlockNote.FULL_ACCESS
                        )
                    }
                }
            }
            return UnlockServiceResult(
                id = UnlockServiceId.TIKTOK,
                status = UnlockStatus.BLOCKED,
                note = if (isWafChallenge(body)) UnlockNote.WAF_CHALLENGE else UnlockNote.IP_BANNED,
                detailText = "HTTP $code"
            )
        }
    }
}
