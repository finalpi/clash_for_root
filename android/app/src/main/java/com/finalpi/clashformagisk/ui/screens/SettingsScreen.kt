package com.finalpi.clashformagisk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.BentoCard
import com.finalpi.clashformagisk.ui.components.CardHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onSaveSettings: (ModuleSettings, Boolean) -> Unit,
    onRefreshSavedSsids: () -> Unit,
    onOpenAppFilter: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    var draft by remember(state.settings) { mutableStateOf(state.settings) }
    var newSsidText by remember { mutableStateOf("") }
    val isDirty = draft != state.settings

    LaunchedEffect(Unit) {
        if (state.hasRoot && state.savedSsids.isEmpty() && !state.savedSsidsLoading) {
            onRefreshSavedSsids()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.title_settings),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Tools Card
        item {
            BentoCard {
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToolEntryRow(
                    icon = Icons.Rounded.Dashboard,
                    title = stringResource(R.string.tool_dashboard),
                    subtitle = "${state.controller.baseUrl}/ui/",
                    onClick = onOpenDashboard
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToolEntryRow(
                    icon = Icons.Rounded.Terminal,
                    title = stringResource(R.string.tool_logs),
                    subtitle = stringResource(R.string.tool_logs_desc),
                    onClick = onOpenLogs
                )
            }
        }

        // Network Mode & IPv6
        item {
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_network),
                    icon = Icons.Rounded.Lan
                )
                Spacer(Modifier.height(10.dp))
                val networkModes = listOf(
                    "tproxy" to "TProxy",
                    "tun" to "TUN",
                    "redirect" to "Redirect",
                    "mixed" to "Mixed",
                    "enhance" to "Enhance"
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    networkModes.forEach { (key, label) ->
                        FilterChip(
                            selected = draft.networkMode == key,
                            onClick = { draft = draft.copy(networkMode = key) },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_ipv6),
                    subtitle = stringResource(R.string.pref_ipv6_desc),
                    checked = draft.ipv6,
                    onCheckedChange = { draft = draft.copy(ipv6 = it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_dns_hijack),
                    subtitle = stringResource(R.string.pref_dns_hijack_desc),
                    checked = draft.dnsHijack,
                    onCheckedChange = { draft = draft.copy(dnsHijack = it) }
                )
            }
        }

        // Wi-Fi Automation
        item {
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_wifi),
                    icon = Icons.Rounded.Wifi,
                    trailing = {
                        TextButton(
                            onClick = onRefreshSavedSsids,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(if (state.savedSsidsLoading) R.string.wifi_loading else R.string.wifi_refresh))
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                SettingToggleRow(
                    title = stringResource(R.string.pref_net_ctrl),
                    subtitle = stringResource(R.string.pref_net_ctrl_desc),
                    checked = draft.enableNetworkServiceControl,
                    onCheckedChange = { draft = draft.copy(enableNetworkServiceControl = it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_ssid_match),
                    subtitle = stringResource(R.string.pref_ssid_match_desc),
                    checked = draft.useSsidMatching,
                    onCheckedChange = { draft = draft.copy(useSsidMatching = it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_wifi_off),
                    subtitle = stringResource(R.string.pref_wifi_off_desc),
                    checked = draft.useModuleOnWifiDisconnect,
                    onCheckedChange = { draft = draft.copy(useModuleOnWifiDisconnect = it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_wifi_on),
                    subtitle = stringResource(R.string.pref_wifi_on_desc),
                    checked = draft.useModuleOnWifi,
                    onCheckedChange = { draft = draft.copy(useModuleOnWifi = it) }
                )

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "blacklist" to stringResource(R.string.wifi_mode_blacklist),
                        "whitelist" to stringResource(R.string.wifi_mode_whitelist)
                    ).forEach { (modeKey, modeLabel) ->
                        val selected = draft.useWifiListMode == modeKey
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { draft = draft.copy(useWifiListMode = modeKey) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = modeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.wifi_selected_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                if (draft.wifiSsids.isEmpty()) {
                    Text(
                        stringResource(R.string.wifi_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        draft.wifiSsids.forEach { ssid ->
                            FilterChip(
                                selected = true,
                                onClick = { draft = draft.copy(wifiSsids = draft.wifiSsids - ssid) },
                                label = { Text(ssid) },
                                trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newSsidText,
                        onValueChange = { newSsidText = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.wifi_input_hint)) },
                        shape = RoundedCornerShape(13.dp)
                    )
                    IconButton(
                        onClick = {
                            val trimmed = newSsidText.trim()
                            if (trimmed.isNotEmpty() && trimmed !in draft.wifiSsids) {
                                draft = draft.copy(wifiSsids = draft.wifiSsids + trimmed)
                                newSsidText = ""
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add), tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (state.savedSsids.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.wifi_saved_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        state.savedSsids.forEach { ssid ->
                            val picked = ssid in draft.wifiSsids
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    val next = if (picked) draft.wifiSsids - ssid else draft.wifiSsids + ssid
                                    draft = draft.copy(wifiSsids = next)
                                },
                                leadingIcon = { Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                label = { Text(ssid) }
                            )
                        }
                    }
                }
            }
        }

        // Save Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onSaveSettings(draft, false) },
                    enabled = !state.busy && state.hasRoot,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.action_save) + if (isDirty) " *" else "")
                }
                Button(
                    onClick = { onSaveSettings(draft, true) },
                    enabled = !state.busy && state.hasRoot,
                    modifier = Modifier.weight(1.3f).height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.action_save_restart) + if (isDirty) " *" else "")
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
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
