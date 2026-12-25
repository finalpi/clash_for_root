package com.finalpi.clashformagisk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.CustomRuleEntry
import com.finalpi.clashformagisk.data.MihomoOverrideConfig
import com.finalpi.clashformagisk.data.OverrideStoreData
import com.finalpi.clashformagisk.ui.OverrideUiState
import com.finalpi.clashformagisk.ui.ProxyUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.ConnectedButtonGroup
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.PredictiveBackContainer
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import com.finalpi.clashformagisk.ui.components.tactileClickable
import kotlinx.coroutines.flow.StateFlow

private val COMMON_FAKE_IP_FILTERS = listOf(
    "*.lan",
    "*.local",
    "+.stun.*.*",
    "+.msftconnecttest.com",
    "+.msftncsi.com",
    "time.windows.com",
    "ntp.aliyun.com"
)

private val COMMON_SNIFF_SKIPS = listOf(
    "Mijia Cloud",
    "dlg.io.mi.com",
    "+.apple.com",
    "+.push.apple.com"
)

private const val SAMPLE_OVERRIDE_YAML = """# Clash for Root — Custom Merge YAML
# Supports deep map merge + prepend-rules / append-rules / append-fake-ip-filter
prepend-rules:
  - DOMAIN-SUFFIX,example.com,DIRECT
  - IP-CIDR,192.168.0.0/16,DIRECT,no-resolve

append-fake-ip-filter:
  - "+.stun.*.*"

dns:
  respect-rules: true

sniffer:
  enable: true
  force-dns-mapping: true
  parse-pure-ip: true
"""

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OverrideEditorScreen(
    overrideStateFlow: StateFlow<OverrideUiState>,
    proxyStateFlow: StateFlow<ProxyUiState>,
    newRuleId: () -> String,
    onSaveAndApply: (OverrideStoreData, onCompleted: () -> Unit) -> Unit,
    onPreviewMerged: (OverrideStoreData) -> Unit,
    onClearPreview: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val ovState by overrideStateFlow.collectAsStateWithLifecycle()
    val proxyState by proxyStateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var draftCfg by remember(ovState.data.config) { mutableStateOf(ovState.data.config) }
    var draftRawYaml by remember(ovState.data.rawYaml) { mutableStateOf(ovState.data.rawYaml) }
    var activeTab by remember { mutableIntStateOf(0) }

    // Text mirrors for numeric / multi-line fields to keep typing smooth
    var keepAliveText by remember(draftCfg.keepAliveInterval) {
        mutableStateOf(if (draftCfg.keepAliveInterval > 0) draftCfg.keepAliveInterval.toString() else "")
    }
    var mixedPortText by remember(draftCfg.mixedPort) {
        mutableStateOf(if (draftCfg.mixedPort > 0) draftCfg.mixedPort.toString() else "")
    }
    var ctrlPortText by remember(draftCfg.controllerPort) {
        mutableStateOf(if (draftCfg.controllerPort > 0) draftCfg.controllerPort.toString() else "")
    }
    var tunMtuText by remember(draftCfg.tunMtu) {
        mutableStateOf(if (draftCfg.tunMtu > 0) draftCfg.tunMtu.toString() else "")
    }
    var fakeIpText by remember(ovState.data.config) {
        mutableStateOf(ovState.data.config.fakeIpFilterAppend.joinToString("\n"))
    }
    var defaultNsText by remember(ovState.data.config) {
        mutableStateOf(ovState.data.config.dnsDefaultNameservers.joinToString("\n"))
    }
    var nsText by remember(ovState.data.config) {
        mutableStateOf(ovState.data.config.dnsNameservers.joinToString("\n"))
    }
    var fallbackNsText by remember(ovState.data.config) {
        mutableStateOf(ovState.data.config.dnsFallback.joinToString("\n"))
    }
    var sniffSkipText by remember(ovState.data.config) {
        mutableStateOf(ovState.data.config.snifferSkipDomains.joinToString("\n"))
    }

    var addRuleTargetPrepend by remember { mutableStateOf<Boolean?>(null) }
    var showAddHostDialog by remember { mutableStateOf(false) }

    fun buildDraftStore(): OverrideStoreData {
        val synced = draftCfg.copy(
            keepAliveInterval = keepAliveText.toIntOrNull()?.coerceIn(0, 3600) ?: 0,
            mixedPort = mixedPortText.toIntOrNull()?.takeIf { it in 1024..65535 } ?: 0,
            controllerPort = ctrlPortText.toIntOrNull()?.takeIf { it in 1024..65535 } ?: 0,
            tunMtu = tunMtuText.toIntOrNull()?.takeIf { it in 1280..9000 } ?: 0,
            fakeIpFilterAppend = fakeIpText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.distinct().toList(),
            dnsDefaultNameservers = defaultNsText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList(),
            dnsNameservers = nsText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList(),
            dnsFallback = fallbackNsText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList(),
            snifferSkipDomains = sniffSkipText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.distinct().toList()
        )
        return OverrideStoreData(config = synced, rawYaml = draftRawYaml)
    }

    addRuleTargetPrepend?.let { isPrepend ->
        val groupNames = remember(proxyState.overview.groups) {
            (listOf("DIRECT", "REJECT") + proxyState.overview.groups.map { it.name }).distinct()
        }
        AddCustomRuleDialog(
            policySuggestions = groupNames,
            onDismiss = { addRuleTargetPrepend = null },
            onConfirm = { ruleStr ->
                val entry = CustomRuleEntry(id = newRuleId(), rule = ruleStr, enabled = true)
                draftCfg = if (isPrepend) {
                    draftCfg.copy(prependRules = draftCfg.prependRules + entry)
                } else {
                    draftCfg.copy(appendRules = draftCfg.appendRules + entry)
                }
                addRuleTargetPrepend = null
            }
        )
    }

    if (showAddHostDialog) {
        AddHostDialog(
            onDismiss = { showAddHostDialog = false },
            onConfirm = { domain, ip ->
                val next = LinkedHashMap(draftCfg.customHosts)
                next[domain] = ip
                draftCfg = draftCfg.copy(customHosts = next)
                showAddHostDialog = false
            }
        )
    }

    ovState.previewYaml?.let { yamlText ->
        val copiedMsg = stringResource(R.string.config_copied)
        MergedPreviewDialog(
            yamlText = yamlText,
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("merged_config.yaml", yamlText))
                onShowMessage(copiedMsg)
            },
            onDismiss = onClearPreview
        )
    }

    PredictiveBackContainer(onBack = onBack) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_override_editor),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onPreviewMerged(buildDraftStore()) },
                            enabled = !ovState.saving && !ovState.previewLoading,
                            modifier = Modifier
                                .weight(0.95f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            if (ovState.previewLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(5.dp))
                            Text(stringResource(R.string.override_preview_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                onSaveAndApply(buildDraftStore()) { onBack() }
                            },
                            enabled = !ovState.saving,
                            modifier = Modifier
                                .weight(1.15f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (ovState.saving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(stringResource(R.string.override_save_apply_btn), maxLines = 1)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Master Override Switch Strip
            TonalCard(
                cornerRadius = 20.dp,
                contentPadding = 12.dp,
                border = specularCardBorder(accent = if (draftCfg.enabled) MaterialTheme.colorScheme.primary else null)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.override_master_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.override_master_desc),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draftCfg.enabled,
                        onCheckedChange = { draftCfg = draftCfg.copy(enabled = it) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 4-Section Physics-Driven Sliding Capsule Tab Bar
            SlidingPillTabs(
                options = listOf(
                    ConnectedOption(0, stringResource(R.string.override_tab_general)),
                    ConnectedOption(1, stringResource(R.string.override_tab_dns)),
                    ConnectedOption(2, stringResource(R.string.override_tab_rules)),
                    ConnectedOption(3, stringResource(R.string.override_tab_yaml))
                ),
                selected = activeTab,
                onSelect = { activeTab = it },
                height = 41.dp,
                cornerRadius = 15.dp
            )

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    AppMotion.sharedAxisX(forward = targetState >= initialState, slideFraction = 0.06f, durationMillis = 220)
                },
                label = "overrideTabContent",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    0 -> GeneralOverrideTab(
                        cfg = draftCfg,
                        onChange = { draftCfg = it },
                        keepAliveText = keepAliveText,
                        onKeepAliveChange = { keepAliveText = it },
                        mixedPortText = mixedPortText,
                        onMixedPortChange = { mixedPortText = it },
                        ctrlPortText = ctrlPortText,
                        onCtrlPortChange = { ctrlPortText = it },
                        tunMtuText = tunMtuText,
                        onTunMtuChange = { tunMtuText = it }
                    )
                    1 -> DnsSnifferOverrideTab(
                        cfg = draftCfg,
                        onChange = { draftCfg = it },
                        fakeIpText = fakeIpText,
                        onFakeIpChange = { fakeIpText = it },
                        defaultNsText = defaultNsText,
                        onDefaultNsChange = { defaultNsText = it },
                        nsText = nsText,
                        onNsChange = { nsText = it },
                        fallbackNsText = fallbackNsText,
                        onFallbackNsChange = { fallbackNsText = it },
                        sniffSkipText = sniffSkipText,
                        onSniffSkipChange = { sniffSkipText = it }
                    )
                    2 -> RulesHostsOverrideTab(
                        cfg = draftCfg,
                        onChange = { draftCfg = it },
                        onOpenAddRule = { isPrepend -> addRuleTargetPrepend = isPrepend },
                        onOpenAddHost = { showAddHostDialog = true }
                    )
                    else -> RawYamlOverrideTab(
                        rawYaml = draftRawYaml,
                        onChange = { draftRawYaml = it }
                    )
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeneralOverrideTab(
    cfg: MihomoOverrideConfig,
    onChange: (MihomoOverrideConfig) -> Unit,
    keepAliveText: String,
    onKeepAliveChange: (String) -> Unit,
    mixedPortText: String,
    onMixedPortChange: (String) -> Unit,
    ctrlPortText: String,
    onCtrlPortChange: (String) -> Unit,
    tunMtuText: String,
    onTunMtuChange: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "perf") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(title = stringResource(R.string.override_sec_perf), icon = Icons.Rounded.Speed)
                Spacer(Modifier.height(10.dp))
                TriStateRow(
                    title = stringResource(R.string.override_unified_delay),
                    subtitle = stringResource(R.string.override_unified_delay_desc),
                    value = cfg.unifiedDelay,
                    onChange = { onChange(cfg.copy(unifiedDelay = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_tcp_concurrent),
                    subtitle = stringResource(R.string.override_tcp_concurrent_desc),
                    value = cfg.tcpConcurrent,
                    onChange = { onChange(cfg.copy(tcpConcurrent = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_find_process),
                    options = listOf("" to stringResource(R.string.override_tri_follow), "strict" to "strict", "always" to "always", "off" to "off"),
                    selected = cfg.findProcessMode,
                    onSelect = { onChange(cfg.copy(findProcessMode = it)) }
                )
                Spacer(Modifier.height(10.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_fingerprint),
                    options = listOf(
                        "" to stringResource(R.string.override_tri_follow),
                        "chrome" to "chrome",
                        "firefox" to "firefox",
                        "safari" to "safari",
                        "ios" to "ios",
                        "random" to "random"
                    ),
                    selected = cfg.globalClientFingerprint,
                    onSelect = { onChange(cfg.copy(globalClientFingerprint = it)) }
                )
            }
        }

        item(key = "geo") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(
                    title = stringResource(R.string.override_sec_geo),
                    icon = Icons.Rounded.Memory,
                    iconTint = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(10.dp))
                TriStateRow(
                    title = stringResource(R.string.override_geodata_mode),
                    subtitle = stringResource(R.string.override_geodata_mode_desc),
                    value = cfg.geodataMode,
                    onChange = { onChange(cfg.copy(geodataMode = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_geodata_loader),
                    options = listOf(
                        "" to stringResource(R.string.override_tri_follow),
                        "memconservative" to "memconservative",
                        "standard" to "standard"
                    ),
                    selected = cfg.geodataLoader,
                    onSelect = { onChange(cfg.copy(geodataLoader = it)) }
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_store_selected),
                    subtitle = stringResource(R.string.override_store_selected_desc),
                    value = cfg.storeSelected,
                    onChange = { onChange(cfg.copy(storeSelected = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_store_fakeip),
                    subtitle = stringResource(R.string.override_store_fakeip_desc),
                    value = cfg.storeFakeIp,
                    onChange = { onChange(cfg.copy(storeFakeIp = it)) }
                )
            }
        }

        item(key = "tun") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(
                    title = stringResource(R.string.override_sec_tun),
                    icon = Icons.Rounded.Router,
                    iconTint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(10.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_tun_stack),
                    options = listOf(
                        "" to stringResource(R.string.override_tri_follow),
                        "mixed" to "mixed",
                        "system" to "system",
                        "gvisor" to "gvisor"
                    ),
                    selected = cfg.tunStack,
                    onSelect = { onChange(cfg.copy(tunStack = it)) }
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_tun_strict),
                    subtitle = stringResource(R.string.override_tun_strict_desc),
                    value = cfg.tunStrictRoute,
                    onChange = { onChange(cfg.copy(tunStrictRoute = it)) }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tunMtuText,
                    onValueChange = { onTunMtuChange(it.filter(Char::isDigit).take(4)) },
                    label = { Text(stringResource(R.string.override_tun_mtu)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item(key = "misc") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(title = stringResource(R.string.override_sec_misc), icon = Icons.Rounded.Tune)
                Spacer(Modifier.height(10.dp))
                TriStateRow(
                    title = stringResource(R.string.override_allow_lan),
                    subtitle = null,
                    value = cfg.allowLan,
                    onChange = { onChange(cfg.copy(allowLan = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_log_level),
                    options = listOf(
                        "" to stringResource(R.string.override_tri_follow),
                        "silent" to "silent",
                        "error" to "error",
                        "warning" to "warning",
                        "info" to "info",
                        "debug" to "debug"
                    ),
                    selected = cfg.logLevel,
                    onSelect = { onChange(cfg.copy(logLevel = it)) }
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = keepAliveText,
                    onValueChange = { onKeepAliveChange(it.filter(Char::isDigit).take(4)) },
                    label = { Text(stringResource(R.string.override_keep_alive)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = mixedPortText,
                    onValueChange = { onMixedPortChange(it.filter(Char::isDigit).take(5)) },
                    label = { Text(stringResource(R.string.override_mixed_port)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ctrlPortText,
                    onValueChange = { onCtrlPortChange(it.filter(Char::isDigit).take(5)) },
                    label = { Text(stringResource(R.string.override_ctrl_port)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = cfg.controllerSecret,
                    onValueChange = { onChange(cfg.copy(controllerSecret = it.trim())) },
                    label = { Text(stringResource(R.string.override_ctrl_secret)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DnsSnifferOverrideTab(
    cfg: MihomoOverrideConfig,
    onChange: (MihomoOverrideConfig) -> Unit,
    fakeIpText: String,
    onFakeIpChange: (String) -> Unit,
    defaultNsText: String,
    onDefaultNsChange: (String) -> Unit,
    nsText: String,
    onNsChange: (String) -> Unit,
    fallbackNsText: String,
    onFallbackNsChange: (String) -> Unit,
    sniffSkipText: String,
    onSniffSkipChange: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "dns") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(
                    title = stringResource(R.string.override_sec_dns),
                    icon = Icons.Rounded.Dns,
                    trailing = {
                        TextButton(
                            onClick = {
                                onDefaultNsChange("223.5.5.5\n119.29.29.29")
                                onNsChange("https://dns.alidns.com/dns-query\nhttps://doh.pub/dns-query")
                                onFallbackNsChange("https://1.1.1.1/dns-query\nhttps://8.8.8.8/dns-query")
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(stringResource(R.string.override_dns_fill_cn_doh), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_dns_mode),
                    options = listOf(
                        "" to stringResource(R.string.override_tri_follow),
                        "fake-ip" to "fake-ip",
                        "redir-host" to "redir-host"
                    ),
                    selected = cfg.dnsEnhancedMode,
                    onSelect = { onChange(cfg.copy(dnsEnhancedMode = it)) }
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_dns_respect_rules),
                    subtitle = stringResource(R.string.override_dns_respect_rules_desc),
                    value = cfg.dnsRespectRules,
                    onChange = { onChange(cfg.copy(dnsRespectRules = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_dns_prefer_h3),
                    subtitle = null,
                    value = cfg.dnsPreferH3,
                    onChange = { onChange(cfg.copy(dnsPreferH3 = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_dns_use_hosts),
                    subtitle = null,
                    value = cfg.dnsUseHosts,
                    onChange = { onChange(cfg.copy(dnsUseHosts = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(Modifier.height(8.dp))
                ChoiceChipsField(
                    label = stringResource(R.string.override_dns_cache_algo),
                    options = listOf("" to stringResource(R.string.override_tri_follow), "lru" to "lru", "arc" to "arc"),
                    selected = cfg.dnsCacheAlgorithm,
                    onSelect = { onChange(cfg.copy(dnsCacheAlgorithm = it)) }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.override_fakeip_presets),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val existingLines = fakeIpText.lineSequence().map { it.trim() }.toSet()
                    COMMON_FAKE_IP_FILTERS.forEach { domain ->
                        val added = domain in existingLines
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .tactileClickable(pressedScale = 0.95f) {
                                    val lines = fakeIpText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
                                    if (added) lines.remove(domain) else lines.add(domain)
                                    onFakeIpChange(lines.joinToString("\n"))
                                },
                            shape = RoundedCornerShape(999.dp),
                            color = if (added) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = (if (added) "✓ " else "+ ") + domain,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (added) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = fakeIpText,
                    onValueChange = onFakeIpChange,
                    label = { Text(stringResource(R.string.override_fakeip_filter)) },
                    minLines = 2,
                    maxLines = 5,
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = defaultNsText,
                    onValueChange = onDefaultNsChange,
                    label = { Text(stringResource(R.string.override_dns_default_ns)) },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nsText,
                    onValueChange = onNsChange,
                    label = { Text(stringResource(R.string.override_dns_ns)) },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = fallbackNsText,
                    onValueChange = onFallbackNsChange,
                    label = { Text(stringResource(R.string.override_dns_fallback)) },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item(key = "sniffer") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(
                    title = stringResource(R.string.override_sec_sniffer),
                    icon = Icons.Rounded.Radar,
                    iconTint = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(10.dp))
                TriStateRow(
                    title = stringResource(R.string.override_sniffer_enable),
                    subtitle = stringResource(R.string.override_sniffer_enable_desc),
                    value = cfg.snifferEnable,
                    onChange = { onChange(cfg.copy(snifferEnable = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_sniffer_force_dns),
                    subtitle = null,
                    value = cfg.snifferForceDnsMapping,
                    onChange = { onChange(cfg.copy(snifferForceDnsMapping = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_sniffer_pure_ip),
                    subtitle = null,
                    value = cfg.snifferParsePureIp,
                    onChange = { onChange(cfg.copy(snifferParsePureIp = it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                TriStateRow(
                    title = stringResource(R.string.override_sniffer_dest),
                    subtitle = null,
                    value = cfg.snifferOverrideDestination,
                    onChange = { onChange(cfg.copy(snifferOverrideDestination = it)) }
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val existing = sniffSkipText.lineSequence().map { it.trim() }.toSet()
                    COMMON_SNIFF_SKIPS.forEach { domain ->
                        val added = domain in existing
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .tactileClickable(pressedScale = 0.95f) {
                                    val lines = sniffSkipText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
                                    if (added) lines.remove(domain) else lines.add(domain)
                                    onSniffSkipChange(lines.joinToString("\n"))
                                },
                            shape = RoundedCornerShape(999.dp),
                            color = if (added) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = (if (added) "✓ " else "+ ") + domain,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (added) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = sniffSkipText,
                    onValueChange = onSniffSkipChange,
                    label = { Text(stringResource(R.string.override_sniffer_skip)) },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RulesHostsOverrideTab(
    cfg: MihomoOverrideConfig,
    onChange: (MihomoOverrideConfig) -> Unit,
    onOpenAddRule: (isPrepend: Boolean) -> Unit,
    onOpenAddHost: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "prepend") {
            RuleListCard(
                title = stringResource(R.string.override_rules_prepend),
                subtitle = stringResource(R.string.override_rules_prepend_desc),
                rules = cfg.prependRules,
                onAdd = { onOpenAddRule(true) },
                onUpdate = { onChange(cfg.copy(prependRules = it)) }
            )
        }
        item(key = "append") {
            RuleListCard(
                title = stringResource(R.string.override_rules_append),
                subtitle = stringResource(R.string.override_rules_append_desc),
                rules = cfg.appendRules,
                onAdd = { onOpenAddRule(false) },
                onUpdate = { onChange(cfg.copy(appendRules = it)) }
            )
        }
        item(key = "hosts") {
            TonalCard(cornerRadius = 24.dp) {
                CardHeader(
                    title = stringResource(R.string.override_hosts_title),
                    icon = Icons.Rounded.Language,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    trailing = {
                        FilledTonalButton(
                            onClick = onOpenAddHost,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_add), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.override_hosts_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                if (cfg.customHosts.isEmpty()) {
                    Text(
                        text = stringResource(R.string.override_hosts_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cfg.customHosts.entries.forEach { (domain, ip) ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = domain,
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = ip,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val next = LinkedHashMap(cfg.customHosts)
                                            next.remove(domain)
                                            onChange(cfg.copy(customHosts = next))
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleListCard(
    title: String,
    subtitle: String,
    rules: List<CustomRuleEntry>,
    onAdd: () -> Unit,
    onUpdate: (List<CustomRuleEntry>) -> Unit
) {
    TonalCard(cornerRadius = 24.dp) {
        CardHeader(
            title = title,
            icon = Icons.AutoMirrored.Rounded.AltRoute,
            trailing = {
                FilledTonalButton(
                    onClick = onAdd,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add), style = MaterialTheme.typography.labelMedium)
                }
            }
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        if (rules.isEmpty()) {
            Text(
                text = stringResource(R.string.override_rules_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rules.forEachIndexed { idx, entry ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = entry.enabled,
                                onCheckedChange = { chk ->
                                    onUpdate(rules.map { if (it.id == entry.id) it.copy(enabled = chk) else it })
                                }
                            )
                            Text(
                                text = entry.rule,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = if (entry.enabled) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (idx > 0) {
                                IconButton(
                                    onClick = {
                                        val m = rules.toMutableList()
                                        val item = m.removeAt(idx)
                                        m.add(idx - 1, item)
                                        onUpdate(m)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (idx < rules.lastIndex) {
                                IconButton(
                                    onClick = {
                                        val m = rules.toMutableList()
                                        val item = m.removeAt(idx)
                                        m.add(idx + 1, item)
                                        onUpdate(m)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            IconButton(
                                onClick = { onUpdate(rules.filterNot { it.id == entry.id }) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RawYamlOverrideTab(
    rawYaml: String,
    onChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TonalCard(cornerRadius = 24.dp) {
            CardHeader(
                title = stringResource(R.string.override_yaml_title),
                icon = Icons.Rounded.Code
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.override_yaml_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = {
                        onChange(
                            if (rawYaml.isBlank()) SAMPLE_OVERRIDE_YAML
                            else rawYaml.trimEnd() + "\n\n" + SAMPLE_OVERRIDE_YAML
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(stringResource(R.string.override_yaml_template_btn), style = MaterialTheme.typography.labelMedium)
                }
                if (rawYaml.isNotBlank()) {
                    TextButton(onClick = { onChange("") }) {
                        Text(stringResource(R.string.action_clear))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = rawYaml,
                onValueChange = onChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.override_yaml_placeholder),
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    )
                },
                minLines = 14,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TriStateRow(
    title: String,
    subtitle: String?,
    value: Boolean?,
    onChange: (Boolean?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        ConnectedButtonGroup(
            options = listOf(
                ConnectedOption(0, stringResource(R.string.override_tri_follow)),
                ConnectedOption(1, stringResource(R.string.override_tri_on)),
                ConnectedOption(2, stringResource(R.string.override_tri_off))
            ),
            selected = when (value) {
                null -> 0
                true -> 1
                false -> 2
            },
            onSelect = { idx ->
                onChange(
                    when (idx) {
                        1 -> true
                        2 -> false
                        else -> null
                    }
                )
            },
            outerRadius = 12.dp,
            innerRadius = 4.dp,
            itemHeight = 34.dp
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceChipsField(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { (key, title) ->
                val isSelected = selected == key
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    animationSpec = AppMotion.effects(160),
                    label = "ovChipBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = AppMotion.effects(160),
                    label = "ovChipFg"
                )
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .tactileClickable(pressedScale = 0.95f) { onSelect(key) },
                    shape = RoundedCornerShape(999.dp),
                    color = bg
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = fg
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCustomRuleDialog(
    policySuggestions: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val ruleTypes = listOf("DOMAIN-SUFFIX", "DOMAIN", "DOMAIN-KEYWORD", "IP-CIDR", "PROCESS-NAME", "GEOSITE", "GEOIP")
    var selectedType by remember { mutableStateOf("DOMAIN-SUFFIX") }
    var valueText by remember { mutableStateOf("") }
    var policyText by remember { mutableStateOf("DIRECT") }
    var noResolve by remember { mutableStateOf(false) }
    val isIpRule = selectedType == "IP-CIDR" || selectedType == "GEOIP"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.override_rule_add_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChoiceChipsField(
                    label = stringResource(R.string.override_rule_type),
                    options = ruleTypes.map { it to it },
                    selected = selectedType,
                    onSelect = {
                        selectedType = it
                        noResolve = it == "IP-CIDR" || it == "GEOIP"
                    }
                )
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it.trim() },
                    label = { Text(stringResource(R.string.override_rule_value)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = policyText,
                    onValueChange = { policyText = it.trim() },
                    label = { Text(stringResource(R.string.override_rule_policy)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    policySuggestions.take(8).forEach { target ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .tactileClickable(pressedScale = 0.95f) { policyText = target },
                            shape = RoundedCornerShape(999.dp),
                            color = if (policyText == target) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = target,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (policyText == target) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (isIpRule) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = noResolve, onCheckedChange = { noResolve = it })
                        Text(
                            text = stringResource(R.string.override_rule_no_resolve),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = valueText.trim()
                    val p = policyText.trim().ifBlank { "DIRECT" }
                    if (v.isNotEmpty()) {
                        val suffix = if (isIpRule && noResolve) ",no-resolve" else ""
                        onConfirm("$selectedType,$v,$p$suffix")
                    }
                },
                enabled = valueText.isNotBlank()
            ) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun AddHostDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var domain by remember { mutableStateOf("") }
    var ip by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.override_hosts_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it.trim() },
                    label = { Text(stringResource(R.string.override_host_domain)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ip,
                    onValueChange = { ip = it.trim() },
                    label = { Text(stringResource(R.string.override_host_ip)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (domain.isNotBlank() && ip.isNotBlank()) onConfirm(domain, ip) },
                enabled = domain.isNotBlank() && ip.isNotBlank()
            ) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun MergedPreviewDialog(
    yamlText: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.override_preview_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row {
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.action_copy))
                        }
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(R.string.action_close))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = yamlText,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            lineHeight = 16.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
