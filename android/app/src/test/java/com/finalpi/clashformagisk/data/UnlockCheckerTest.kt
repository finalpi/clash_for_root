package com.finalpi.clashformagisk.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockCheckerTest {

    @Test
    fun countryCodeToFlag_convertsValidIsoCodesAndRejectsInvalid() {
        assertEquals("🇺🇸", UnlockChecker.countryCodeToFlag("US"))
        assertEquals("🇯🇵", UnlockChecker.countryCodeToFlag("jp"))
        assertEquals("🇹🇼", UnlockChecker.countryCodeToFlag("TW"))
        assertEquals("", UnlockChecker.countryCodeToFlag("XX"))
        assertEquals("", UnlockChecker.countryCodeToFlag("USA"))
        assertEquals("", UnlockChecker.countryCodeToFlag(""))
    }

    @Test
    fun maskIpAddress_masksIpv4AndIpv6Cleanly() {
        assertEquals("154.23.*.*", UnlockChecker.maskIpAddress("154.23.45.67"))
        assertEquals(
            "2605:52c0:••••:e791",
            UnlockChecker.maskIpAddress("2605:52c0:2:1368:be24:11ff:fee3:e791")
        )
        assertEquals("", UnlockChecker.maskIpAddress(""))
    }

    @Test
    fun parseCloudflareTrace_extractsIpLocAndColo() {
        val sample = """
            fl=21f712
            h=www.cloudflare.com
            ip=2605:52c0:2:1368:be24:11ff:fee3:e791
            colo=LAX
            loc=US
            warp=off
        """.trimIndent()
        val parsed = UnlockChecker.parseCloudflareTrace(sample)
        assertNotNull(parsed)
        assertEquals("2605:52c0:2:1368:be24:11ff:fee3:e791", parsed?.ip)
        assertEquals("US", parsed?.loc)
        assertEquals("LAX", parsed?.colo)
    }

    @Test
    fun chatGptParsers_recognizeModernBootstrapAndRejectWaf() {
        val validHtml = """
            <!DOCTYPE html><html><head><title>ChatGPT</title></head>
            <script id="client-bootstrap">{"provider":"openai","clientCountryGroup":"us"}</script></html>
        """.trimIndent()
        assertTrue(UnlockChecker.isChatGptWebUnlocked(validHtml))
        assertEquals("US", UnlockChecker.parseChatGptCountryGroup(validHtml))

        val wafHtml = "<html><head><title>Just a moment...</title></head><body>cf-chl</body></html>"
        assertFalse(UnlockChecker.isChatGptWebUnlocked(wafHtml))
        assertTrue(UnlockChecker.isWafChallenge(wafHtml))
    }

    @Test
    fun geminiClassifier_mapsAlpha3RegionAndBlocksUnsupportedRegions() {
        val usRes = UnlockChecker.classifyGeminiResponse(200, """...[null,2,1,200,"USA",null]...""")
        assertEquals(UnlockStatus.UNLOCKED, usRes.status)
        assertEquals("US", usRes.regionCode)

        val hkRes = UnlockChecker.classifyGeminiResponse(200, """...[null,2,1,200,"HKG",null]...""")
        assertEquals(UnlockStatus.UNSUPPORTED, hkRes.status)
        assertEquals("HK", hkRes.regionCode)

        val bannedRes = UnlockChecker.classifyGeminiResponse(403, "")
        assertEquals(UnlockStatus.BLOCKED, bannedRes.status)
    }

    @Test
    fun netflixParsers_distinguishAvailableFromOhNoAndExtractRegion() {
        val fullHtml = """<div data-uia="episode-title">Pilot</div><script>{"country":"JP"}</script>"""
        assertTrue(UnlockChecker.isNetflixTitleAvailable(fullHtml))
        assertEquals("JP", UnlockChecker.parseNetflixRegion(fullHtml))

        val blockedHtml = """<h1>Oh no!</h1><div data-uia="title-info-synopsis-talent"></div>{"country":"US"}"""
        assertFalse(UnlockChecker.isNetflixTitleAvailable(blockedHtml))
        assertEquals("US", UnlockChecker.parseNetflixRegion(blockedHtml))
        assertEquals("SG", UnlockChecker.parseNetflixRegionFromPath("/sg-en/title/80018499"))
    }

    @Test
    fun youtubeClassifier_handlesInnertubeContextGlAndPremiumNotAvailable() {
        val okHtml = """{"INNERTUBE_CONTEXT_GL":"US","premiumPurchaseButton":{}}"""
        val ok = UnlockChecker.classifyYouTubeResponse(200, okHtml)
        assertEquals(UnlockStatus.UNLOCKED, ok.status)
        assertEquals("US", ok.regionCode)

        val cnHtml = """<a href="https://www.google.cn">redirect</a>"""
        val cn = UnlockChecker.classifyYouTubeResponse(200, cnHtml)
        assertEquals(UnlockStatus.UNSUPPORTED, cn.status)
        assertEquals("CN", cn.regionCode)

        val noPremHtml = """{"gl":"RU"} Premium is not available in your country"""
        val noPrem = UnlockChecker.classifyYouTubeResponse(200, noPremHtml)
        assertEquals(UnlockStatus.UNSUPPORTED, noPrem.status)
        assertEquals("RU", noPrem.regionCode)
    }

    @Test
    fun disneyAndTikTokClassifiers_handleSupportedAndBlockedStates() {
        val disneyOk = UnlockChecker.classifyDisneyGraphResponse(
            200,
            """{"data":{"refreshToken":{"activeSession":{"inSupportedLocation":true,"countryCode":"US"}}}}"""
        )
        assertEquals(UnlockStatus.UNLOCKED, disneyOk.status)
        assertEquals("US", disneyOk.regionCode)

        val disneyNo = UnlockChecker.classifyDisneyGraphResponse(
            200,
            """{"extensions":{"sdk":{"inSupportedLocation":false,"countryCode":"CN"}}}"""
        )
        assertEquals(UnlockStatus.UNSUPPORTED, disneyNo.status)
        assertEquals("CN", disneyNo.regionCode)

        val tkOk = UnlockChecker.classifyTikTokResponse(
            200,
            "/explore",
            """<script id="__UNIVERSAL_DATA_FOR_REHYDRATION__">{"__DEFAULT_SCOPE__":{"webapp.app-context":{"region":"JP"}}}</script>"""
        )
        assertEquals(UnlockStatus.UNLOCKED, tkOk.status)
        assertEquals("JP", tkOk.regionCode)

        val tkHk = UnlockChecker.classifyTikTokResponse(200, "/hk/notfound", "")
        assertEquals(UnlockStatus.UNSUPPORTED, tkHk.status)
        assertEquals("HK", tkHk.regionCode)
    }
}
