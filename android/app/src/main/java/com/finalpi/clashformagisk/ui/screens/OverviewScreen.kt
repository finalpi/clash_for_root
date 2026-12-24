package com.finalpi.clashformagisk.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.BentoCard
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.LatencyPill
import com.finalpi.clashformagisk.ui.components.SpeedSparklineChart
import com.finalpi.clashformagisk.ui.components.StatusPulseDot
import com.finalpi.clashformagisk.ui.components.formatBytes
import com.finalpi.clashformagisk.ui.components.formatBytesPerSec

@Composable
fun OverviewScreen(
    state: MainUiState,
    onRefreshAll: () -> Unit,
    onRetryRoot: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onUpdateSubscription: () -> Unit,
    onSwitchOutboundMode: (String) -> Unit,
    onRefreshLatency: () -> Unit,
    onUpdateKernel: () -> Unit,
    onCheckKernel: () -> Unit,
    onToggleGhproxy: (Boolean) -> Unit,
    onSetMihomoStable: (Boolean) -> Unit,
    onOpenDashboard: () -> Unit
) {
    var confirmKernelUpdate by remember { mutableStateOf(false) }

    if (confirmKernelUpdate) {
        val channelLabel = stringResource(
            if (state.settings.mihomoStable) R.string.kernel_channel_stable else R.string.kernel_channel_alpha
        )
        val target = state.kernelInfo.latest.ifBlank { channelLabel }
        val via = stringResource(
            if (state.settings.useGhproxy) R.string.kernel_via_mirror else R.string.kernel_via_direct
        )
        AlertDialog(
            onDismissRequest = { confirmKernelUpdate = false },
            title = { Text(stringResource(R.string.kernel_dialog_title)) },
            text = { Text(stringResource(R.string.kernel_dialog_msg, target, via)) },
            confirmButton = {
                Button(onClick = {
                    confirmKernelUpdate = false
                    onUpdateKernel()
                }) { Text(stringResource(R.string.kernel_confirm_update)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmKernelUpdate = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Clean Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    IconButton(onClick = onRefreshAll, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.action_refresh),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Root missing banner
        if (state.rootChecked && !state.hasRoot) {
            item {
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.root_missing_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                stringResource(R.string.root_missing_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(onClick = onRetryRoot) {
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            }
        }

        // Sleek Hero Status Card
        item {
            val running = state.status.running
            val accent by animateColorAsState(
                targetValue = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                label = "heroAccent"
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = if (running) 0.45f else 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
                                radius = 640f
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StatusPulseDot(running = running)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(if (running) R.string.status_running else R.string.status_stopped),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = state.status.version.ifBlank {
                                        stringResource(if (running) R.string.status_running_sub else R.string.status_stopped_sub)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(10.dp))
                                // Compact meta chips instead of 4 bulky boxes
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CompactMetaBadge(state.status.mode.uppercase())
                                    if (running && state.status.pid.isNotBlank()) {
                                        CompactMetaBadge("PID ${state.status.pid}")
                                    }
                                    if (running && state.status.uptime.isNotBlank()) {
                                        CompactMetaBadge(state.status.uptime)
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Surface(
                                onClick = { if (running) onStop() else onStart() },
                                enabled = !state.busy && state.hasRoot,
                                shape = CircleShape,
                                color = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Box(
                                    modifier = Modifier.size(56.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PowerSettingsNew,
                                        contentDescription = stringResource(if (running) R.string.action_stop else R.string.action_start),
                                        tint = if (running) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onRestart,
                                enabled = !state.busy && state.hasRoot,
                                modifier = Modifier.weight(1f).height(42.dp),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(stringResource(R.string.action_restart), maxLines = 1)
                            }
                            Button(
                                onClick = onUpdateSubscription,
                                enabled = !state.busy && state.hasRoot,
                                modifier = Modifier.weight(1.15f).height(42.dp),
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(stringResource(R.string.action_update_sub), maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = onOpenDashboard,
                                modifier = Modifier.weight(1f).height(42.dp),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Dashboard, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(stringResource(R.string.action_dashboard), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Proxy Mode Card (Rule / Global / Direct)
        item {
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_proxy_mode),
                    icon = Icons.AutoMirrored.Rounded.AltRoute
                )
                Spacer(Modifier.height(12.dp))
                val modes = listOf(
                    "rule" to stringResource(R.string.mode_rule),
                    "global" to stringResource(R.string.mode_global),
                    "direct" to stringResource(R.string.mode_direct)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modes.forEach { (key, label) ->
                        val selected = state.proxyOverview.outboundMode.equals(key, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(13.dp))
                                .clickable(enabled = state.status.running) { onSwitchOutboundMode(key) },
                            shape = RoundedCornerShape(13.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Traffic Card
        item {
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_traffic),
                    icon = Icons.AutoMirrored.Rounded.ShowChart,
                    trailing = {
                        CompactMetaBadge(stringResource(R.string.traffic_connections, state.traffic.activeConnections))
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TrafficRateBox(
                        icon = Icons.Rounded.ArrowDownward,
                        label = stringResource(R.string.traffic_download),
                        rate = formatBytesPerSec(state.traffic.downBytesPerSec),
                        total = formatBytes(state.traffic.totalDownload),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    TrafficRateBox(
                        icon = Icons.Rounded.ArrowUpward,
                        label = stringResource(R.string.traffic_upload),
                        rate = formatBytesPerSec(state.traffic.upBytesPerSec),
                        total = formatBytes(state.traffic.totalUpload),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                SpeedSparklineChart(
                    downHistory = state.traffic.downHistory,
                    upHistory = state.traffic.upHistory
                )
            }
        }

        // Connectivity Card
        item {
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_connectivity),
                    icon = Icons.Rounded.Speed,
                    trailing = {
                        TextButton(
                            onClick = onRefreshLatency,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(stringResource(R.string.action_test))
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.latencies.forEach { site ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = site.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(5.dp))
                                LatencyPill(
                                    delayMs = site.delayMs,
                                    timedOut = site.timedOut,
                                    loading = site.loading
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mihomo Core Card (Version + Stable/Alpha Channel + Mirror Toggle)
        item {
            val kernel = state.kernelInfo
            val isStable = state.settings.mihomoStable
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_kernel),
                    icon = Icons.Rounded.Memory,
                    trailing = {
                        val badgeText = when {
                            !kernel.checked -> stringResource(R.string.kernel_checking)
                            kernel.updateAvailable -> stringResource(R.string.kernel_update_available)
                            kernel.current.isNotBlank() && kernel.current == kernel.latest -> stringResource(R.string.kernel_up_to_date)
                            else -> stringResource(R.string.kernel_unknown)
                        }
                        val badgeColor = when {
                            kernel.updateAvailable -> MaterialTheme.colorScheme.tertiary
                            kernel.current.isNotBlank() && kernel.current == kernel.latest -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = badgeColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = badgeText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor
                            )
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatTile(
                        label = stringResource(R.string.kernel_current),
                        value = when {
                            kernel.current.isBlank() || kernel.current == "not-installed" -> stringResource(R.string.kernel_not_installed)
                            else -> kernel.current
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        label = stringResource(if (isStable) R.string.kernel_latest_stable else R.string.kernel_latest_alpha),
                        value = when {
                            kernel.latest.isBlank() -> stringResource(R.string.kernel_querying)
                            kernel.latest == "unavailable" -> stringResource(R.string.kernel_query_failed)
                            else -> kernel.latest
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Channel Pills (Stable / Alpha)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        true to stringResource(R.string.kernel_channel_stable),
                        false to stringResource(R.string.kernel_channel_alpha)
                    ).forEach { (stableOption, label) ->
                        val selected = isStable == stableOption
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !state.busy && state.hasRoot) {
                                    if (!selected) onSetMihomoStable(stableOption)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Mirror Switch
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = stringResource(R.string.kernel_mirror_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.kernel_mirror_desc),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.useGhproxy,
                            enabled = !state.busy && state.hasRoot,
                            onCheckedChange = onToggleGhproxy
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCheckKernel,
                        enabled = !state.busy && state.hasRoot,
                        modifier = Modifier.weight(0.75f).height(42.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(stringResource(R.string.kernel_check))
                    }
                    Button(
                        onClick = { confirmKernelUpdate = true },
                        enabled = !state.busy && state.hasRoot,
                        modifier = Modifier.weight(1.25f).height(42.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (kernel.updateAvailable) stringResource(R.string.kernel_update_to, kernel.latest)
                            else stringResource(R.string.kernel_install_update),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMetaBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TrafficRateBox(
    icon: ImageVector,
    label: String,
    rate: String,
    total: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = total,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = rate,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = tint,
                maxLines = 1
            )
        }
    }
}
