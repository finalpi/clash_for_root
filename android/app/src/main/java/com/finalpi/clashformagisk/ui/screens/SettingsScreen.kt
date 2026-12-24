package com.finalpi.clashformagisk.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.data.ThemeMode
import com.finalpi.clashformagisk.data.ThemePrefs
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.ConnectedButtonGroup
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.tactileClickable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    themePrefs: ThemePrefs,
    onSaveSettings: (ModuleSettings, Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onOpenKernelSheet: () -> Unit,
    onOpenAppFilter: () -> Unit,
    onOpenWifiRules: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    var draft by remember(state.settings) { mutableStateOf(state.settings) }
    val isDirty = draft != state.settings

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (isDirty) 96.dp else 28.dp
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
                        onClick = onOpenKernelSheet
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ToolEntryRow(
                        icon = Icons.Rounded.Dashboard,
                        title = stringResource(R.string.tool_dashboard),
                        subtitle = "${state.controller.baseUrl}/ui/",
                        onClick = onOpenDashboard
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ToolEntryRow(
                        icon = Icons.Rounded.Terminal,
                        title = stringResource(R.string.tool_logs),
                        subtitle = stringResource(R.string.tool_logs_desc),
                        onClick = onOpenLogs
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
                    ConnectedButtonGroup(
                        options = listOf(
                            ConnectedOption(ThemeMode.SYSTEM, stringResource(R.string.theme_system), Icons.Rounded.PhoneAndroid),
                            ConnectedOption(ThemeMode.DARK, stringResource(R.string.theme_dark), Icons.Rounded.DarkMode),
                            ConnectedOption(ThemeMode.LIGHT, stringResource(R.string.theme_light), Icons.Rounded.LightMode)
                        ),
                        selected = themePrefs.themeMode,
                        onSelect = onSetThemeMode,
                        itemHeight = 42.dp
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
                }
            }

            // Network Mode, IPv6 & DNS Hijack
            item(key = "__network") {
                TonalCard(cornerRadius = 26.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_network),
                        icon = Icons.Rounded.Lan
                    )
                    Spacer(Modifier.height(12.dp))
                    val networkModes = listOf(
                        "tproxy" to "TProxy",
                        "tun" to "TUN",
                        "redirect" to "Redirect",
                        "mixed" to "Mixed",
                        "enhance" to "Enhance"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        networkModes.forEach { (key, label) ->
                            val selected = draft.networkMode == key
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                animationSpec = AppMotion.effects(180),
                                label = "netModeBg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = AppMotion.effects(180),
                                label = "netModeFg"
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .tactileClickable(pressedScale = 0.95f) {
                                        draft = draft.copy(networkMode = key)
                                    },
                                shape = RoundedCornerShape(999.dp),
                                color = bg
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = fg
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    SettingToggleRow(
                        title = stringResource(R.string.pref_ipv6),
                        subtitle = stringResource(R.string.pref_ipv6_desc),
                        checked = draft.ipv6,
                        onCheckedChange = { draft = draft.copy(ipv6 = it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    SettingToggleRow(
                        title = stringResource(R.string.pref_dns_hijack),
                        subtitle = stringResource(R.string.pref_dns_hijack_desc),
                        checked = draft.dnsHijack,
                        onCheckedChange = { draft = draft.copy(dnsHijack = it) }
                    )
                }
            }

            // Clean Wi-Fi Automation Card (zero ugly chip-wall — taps smoothly into WifiRulesScreen!)
            item(key = "__wifi") {
                val wifiSummary = remember(state.settings) {
                    val s = state.settings
                    if (!s.useSsidMatching) {
                        null
                    } else {
                        val preview = s.wifiSsids.take(2).joinToString(", ")
                        val suffix = if (s.wifiSsids.size > 2) " +${s.wifiSsids.size - 2}" else ""
                        Triple(s.useWifiListMode, s.wifiSsids.size, preview + suffix)
                    }
                }
                val wifiRuleSubtitle = if (wifiSummary == null) {
                    stringResource(R.string.wifi_rules_disabled_short)
                } else {
                    val modeLabel = stringResource(
                        if (wifiSummary.first == "blacklist") R.string.app_filter_blacklist_short
                        else R.string.app_filter_whitelist_short
                    )
                    if (wifiSummary.second == 0) {
                        stringResource(R.string.wifi_rules_summary_empty, modeLabel)
                    } else {
                        stringResource(R.string.wifi_rules_summary_items, modeLabel, wifiSummary.second, wifiSummary.third)
                    }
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
                        checked = draft.enableNetworkServiceControl,
                        onCheckedChange = { draft = draft.copy(enableNetworkServiceControl = it) }
                    )

                    AnimatedVisibility(
                        visible = draft.enableNetworkServiceControl,
                        enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                        exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                    ) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_wifi_off),
                                subtitle = stringResource(R.string.pref_wifi_off_desc),
                                checked = draft.useModuleOnWifiDisconnect,
                                onCheckedChange = { draft = draft.copy(useModuleOnWifiDisconnect = it) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_wifi_on),
                                subtitle = stringResource(R.string.pref_wifi_on_desc),
                                checked = draft.useModuleOnWifi,
                                onCheckedChange = { draft = draft.copy(useModuleOnWifi = it) }
                            )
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

        // Smart Floating Apply Bar: slides up ONLY when unsaved changes exist
        AnimatedVisibility(
            visible = isDirty,
            enter = slideInVertically(AppMotion.defaultSpatial()) { it } + fadeIn(AppMotion.effects()),
            exit = slideOutVertically(AppMotion.defaultSpatial()) { it } + fadeOut(AppMotion.effects(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onSaveSettings(draft, false) },
                        enabled = !state.busy && state.hasRoot,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                    Button(
                        onClick = { onSaveSettings(draft, true) },
                        enabled = !state.busy && state.hasRoot,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.action_save_restart))
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolEntryRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary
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
