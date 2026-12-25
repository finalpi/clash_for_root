package com.finalpi.clashformagisk.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.AccentPreset
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.data.ThemeMode
import com.finalpi.clashformagisk.data.ThemePrefs
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.OverrideUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import com.finalpi.clashformagisk.ui.components.tactileClickable
import com.finalpi.clashformagisk.ui.theme.AppColors
import kotlinx.coroutines.flow.StateFlow

private enum class WifiBehavior {
    ALWAYS_ON,
    ALWAYS_PAUSE,
    EXCLUDE_SELECTED,
    ONLY_SELECTED
}

private fun ModuleSettings.toWifiBehavior(): WifiBehavior = when {
    !useModuleOnWifi -> WifiBehavior.ALWAYS_PAUSE
    !useSsidMatching -> WifiBehavior.ALWAYS_ON
    useWifiListMode == "whitelist" -> WifiBehavior.ONLY_SELECTED
    else -> WifiBehavior.EXCLUDE_SELECTED
}

private fun ModuleSettings.withWifiBehavior(behavior: WifiBehavior): ModuleSettings = when (behavior) {
    WifiBehavior.ALWAYS_ON -> copy(useModuleOnWifi = true, useSsidMatching = false)
    WifiBehavior.ALWAYS_PAUSE -> copy(useModuleOnWifi = false, useSsidMatching = false)
    WifiBehavior.EXCLUDE_SELECTED -> copy(useModuleOnWifi = true, useSsidMatching = true, useWifiListMode = "blacklist")
    WifiBehavior.ONLY_SELECTED -> copy(useModuleOnWifi = true, useSsidMatching = true, useWifiListMode = "whitelist")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    themePrefs: ThemePrefs,
    overrideStateFlow: StateFlow<OverrideUiState>,
    listState: LazyListState = rememberLazyListState(),
    bottomContentPadding: Dp = 28.dp,
    onSaveSettings: (ModuleSettings, Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onOpenKernelSheet: () -> Unit,
    onOpenAppFilter: () -> Unit,
    onOpenWifiRules: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenAdvanced: () -> Unit
) {
    val overrideState by overrideStateFlow.collectAsStateWithLifecycle()
    // Only network core settings (networkMode / ipv6 / dnsHijack) require Mihomo rule reload.
    // Appearance & Wi-Fi automation save immediately with zero restart needed!
    var netModeDraft by remember(state.settings.networkMode) { mutableStateOf(state.settings.networkMode) }
    var ipv6Draft by remember(state.settings.ipv6) { mutableStateOf(state.settings.ipv6) }
    var dnsHijackDraft by remember(state.settings.dnsHijack) { mutableStateOf(state.settings.dnsHijack) }
    val isLegacyMode = netModeDraft != "tproxy" && netModeDraft != "tun"
    var showLegacyModes by remember(isLegacyMode) { mutableStateOf(isLegacyMode) }

    val isNetworkDirty = netModeDraft != state.settings.networkMode ||
        ipv6Draft != state.settings.ipv6 ||
        dnsHijackDraft != state.settings.dnsHijack

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (isNetworkDirty) bottomContentPadding + 82.dp else bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "__title") {
                Text(
                    text = stringResource(R.string.title_settings),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Tools Card
            item(key = "__tools") {
                TonalCard(cornerRadius = 26.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_tools),
                        icon = Icons.Rounded.Build
                    )
                    Spacer(Modifier.height(8.dp))
                    ToolEntryRow(
                        icon = Icons.Rounded.Apps,
                        title = stringResource(R.string.tool_app_filter),
                        subtitle = stringResource(R.string.tool_app_filter_desc),
                        onClick = onOpenAppFilter
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ToolEntryRow(
                        icon = Icons.Rounded.Memory,
                        title = stringResource(R.string.tool_kernel),
                        subtitle = state.kernelInfo.current.ifBlank { stringResource(R.string.tool_kernel_desc) },
                        badgeText = if (state.kernelInfo.updateAvailable) stringResource(R.string.kernel_update_available) else null,
                        badgeTint = MaterialTheme.colorScheme.tertiary,
                        onClick = onOpenKernelSheet
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ToolEntryRow(
                        icon = Icons.Rounded.Dashboard,
                        title = stringResource(R.string.tool_dashboard),
                        subtitle = stringResource(R.string.tool_dashboard_desc),
                        onClick = onOpenDashboard
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ToolEntryRow(
                        icon = Icons.Rounded.Terminal,
                        title = stringResource(R.string.tool_logs),
                        subtitle = stringResource(R.string.tool_logs_desc),
                        onClick = onOpenLogs
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ToolEntryRow(
                        icon = Icons.Rounded.AutoFixHigh,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        title = stringResource(R.string.tool_advanced),
                        subtitle = stringResource(R.string.tool_advanced_desc),
                        badgeText = if (overrideState.data.config.enabled) stringResource(R.string.settings_override_on_badge) else null,
                        badgeTint = MaterialTheme.colorScheme.primary,
                        onClick = onOpenAdvanced
                    )
                }
            }

            // Appearance Card (M3 Expressive Connected Theme Switch + Dynamic Color)
            item(key = "__appearance") {
                TonalCard(cornerRadius = 26.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_appearance),
                        icon = Icons.Rounded.Palette,
                        iconTint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(12.dp))
                    SlidingPillTabs(
                        options = listOf(
                            ConnectedOption(ThemeMode.SYSTEM, stringResource(R.string.theme_system), Icons.Rounded.PhoneAndroid),
                            ConnectedOption(ThemeMode.DARK, stringResource(R.string.theme_dark), Icons.Rounded.DarkMode),
                            ConnectedOption(ThemeMode.LIGHT, stringResource(R.string.theme_light), Icons.Rounded.LightMode)
                        ),
                        selected = themePrefs.themeMode,
                        onSelect = onSetThemeMode,
                        height = 42.dp,
                        cornerRadius = 15.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        SettingToggleRow(
                            title = stringResource(R.string.pref_dynamic_color),
                            subtitle = stringResource(R.string.pref_dynamic_color_desc),
                            checked = themePrefs.dynamicColor,
                            onCheckedChange = onSetDynamicColor
                        )
                    }
                    AnimatedVisibility(
                        visible = !themePrefs.dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S,
                        enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                        exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                    ) {
                        val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.pref_accent_color),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(themePrefs.accentPreset.labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AccentPreset.entries.forEach { preset ->
                                    val selected = themePrefs.accentPreset == preset
                                    val swatch = AppColors.swatchColor(preset, isDarkSurface)
                                    val ringBorder by animateColorAsState(
                                        targetValue = if (selected) swatch else Color.Transparent,
                                        animationSpec = AppMotion.effects(180),
                                        label = "accentRing"
                                    )
                                    val orbScale by animateFloatAsState(
                                        targetValue = if (selected) 1.12f else 1f,
                                        animationSpec = AppMotion.expressiveBloom(),
                                        label = "accentOrbScale"
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .tactileClickable(pressedScale = 0.94f) { onSetAccentPreset(preset) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) swatch.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = if (ringBorder.alpha > 0.01f) BorderStroke(1.3.dp, ringBorder) else null
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .graphicsLayer {
                                                        scaleX = orbScale
                                                        scaleY = orbScale
                                                    }
                                                    .clip(CircleShape)
                                                    .background(swatch),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                androidx.compose.animation.AnimatedVisibility(
                                                    visible = selected,
                                                    enter = scaleIn(AppMotion.expressiveBloom(), initialScale = 0.4f) + fadeIn(AppMotion.effects(140)),
                                                    exit = scaleOut(AppMotion.fastSpatial(), targetScale = 0.4f) + fadeOut(AppMotion.effects(100))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = stringResource(preset.labelRes),
                                                        tint = if (isDarkSurface) Color(0xFF0A0F14) else Color.White,
                                                        modifier = Modifier.size(14.dp)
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

            // Network Mode (TProxy / TUN first + collapsible legacy modes + plain-language hint), IPv6 & DNS
            item(key = "__network") {
                val modeDescRes = when (netModeDraft) {
                    "tun" -> R.string.net_mode_desc_tun
                    "redirect" -> R.string.net_mode_desc_redirect
                    "mixed" -> R.string.net_mode_desc_mixed
                    "enhance" -> R.string.net_mode_desc_enhance
                    else -> R.string.net_mode_desc_tproxy
                }
                TonalCard(cornerRadius = 26.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_network),
                        icon = Icons.Rounded.Lan,
                        trailing = {
                            TextButton(
                                onClick = { showLegacyModes = !showLegacyModes },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(if (showLegacyModes) R.string.net_mode_less else R.string.net_mode_more),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Icon(
                                    imageVector = if (showLegacyModes) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    SlidingPillTabs(
                        options = listOf(
                            ConnectedOption("tproxy", stringResource(R.string.net_mode_tproxy_label)),
                            ConnectedOption("tun", stringResource(R.string.net_mode_tun_label))
                        ),
                        selected = if (netModeDraft == "tproxy" || netModeDraft == "tun") netModeDraft else "",
                        onSelect = { netModeDraft = it },
                        height = 42.dp,
                        cornerRadius = 15.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        frostedIndicator = netModeDraft != "tproxy" && netModeDraft != "tun"
                    )

                    AnimatedVisibility(
                        visible = showLegacyModes,
                        enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                        exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                    ) {
                        Column {
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "redirect" to "Redirect",
                                    "mixed" to "Mixed",
                                    "enhance" to "Enhance"
                                ).forEach { (key, label) ->
                                    val selected = netModeDraft == key
                                    val bg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        animationSpec = AppMotion.effects(180),
                                        label = "legacyModeBg"
                                    )
                                    val fg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = AppMotion.effects(180),
                                        label = "legacyModeFg"
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .tactileClickable(pressedScale = 0.95f) { netModeDraft = key },
                                        shape = RoundedCornerShape(999.dp),
                                        color = bg
                                    ) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(AppMotion.defaultSpatial()),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        AnimatedContent(
                            targetState = modeDescRes,
                            transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 220) },
                            label = "netModeDesc"
                        ) { resId ->
                            Text(
                                text = stringResource(resId),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    SettingToggleRow(
                        title = stringResource(R.string.pref_ipv6),
                        subtitle = stringResource(R.string.pref_ipv6_desc),
                        checked = ipv6Draft,
                        onCheckedChange = { ipv6Draft = it }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    SettingToggleRow(
                        title = stringResource(R.string.pref_dns_hijack),
                        subtitle = stringResource(R.string.pref_dns_hijack_desc),
                        checked = dnsHijackDraft,
                        onCheckedChange = { dnsHijackDraft = it }
                    )
                }
            }

            // Intuitive Wi-Fi Automation Card: Mobile Data Toggle + 4-in-1 Wi-Fi Scene Cards (instant save!)
            item(key = "__wifi") {
                val s = state.settings
                val behavior = remember(s.useModuleOnWifi, s.useSsidMatching, s.useWifiListMode) {
                    s.toWifiBehavior()
                }
                val needsWifiList = behavior == WifiBehavior.EXCLUDE_SELECTED || behavior == WifiBehavior.ONLY_SELECTED
                val modeLabel = stringResource(
                    if (behavior == WifiBehavior.ONLY_SELECTED) R.string.wifi_policy_only
                    else R.string.wifi_policy_exclude
                )
                val wifiRuleSubtitle = if (s.wifiSsids.isEmpty()) {
                    stringResource(R.string.wifi_rules_summary_empty, modeLabel)
                } else {
                    val preview = s.wifiSsids.take(2).joinToString(", ")
                    val suffix = if (s.wifiSsids.size > 2) " +${s.wifiSsids.size - 2}" else ""
                    stringResource(R.string.wifi_rules_summary_items, modeLabel, s.wifiSsids.size, preview + suffix)
                }

                TonalCard(cornerRadius = 26.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_wifi),
                        icon = Icons.Rounded.Wifi
                    )
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow(
                        title = stringResource(R.string.pref_net_ctrl),
                        subtitle = stringResource(R.string.pref_net_ctrl_desc),
                        checked = s.enableNetworkServiceControl,
                        onCheckedChange = { enabled ->
                            onSaveSettings(s.copy(enableNetworkServiceControl = enabled), false)
                        }
                    )

                    AnimatedVisibility(
                        visible = s.enableNetworkServiceControl,
                        enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                        exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                    ) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_wifi_off),
                                subtitle = stringResource(R.string.pref_wifi_off_desc),
                                checked = s.useModuleOnWifiDisconnect,
                                onCheckedChange = { enabled ->
                                    onSaveSettings(s.copy(useModuleOnWifiDisconnect = enabled), false)
                                }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.wifi_policy_heading),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))

                            // 2x2 Clear Mutually-Exclusive Wi-Fi Policy Grid
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WifiSceneTile(
                                        icon = Icons.Rounded.Wifi,
                                        title = stringResource(R.string.wifi_policy_always_on),
                                        subtitle = stringResource(R.string.wifi_policy_always_on_desc),
                                        selected = behavior == WifiBehavior.ALWAYS_ON,
                                        onClick = { onSaveSettings(s.withWifiBehavior(WifiBehavior.ALWAYS_ON), false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    WifiSceneTile(
                                        icon = Icons.Rounded.WifiOff,
                                        title = stringResource(R.string.wifi_policy_always_pause),
                                        subtitle = stringResource(R.string.wifi_policy_always_pause_desc),
                                        selected = behavior == WifiBehavior.ALWAYS_PAUSE,
                                        onClick = { onSaveSettings(s.withWifiBehavior(WifiBehavior.ALWAYS_PAUSE), false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WifiSceneTile(
                                        icon = Icons.Rounded.WifiFind,
                                        title = stringResource(R.string.wifi_policy_exclude),
                                        subtitle = stringResource(R.string.wifi_policy_exclude_desc),
                                        selected = behavior == WifiBehavior.EXCLUDE_SELECTED,
                                        onClick = { onSaveSettings(s.withWifiBehavior(WifiBehavior.EXCLUDE_SELECTED), false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    WifiSceneTile(
                                        icon = Icons.Rounded.Shield,
                                        title = stringResource(R.string.wifi_policy_only),
                                        subtitle = stringResource(R.string.wifi_policy_only_desc),
                                        selected = behavior == WifiBehavior.ONLY_SELECTED,
                                        onClick = { onSaveSettings(s.withWifiBehavior(WifiBehavior.ONLY_SELECTED), false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = needsWifiList,
                                enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                                exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                            ) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    ToolEntryRow(
                                        icon = Icons.Rounded.WifiFind,
                                        iconTint = MaterialTheme.colorScheme.secondary,
                                        title = stringResource(R.string.wifi_rules_entry_title),
                                        subtitle = wifiRuleSubtitle,
                                        onClick = onOpenWifiRules
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Single Smart Floating Apply Bar: slides up above Floating Dock ONLY when Network core settings changed!
        AnimatedVisibility(
            visible = isNetworkDirty,
            enter = slideInVertically(AppMotion.defaultSpatial()) { it } + fadeIn(AppMotion.effects()),
            exit = slideOutVertically(AppMotion.defaultSpatial()) { it } + fadeOut(AppMotion.effects(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = (bottomContentPadding - 8.dp).coerceAtLeast(12.dp))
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
                            val updated = state.settings.copy(
                                networkMode = netModeDraft,
                                ipv6 = ipv6Draft,
                                dnsHijack = dnsHijackDraft
                            )
                            onSaveSettings(updated, willRestart)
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

@Composable
private fun WifiSceneTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = AppMotion.effects(180),
        label = "wifiSceneBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface,
        animationSpec = AppMotion.effects(180),
        label = "wifiSceneFg"
    )
    val subFg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f)
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effects(180),
        label = "wifiSceneSubFg"
    )

    val borderTint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f) else Color.Transparent,
        animationSpec = AppMotion.effects(180),
        label = "wifiSceneBorder"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .tactileClickable(pressedScale = 0.97f, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = if (borderTint.alpha > 0.01f) BorderStroke(1.dp, borderTint) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(AppMotion.expressiveBloom(), initialScale = 0.6f) + fadeIn(AppMotion.effects(150)),
                    exit = scaleOut(AppMotion.fastSpatial(), targetScale = 0.6f) + fadeOut(AppMotion.effects(100))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subFg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToolEntryRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    badgeText: String? = null,
    badgeTint: Color = MaterialTheme.colorScheme.primary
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
        if (!badgeText.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = badgeTint.copy(alpha = 0.15f)
            ) {
                Text(
                    text = badgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = badgeTint,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
