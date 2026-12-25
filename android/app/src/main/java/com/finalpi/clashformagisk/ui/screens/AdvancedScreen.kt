package com.finalpi.clashformagisk.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Troubleshoot
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.HotspotProxyConfig
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.data.ToastTone
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.OverrideUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.AppSheetDragHandle
import com.finalpi.clashformagisk.ui.components.AppSheetShape
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.ConnectedButtonGroup
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.PredictiveBackContainer
import com.finalpi.clashformagisk.ui.components.ScrollAwareTopBarDivider
import com.finalpi.clashformagisk.ui.components.SheetToastPortal
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import com.finalpi.clashformagisk.ui.components.tactileClickable
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdvancedScreen(
    state: MainUiState,
    overrideStateFlow: StateFlow<OverrideUiState>,
    onToggleOverrideEnabled: (Boolean) -> Unit,
    onOpenOverrideEditor: () -> Unit,
    onSaveSettings: (ModuleSettings, Boolean) -> Unit,
    onSetAutoStartOnBoot: (Boolean) -> Unit,
    onLoadHotspotConfig: () -> Unit,
    onSaveHotspotConfig: (HotspotProxyConfig, Boolean) -> Unit,
    onClearFakeIpCache: () -> Unit,
    onCheckConfig: () -> Unit,
    onRunDiagnostics: () -> Unit,
    onShowToast: (String, ToastTone) -> Unit,
    onBack: () -> Unit
) {
    val overrideState by overrideStateFlow.collectAsStateWithLifecycle()
    val s = state.settings

    // Draft for core/iptables/cgroup settings that need apply/restart
    var quicEnabledDraft by remember(s.quicEnabled) { mutableStateOf(s.quicEnabled) }
    var tproxyPortDraft by remember(s.tproxyPort) { mutableStateOf(s.tproxyPort) }
    var redirPortDraft by remember(s.redirPort) { mutableStateOf(s.redirPort) }
    var memcgDraft by remember(s.cgroupMemcg) { mutableStateOf(s.cgroupMemcg) }
    var memcgLimitDraft by remember(s.memcgLimit) { mutableStateOf(s.memcgLimit) }
    var cpusetDraft by remember(s.cgroupCpuset) { mutableStateOf(s.cgroupCpuset) }
    var allowCpuDraft by remember(s.allowCpu) { mutableStateOf(s.allowCpu) }
    var blkioDraft by remember(s.cgroupBlkio) { mutableStateOf(s.cgroupBlkio) }
    var blkioWeightDraft by remember(s.blkioWeight) { mutableStateOf(s.blkioWeight) }

    var showPortsDialog by remember { mutableStateOf(false) }
    var showHotspotSheet by remember { mutableStateOf(false) }

    val isDirty = quicEnabledDraft != s.quicEnabled ||
        tproxyPortDraft != s.tproxyPort ||
        redirPortDraft != s.redirPort ||
        memcgDraft != s.cgroupMemcg ||
        memcgLimitDraft != s.memcgLimit ||
        cpusetDraft != s.cgroupCpuset ||
        allowCpuDraft != s.allowCpu ||
        blkioDraft != s.cgroupBlkio ||
        blkioWeightDraft != s.blkioWeight

    LaunchedEffect(Unit) {
        if (state.hasRoot && !state.hotspotLoaded) {
            onLoadHotspotConfig()
        }
    }

    if (showPortsDialog) {
        PortsEditDialog(
            initialTproxy = tproxyPortDraft,
            initialRedir = redirPortDraft,
            onDismiss = { showPortsDialog = false },
            onConfirm = { tp, rp ->
                tproxyPortDraft = tp
                redirPortDraft = rp
                showPortsDialog = false
            },
            onInvalid = { msg -> onShowToast(msg, ToastTone.WARNING) }
        )
    }

    if (showHotspotSheet) {
        HotspotProxySheet(
            config = state.hotspotConfig,
            mihomoRunning = state.status.running,
            busy = state.busy,
            onDismiss = { showHotspotSheet = false },
            onSave = { updated ->
                showHotspotSheet = false
                onSaveHotspotConfig(updated, state.status.running)
            }
        )
    }

    val listState = rememberLazyListState()

    PredictiveBackContainer(onBack = onBack) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.title_advanced),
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
                ScrollAwareTopBarDivider(visible = listState.canScrollBackward)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = if (isDirty) 96.dp else 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Hero Card: Mihomo Config Override
                item(key = "__override_hero") {
                    val ov = overrideState.data
                    val enabled = ov.config.enabled
                    val yamlSuffix = if (ov.hasCustomYaml) stringResource(R.string.adv_override_on_yaml_suffix) else ""
                    val summary = if (enabled) {
                        stringResource(R.string.adv_override_on_summary, ov.config.activeFieldCount, yamlSuffix)
                    } else {
                        stringResource(R.string.adv_override_off_summary)
                    }
                    val heroBg by animateColorAsState(
                        targetValue = if (enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        animationSpec = AppMotion.effects(260),
                        label = "advHeroBg"
                    )
                    val heroBorderColor by animateColorAsState(
                        targetValue = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.44f)
                        else Color.Transparent,
                        animationSpec = AppMotion.effects(260),
                        label = "advHeroBorder"
                    )
                    val heroIconScale by animateFloatAsState(
                        targetValue = if (enabled) 1.08f else 1f,
                        animationSpec = AppMotion.expressiveBloom(),
                        label = "advHeroIconScale"
                    )
                    val glowTint = MaterialTheme.colorScheme.primary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = heroBg,
                        border = if (heroBorderColor.alpha > 0.01f) BorderStroke(1.1.dp, heroBorderColor) else specularCardBorder()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (enabled) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val c = Offset(size.width * 0.88f, size.height * 0.18f)
                                    val r = maxOf(size.width * 0.48f, size.height * 0.95f)
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(glowTint.copy(alpha = 0.16f), Color.Transparent),
                                            center = c,
                                            radius = r
                                        ),
                                        radius = r,
                                        center = c
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .graphicsLayer {
                                                scaleX = heroIconScale
                                                scaleY = heroIconScale
                                            }
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoFixHigh,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.adv_override_title),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (enabled) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = enabled,
                                        enabled = !overrideState.saving && !state.busy && state.hasRoot,
                                        onCheckedChange = onToggleOverrideEnabled
                                    )
                                }

                                FilledTonalButton(
                                    onClick = onOpenOverrideEditor,
                                    enabled = state.hasRoot,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(stringResource(R.string.adv_override_open_btn))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Network & Proxy Internals
                item(key = "__network_internals") {
                    val hotspotSub = if (state.hotspotConfig.enabled) {
                        stringResource(R.string.adv_hotspot_on_summary, state.hotspotConfig.allowInterfaces.size)
                    } else {
                        stringResource(R.string.adv_hotspot_off_summary)
                    }
                    TonalCard(cornerRadius = 26.dp) {
                        CardHeader(
                            title = stringResource(R.string.adv_section_network),
                            icon = Icons.Rounded.Router
                        )
                        Spacer(Modifier.height(6.dp))
                        SettingToggleRow(
                            title = stringResource(R.string.adv_block_quic),
                            subtitle = stringResource(R.string.adv_block_quic_desc),
                            checked = !quicEnabledDraft,
                            onCheckedChange = { blockQuic -> quicEnabledDraft = !blockQuic }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        SettingToggleRow(
                            title = stringResource(R.string.adv_autostart),
                            subtitle = stringResource(R.string.adv_autostart_desc),
                            checked = !state.status.manualMode,
                            onCheckedChange = onSetAutoStartOnBoot
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        AdvancedActionRow(
                            icon = Icons.Rounded.WifiTethering,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            title = stringResource(R.string.adv_hotspot_title),
                            subtitle = hotspotSub,
                            onClick = { showHotspotSheet = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        AdvancedActionRow(
                            icon = Icons.Rounded.Dns,
                            iconTint = MaterialTheme.colorScheme.tertiary,
                            title = stringResource(R.string.adv_ports_title),
                            subtitle = stringResource(R.string.adv_ports_summary, tproxyPortDraft, redirPortDraft),
                            onClick = { showPortsDialog = true }
                        )
                    }
                }

                // 3. Auto-Update Schedule Policy (instant save!)
                item(key = "__schedule") {
                    TonalCard(cornerRadius = 26.dp) {
                        CardHeader(
                            title = stringResource(R.string.adv_section_schedule),
                            icon = Icons.Rounded.Schedule,
                            iconTint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.adv_interval_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        ConnectedButtonGroup(
                            options = listOf(
                                ConnectedOption(6, stringResource(R.string.adv_interval_hours, 6)),
                                ConnectedOption(12, stringResource(R.string.adv_interval_hours, 12)),
                                ConnectedOption(24, stringResource(R.string.adv_interval_hours, 24))
                            ),
                            selected = s.autoUpdateIntervalHours,
                            onSelect = { hours ->
                                onSaveSettings(s.copy(autoUpdateIntervalHours = hours), false)
                            },
                            itemHeight = 40.dp
                        )
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        SettingToggleRow(
                            title = stringResource(R.string.adv_wifi_only),
                            subtitle = stringResource(R.string.adv_wifi_only_desc),
                            checked = s.autoUpdateWifiOnly,
                            onCheckedChange = { wifiOnly ->
                                onSaveSettings(s.copy(autoUpdateWifiOnly = wifiOnly), false)
                            }
                        )
                    }
                }

                // 4. Process Resource Limits (Cgroup v2/v1)
                item(key = "__cgroup") {
                    TonalCard(cornerRadius = 26.dp) {
                        CardHeader(
                            title = stringResource(R.string.adv_section_cgroup),
                            icon = Icons.Rounded.Memory,
                            iconTint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.height(6.dp))
                        SettingToggleRow(
                            title = stringResource(R.string.adv_cgroup_memcg),
                            subtitle = stringResource(R.string.adv_cgroup_memcg_desc),
                            checked = memcgDraft,
                            onCheckedChange = { memcgDraft = it }
                        )
                        AnimatedVisibility(
                            visible = memcgDraft,
                            enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                            exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                        ) {
                            Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("100M", "150M", "256M", "512M").forEach { preset ->
                                        val selected = memcgLimitDraft.equals(preset, ignoreCase = true)
                                        val chipBg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            animationSpec = AppMotion.effects(170),
                                            label = "memPresetBg"
                                        )
                                        val chipFg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            animationSpec = AppMotion.effects(170),
                                            label = "memPresetFg"
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .tactileClickable(pressedScale = 0.95f) { memcgLimitDraft = preset },
                                            shape = RoundedCornerShape(999.dp),
                                            color = chipBg
                                        ) {
                                            Text(
                                                text = preset,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = chipFg
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = memcgLimitDraft,
                                    onValueChange = { memcgLimitDraft = it.trim() },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        SettingToggleRow(
                            title = stringResource(R.string.adv_cgroup_cpuset),
                            subtitle = stringResource(R.string.adv_cgroup_cpuset_desc),
                            checked = cpusetDraft,
                            onCheckedChange = { cpusetDraft = it }
                        )
                        AnimatedVisibility(
                            visible = cpusetDraft,
                            enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                            exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                        ) {
                            OutlinedTextField(
                                value = allowCpuDraft,
                                onValueChange = { allowCpuDraft = it.trim() },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        SettingToggleRow(
                            title = stringResource(R.string.adv_cgroup_blkio),
                            subtitle = stringResource(R.string.adv_cgroup_blkio_desc),
                            checked = blkioDraft,
                            onCheckedChange = { blkioDraft = it }
                        )
                        AnimatedVisibility(
                            visible = blkioDraft,
                            enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                            exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                        ) {
                            OutlinedTextField(
                                value = blkioWeightDraft,
                                onValueChange = { blkioWeightDraft = it.filter(Char::isDigit) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            )
                        }
                    }
                }

                // 5. Maintenance & Diagnostics
                item(key = "__maintenance") {
                    TonalCard(cornerRadius = 26.dp) {
                        CardHeader(
                            title = stringResource(R.string.adv_section_tools),
                            icon = Icons.Rounded.Security
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onClearFakeIpCache,
                                enabled = !state.busy && state.hasRoot,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(stringResource(R.string.adv_clear_cache_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            FilledTonalButton(
                                onClick = onCheckConfig,
                                enabled = !state.busy && state.hasRoot,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(stringResource(R.string.adv_check_config_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onRunDiagnostics,
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Troubleshoot, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.adv_diagnostics_btn))
                        }
                    }
                }
            }

            // Single Smart Apply Bar for Core/Iptables/Cgroup changes
            AnimatedVisibility(
                visible = isDirty,
                enter = slideInVertically(AppMotion.defaultSpatial()) { it } + fadeIn(AppMotion.effects()),
                exit = slideOutVertically(AppMotion.defaultSpatial()) { it } + fadeOut(AppMotion.effects(140)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = specularCardBorder(accent = MaterialTheme.colorScheme.primary),
                    shadowElevation = 10.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        val willRestart = state.status.running
                        Button(
                            onClick = {
                                val next = state.settings.copy(
                                    quicEnabled = quicEnabledDraft,
                                    tproxyPort = tproxyPortDraft,
                                    redirPort = redirPortDraft,
                                    cgroupMemcg = memcgDraft,
                                    memcgLimit = memcgLimitDraft.ifBlank { "100M" },
                                    cgroupCpuset = cpusetDraft,
                                    allowCpu = allowCpuDraft,
                                    cgroupBlkio = blkioDraft,
                                    blkioWeight = blkioWeightDraft.ifBlank { "900" }
                                )
                                onSaveSettings(next, willRestart)
                            },
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                stringResource(
                                    if (willRestart) R.string.action_apply_changes else R.string.action_save_changes
                                )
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
private fun AdvancedActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .tactileClickable(pressedScale = 0.985f, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PortsEditDialog(
    initialTproxy: Int,
    initialRedir: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
    onInvalid: (String) -> Unit
) {
    var tpText by remember { mutableStateOf(initialTproxy.toString()) }
    var rpText by remember { mutableStateOf(initialRedir.toString()) }
    val invalidMsg = stringResource(R.string.adv_ports_invalid)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.adv_ports_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tpText,
                    onValueChange = { tpText = it.filter(Char::isDigit).take(5) },
                    label = { Text(stringResource(R.string.adv_ports_tproxy)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rpText,
                    onValueChange = { rpText = it.filter(Char::isDigit).take(5) },
                    label = { Text(stringResource(R.string.adv_ports_redir)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val tp = tpText.toIntOrNull()
                val rp = rpText.toIntOrNull()
                if (tp == null || rp == null || tp !in 1024..65535 || rp !in 1024..65535) {
                    onInvalid(invalidMsg)
                } else {
                    onConfirm(tp, rp)
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HotspotProxySheet(
    config: HotspotProxyConfig,
    mihomoRunning: Boolean,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (HotspotProxyConfig) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var allows by remember(config) { mutableStateOf(config.allowInterfaces) }
    var ignores by remember(config) { mutableStateOf(config.ignoreInterfaces) }
    var newAllow by remember { mutableStateOf("") }
    var newIgnore by remember { mutableStateOf("") }
    val defaults = remember { listOf("ap+", "swlan+", "wlan1", "wlan2", "rndis+", "ncm+", "eth+") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppSheetShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { AppSheetDragHandle() }
    ) {
        SheetToastPortal()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CardHeader(
                title = stringResource(R.string.adv_hotspot_title),
                icon = Icons.Rounded.WifiTethering
            )
            SettingToggleRow(
                title = stringResource(R.string.adv_hotspot_enable_switch),
                subtitle = stringResource(R.string.adv_hotspot_sheet_desc),
                checked = allows.isNotEmpty(),
                onCheckedChange = { enabled ->
                    allows = if (enabled) defaults else emptyList()
                }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

            Text(
                text = stringResource(R.string.adv_hotspot_allow_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allows.forEach { iface ->
                    InterfaceRemovableChip(iface) { allows = allows - iface }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newAllow,
                    onValueChange = { newAllow = it.trim() },
                    placeholder = { Text(stringResource(R.string.adv_hotspot_iface_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = {
                        if (newAllow.isNotBlank() && newAllow !in allows) {
                            allows = allows + newAllow
                            newAllow = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = stringResource(R.string.adv_hotspot_ignore_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ignores.forEach { iface ->
                    InterfaceRemovableChip(iface) { ignores = ignores - iface }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newIgnore,
                    onValueChange = { newIgnore = it.trim() },
                    placeholder = { Text(stringResource(R.string.adv_hotspot_iface_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = {
                        if (newIgnore.isNotBlank() && newIgnore !in ignores) {
                            ignores = ignores + newIgnore
                            newIgnore = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            Button(
                onClick = { onSave(HotspotProxyConfig(allowInterfaces = allows, ignoreInterfaces = ignores)) },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(if (mihomoRunning) R.string.action_apply_changes else R.string.action_save))
            }
        }
    }
}

@Composable
private fun InterfaceRemovableChip(label: String, onRemove: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .tactileClickable(pressedScale = 0.95f, onClick = onRemove),
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(start = 11.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Rounded.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
