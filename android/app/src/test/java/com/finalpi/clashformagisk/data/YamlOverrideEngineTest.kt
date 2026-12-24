package com.finalpi.clashformagisk.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.yaml.snakeyaml.Yaml

class YamlOverrideEngineTest {

    private val baseYaml = """
        mixed-port: 7890
        mode: rule
        log-level: info
        dns:
          enable: true
          listen: 0.0.0.0:1053
          enhanced-mode: fake-ip
          fake-ip-filter:
            - "*.lan"
          nameserver:
            - 223.5.5.5
        proxies:
          - name: HK-01
            type: ss
            server: 1.2.3.4
            port: 443
        rules:
          - DOMAIN-SUFFIX,google.com,PROXY
          - MATCH,DIRECT
    """.trimIndent()

    @Test
    fun disabledOverrideReturnsBaseUntouched() {
        val cfg = MihomoOverrideConfig(enabled = false, unifiedDelay = true, tcpConcurrent = true)
        val merged = YamlOverrideEngine.merge(baseYaml, cfg, "log-level: debug").getOrThrow()
        assertEquals(baseYaml, merged)
    }

    @Test
    fun visualOverridesPreserveFollowFieldsAndInjectRulesBeforeMatch() {
        val cfg = MihomoOverrideConfig(
            enabled = true,
            unifiedDelay = true,
            tcpConcurrent = true,
            findProcessMode = "strict",
            globalClientFingerprint = "chrome",
            storeSelected = true,
            dnsRespectRules = true,
            fakeIpFilterAppend = listOf("*.lan", "time.windows.com", "ntp.aliyun.com"),
            snifferEnable = true,
            snifferSkipDomains = listOf("Mijia Cloud"),
            tunStack = "mixed",
            tunMtu = 1500,
            prependRules = listOf(
                CustomRuleEntry("1", "DOMAIN-SUFFIX,openai.com,PROXY", enabled = true),
                CustomRuleEntry("2", "DOMAIN,disabled.example,REJECT", enabled = false)
            ),
            appendRules = listOf(
                CustomRuleEntry("3", "IP-CIDR,10.0.0.0/8,DIRECT,no-resolve", enabled = true)
            ),
            customHosts = mapOf("nas.local" to "192.168.1.10")
        )

        val mergedText = YamlOverrideEngine.merge(baseYaml, cfg, "").getOrThrow()
        @Suppress("UNCHECKED_CAST")
        val doc = Yaml().load<Map<String, Any?>>(mergedText)

        assertEquals(true, doc["unified-delay"])
        assertEquals(true, doc["tcp-concurrent"])
        assertEquals("strict", doc["find-process-mode"])
        assertEquals("chrome", doc["global-client-fingerprint"])
        // Follow fields untouched
        assertEquals(7890, doc["mixed-port"])
        assertEquals("info", doc["log-level"])

        @Suppress("UNCHECKED_CAST")
        val dns = doc["dns"] as Map<String, Any?>
        assertEquals(true, dns["respect-rules"])
        assertEquals("fake-ip", dns["enhanced-mode"])
        @Suppress("UNCHECKED_CAST")
        val filter = dns["fake-ip-filter"] as List<String>
        assertEquals(listOf("*.lan", "time.windows.com", "ntp.aliyun.com"), filter)

        @Suppress("UNCHECKED_CAST")
        val sniffer = doc["sniffer"] as Map<String, Any?>
        assertEquals(true, sniffer["enable"])
        assertTrue(sniffer.containsKey("sniff"))

        @Suppress("UNCHECKED_CAST")
        val rules = doc["rules"] as List<String>
        assertEquals(
            listOf(
                "DOMAIN-SUFFIX,openai.com,PROXY",
                "DOMAIN-SUFFIX,google.com,PROXY",
                "IP-CIDR,10.0.0.0/8,DIRECT,no-resolve",
                "MATCH,DIRECT"
            ),
            rules
        )

        @Suppress("UNCHECKED_CAST")
        val hosts = doc["hosts"] as Map<String, String>
        assertEquals("192.168.1.10", hosts["nas.local"])
    }

    @Test
    fun rawYamlDeepMergesAndTakesPriorityOverVisualOverrides() {
        val cfg = MihomoOverrideConfig(enabled = true, logLevel = "warning")
        val raw = """
            log-level: debug
            dns:
              prefer-h3: true
            prepend-rules:
              - DOMAIN,priority.test,PROXY
            append-rules:
              - DOMAIN-SUFFIX,corp.internal,DIRECT
            append-fake-ip-filter:
              - "+.stun.*.*"
        """.trimIndent()

        val mergedText = YamlOverrideEngine.merge(baseYaml, cfg, raw).getOrThrow()
        @Suppress("UNCHECKED_CAST")
        val doc = Yaml().load<Map<String, Any?>>(mergedText)
        assertEquals("debug", doc["log-level"])

        @Suppress("UNCHECKED_CAST")
        val dns = doc["dns"] as Map<String, Any?>
        assertEquals(true, dns["prefer-h3"])
        assertEquals("0.0.0.0:1053", dns["listen"]) // preserved from base!
        @Suppress("UNCHECKED_CAST")
        val filter = dns["fake-ip-filter"] as List<String>
        assertTrue(filter.contains("*.lan"))
        assertTrue(filter.contains("+.stun.*.*"))

        @Suppress("UNCHECKED_CAST")
        val rules = doc["rules"] as List<String>
        assertEquals("DOMAIN,priority.test,PROXY", rules.first())
        assertEquals("DOMAIN-SUFFIX,corp.internal,DIRECT", rules[rules.lastIndex - 1])
        assertEquals("MATCH,DIRECT", rules.last())
    }

    @Test
    fun invalidOverrideYamlReportsLineNumber() {
        val bad = "dns:\n  enable: [unclosed"
        val res = YamlOverrideEngine.validateOverrideSyntax(bad)
        assertFalse(res.isSuccess)
        assertTrue(res.exceptionOrNull()?.message.orEmpty().contains("line"))
    }
}
