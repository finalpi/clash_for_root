package com.finalpi.clashformagisk.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.TrafficState
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.ProfilesUiState
import com.finalpi.clashformagisk.ui.ProxyUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.BloomCardBackdrop
import com.finalpi.clashformagisk.ui.components.BloomPowerButton
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.ConnectedButtonGroup
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.GroupBadgeIcon
import com.finalpi.clashformagisk.ui.components.LatencyPill
import com.finalpi.clashformagisk.ui.components.MiniAreaSparkline
import com.finalpi.clashformagisk.ui.components.SheetToastPortal
import com.finalpi.clashformagisk.ui.components.StatusPulseDot
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.formatBytes
import com.finalpi.clashformagisk.ui.components.formatSpeedParts
import com.finalpi.clashformagisk.ui.components.splitLeadingEmoji
import com.finalpi.clashformagisk.ui.components.tactileClickable
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(
    state: MainUiState,
    proxyStateFlow: StateFlow<ProxyUiState>,
    trafficStateFlow: StateFlow<TrafficState>,
    profilesStateFlow: StateFlow<ProfilesUiState>,
    listState: LazyListState = rememberLazyListState(),
    onRefreshAll: () -> Unit,
    onRetryRoot: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onUpdateSubscription: () -> Unit,
    onSwitchOutboundMode: (String) -> Unit,
    onRefreshLatency: () -> Unit,
    onOpenProxies: () -> Unit,
    onOpenRequests: () -> Unit,
    onOpenKernelSheet: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val running = state.status.running
    val transitioning = state.serviceTransition != null
    val proxyState by proxyStateFlow.collectAsStateWithLifecycle()

    PullToRefreshBox(
        isRefreshing = state.refreshing,
        onRefresh = onRefreshAll,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Minimal Brand Header
            item(key = "__header") {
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
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .tactileClickable(pressedScale = 0.96f, onClick = onOpenDashboard),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Dashboard,
                                contentDescription = stringResource(R.string.action_dashboard),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.action_dashboard),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Root Missing Banner
            if (state.rootChecked && !state.hasRoot) {
                item(key = "__root_missing") {
                    TonalCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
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

            // Flagship FlClash Bloom Status Hero Card (30dp plush corners + rotating 6-lobed aurora backdrop + 9-lobed Bloom power toggle)
            item(key = "__hero") {
                val heroShape = RoundedCornerShape(30.dp)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = heroShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Animated 6-lobed scalloped radial bloom backdrop
                        BloomCardBackdrop(
                            running = running,
                            transitioning = transitioning,
                            anchorEndFraction = 0.84f,
                            modifier = Modifier.matchParentSize()
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    // Status Pill Tag
                                    val statusTextRes = when (state.serviceTransition) {
                                        "start" -> R.string.status_starting
                                        "stop" -> R.string.status_stopping
                                        "restart" -> R.string.status_restarting
                                        else -> if (running) R.string.status_running else R.string.status_stopped
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPulseDot(running = running, transitioning = transitioning)
                                            Spacer(Modifier.width(5.dp))
                                            AnimatedContent(
                                                targetState = statusTextRes,
                                                transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 240) },
                                                label = "heroStatusChip"
                                            ) { resId ->
                                                Text(
                                                    text = stringResource(resId),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(12.dp))

                                    // Bold Primary Readout (Uptime when running, clear action cue when stopped)
                                    AnimatedContent(
                                        targetState = when {
                                            transitioning -> stringResource(statusTextRes)
                                            running && state.status.uptime.isNotBlank() -> state.status.uptime
                                            running -> stringResource(R.string.status_running_sub)
                                            else -> stringResource(R.string.status_stopped_sub)
                                        },
                                        transitionSpec = { AppMotion.sharedAxisY(forward = running, durationMillis = 260) },
                                        label = "heroBigReadout"
                                    ) { headline ->
                                        Text(
                                            text = headline,
                                            style = if (running && state.status.uptime.isNotBlank() && !transitioning) {
                                                MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum")
                                            } else {
                                                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                            },
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(Modifier.height(6.dp))

                                    val metaParts = buildList {
                                        add(state.status.mode.uppercase())
                                        if (running && state.status.pid.isNotBlank()) add("PID ${state.status.pid}")
                                        if (state.kernelInfo.current.isNotBlank() && state.kernelInfo.current != "not-installed") {
                                            add(state.kernelInfo.current)
                                        }
                                    }
                                    Text(
                                        text = metaParts.joinToString(" · "),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                // FlClash-inspired 9-lobed Scalloped Cookie Bloom Power Button
                                BloomPowerButton(
                                    running = running,
                                    transitioning = transitioning,
                                    enabled = !state.busy && state.hasRoot,
                                    onClick = { if (running) onStop() else onStart() },
                                    size = 82.dp
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            // FlClash-inspired M3 Expressive Connected Outbound Mode Group
                            ConnectedButtonGroup(
                                options = listOf(
                                    ConnectedOption("rule", stringResource(R.string.mode_rule), Icons.AutoMirrored.Rounded.AltRoute),
                                    ConnectedOption("global", stringResource(R.string.mode_global), Icons.Rounded.Public),
                                    ConnectedOption("direct", stringResource(R.string.mode_direct), Icons.Rounded.NearMe)
                                ),
                                selected = proxyState.overview.outboundMode.lowercase(),
                                onSelect = onSwitchOutboundMode,
                                enabled = running && !transitioning,
                                outerRadius = 18.dp,
                                innerRadius = 6.dp,
                                itemHeight = 52.dp,
                                stackedIcon = true
                            )
                        }
                    }
                }
            }

            // 2-Column Bento Row: Active Proxy Node + Live Quick Action Pills
            item(key = "__bento_row") {
                val primaryGroup = remember(proxyState.overview, proxyState.selectedGroupName) {
                    val groups = proxyState.overview.groups
                    groups.find { it.name == proxyState.selectedGroupName }
                        ?: groups.firstOrNull { it.isSelectable && it.name != "GLOBAL" }
                        ?: groups.firstOrNull()
                }
                val resolvedLeaf = remember(primaryGroup, proxyState.overview) {
                    val now = primaryGroup?.now.orEmpty()
                    if (now.isBlank()) "" else proxyState.overview.resolveLeafNode(now)
                }
                val activeNodeDelay = remember(resolvedLeaf, proxyState.overview.nodes) {
                    proxyState.overview.nodes[resolvedLeaf]?.delayMs
                }
                val groupCount = proxyState.overview.groups.size
                val (_, cleanGroupTitle) = remember(primaryGroup?.name) {
                    splitLeadingEmoji(primaryGroup?.name.orEmpty())
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left Bento: Active Proxy Node
                    Surface(
                        modifier = Modifier
                            .weight(1.22f)
                            .height(122.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .tactileClickable(pressedScale = 0.975f, onClick = onOpenProxies),
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(15.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (primaryGroup != null) {
                                        GroupBadgeIcon(
                                            groupName = primaryGroup.name,
                                            size = 28.dp,
                                            cornerRadius = 9.dp,
                                            highlighted = running
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.Public,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = cleanGroupTitle.ifBlank { stringResource(R.string.overview_active_node) },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = if (running && resolvedLeaf.isNotBlank()) resolvedLeaf
                                    else stringResource(if (running) R.string.overview_tap_select_node else R.string.status_stopped),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LatencyPill(
                                        delayMs = activeNodeDelay,
                                        timedOut = activeNodeDelay == -1
                                    )
                                    if (running && groupCount > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Text(
                                                text = stringResource(R.string.overview_group_count, groupCount),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Right Bento: Stacked Concentric Action Pills (with live inline spinner on Update Sub & Restart!)
                    Column(
                        modifier = Modifier
                            .weight(0.84f)
                            .height(122.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UpdateSubQuickPill(
                            profilesStateFlow = profilesStateFlow,
                            enabled = !state.busy && state.hasRoot,
                            onClick = onUpdateSubscription,
                            modifier = Modifier.weight(1f)
                        )
                        val restarting = state.serviceTransition == "restart"
                        QuickBentoPill(
                            icon = Icons.Rounded.RestartAlt,
                            label = stringResource(if (restarting) R.string.status_restarting else R.string.action_restart),
                            tint = MaterialTheme.colorScheme.secondary,
                            enabled = !state.busy && state.hasRoot,
                            loading = restarting,
                            onClick = onRestart,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Isolated 1Hz Live Traffic Card (FlClash NetworkSpeedCard twin recessed wave tiles)
            item(key = "__traffic") {
                LiveTrafficCard(
                    trafficStateFlow = trafficStateFlow,
                    onOpenRequests = onOpenRequests
                )
            }

            // Clean Connectivity Card (concentric inner recessed tiles + live spinners)
            item(key = "__connectivity") {
                TonalCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_connectivity),
                        icon = Icons.Rounded.Speed,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        trailing = {
                            TextButton(
                                onClick = onRefreshLatency,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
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
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .tactileClickable(pressedScale = 0.96f, onClick = onRefreshLatency),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = site.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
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

            // Slim 1-Row Mihomo Core Strip
            item(key = "__kernel") {
                val kernel = state.kernelInfo
                val badgeText = when {
                    !kernel.checked -> stringResource(R.string.kernel_checking)
                    kernel.updateAvailable -> stringResource(R.string.kernel_update_available)
                    kernel.current.isNotBlank() && kernel.current == kernel.latest -> stringResource(R.string.kernel_up_to_date)
                    else -> stringResource(if (state.settings.mihomoStable) R.string.kernel_channel_stable else R.string.kernel_channel_alpha)
                }
                val badgeColor = when {
                    kernel.updateAvailable -> MaterialTheme.colorScheme.tertiary
                    kernel.current.isNotBlank() && kernel.current == kernel.latest -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .tactileClickable(pressedScale = 0.985f, onClick = onOpenKernelSheet),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.section_kernel),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    kernel.current.isBlank() || kernel.current == "not-installed" ->
                                        state.status.version.ifBlank { stringResource(R.string.kernel_not_installed) }
                                    else -> kernel.current
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = badgeColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = badgeText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Isolated leaf composable for 1Hz live traffic ticks (directly inspired by FlClash NetworkSpeedCard).
 */
@Composable
private fun LiveTrafficCard(
    trafficStateFlow: StateFlow<TrafficState>,
    onOpenRequests: () -> Unit
) {
    val traffic by trafficStateFlow.collectAsStateWithLifecycle()

    TonalCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
        CardHeader(
            title = stringResource(R.string.section_traffic),
            icon = Icons.AutoMirrored.Rounded.ShowChart,
            trailing = {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .tactileClickable(pressedScale = 0.94f, onClick = onOpenRequests),
                    shape = RoundedCornerShape(999.dp),
                    color = if (traffic.activeConnections > 0) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.traffic_connections, traffic.activeConnections),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (traffic.activeConnections > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (traffic.activeConnections > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SpeedWaveTile(
                icon = Icons.Rounded.ArrowDownward,
                label = stringResource(R.string.traffic_download),
                bytesPerSec = traffic.downBytesPerSec,
                totalBytes = traffic.totalDownload,
                history = traffic.downHistory,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            SpeedWaveTile(
                icon = Icons.Rounded.ArrowUpward,
                label = stringResource(R.string.traffic_upload),
                bytesPerSec = traffic.upBytesPerSec,
                totalBytes = traffic.totalUpload,
                history = traffic.upHistory,
                accentColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SpeedWaveTile(
    icon: ImageVector,
    label: String,
    bytesPerSec: Long,
    totalBytes: Long,
    history: List<Long>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val (valueStr, unitStr) = remember(bytesPerSec) { formatSpeedParts(bytesPerSec) }
    val totalStr = remember(totalBytes) { formatBytes(totalBytes) }

    Surface(
        modifier = modifier
            .height(110.dp)
            .clip(RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MiniAreaSparkline(
                history = history,
                lineColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Column {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                append(valueStr)
                            }
                            withStyle(
                                SpanStyle(
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append(" $unitStr")
                            }
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                    Text(
                        text = totalStr,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateSubQuickPill(
    profilesStateFlow: StateFlow<ProfilesUiState>,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profilesState by profilesStateFlow.collectAsStateWithLifecycle()
    val updating = profilesState.updatingIds.isNotEmpty() || profilesState.refreshingAll
    QuickBentoPill(
        icon = Icons.Rounded.CloudDownload,
        label = stringResource(R.string.action_update_sub),
        tint = MaterialTheme.colorScheme.tertiary,
        enabled = enabled && !updating,
        loading = updating,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun QuickBentoPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .tactileClickable(enabled = enabled, pressedScale = 0.965f, onClick = onClick)
            .graphicsLayer { alpha = if (enabled || loading) 1f else 0.50f },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = loading,
                    transitionSpec = {
                        (fadeIn(AppMotion.effects(160)) + scaleIn(AppMotion.fastSpatial(), 0.75f)) togetherWith
                            (fadeOut(AppMotion.effects(120)) + scaleOut(AppMotion.fastSpatial(), 0.75f))
                    },
                    label = "quickPillIcon"
                ) { busy ->
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = tint
                        )
                    } else {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(Modifier.width(9.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Dedicated Mihomo Core Management ModalBottomSheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KernelManagementSheet(
    state: MainUiState,
    onDismiss: () -> Unit,
    onCheckKernel: () -> Unit,
    onUpdateKernel: () -> Unit,
    onToggleGhproxy: (Boolean) -> Unit,
    onSetMihomoStable: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmKernelUpdate by remember { mutableStateOf(false) }
    val kernel = state.kernelInfo
    val isStable = state.settings.mihomoStable

    if (confirmKernelUpdate) {
        val channelLabel = stringResource(
            if (isStable) R.string.kernel_channel_stable else R.string.kernel_channel_alpha
        )
        val target = kernel.latest.ifBlank { channelLabel }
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
                    onDismiss()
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        SheetToastPortal()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CardHeader(
                title = stringResource(R.string.section_kernel),
                icon = Icons.Rounded.Memory
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(R.string.kernel_current),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                kernel.current.isBlank() || kernel.current == "not-installed" ->
                                    state.status.version.ifBlank { stringResource(R.string.kernel_not_installed) }
                                else -> kernel.current
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(if (isStable) R.string.kernel_latest_stable else R.string.kernel_latest_alpha),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                !kernel.checked -> stringResource(R.string.kernel_querying)
                                kernel.latest.isBlank() || kernel.latest == "unavailable" -> stringResource(R.string.kernel_query_failed)
                                else -> kernel.latest
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = if (kernel.updateAvailable) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            ConnectedButtonGroup(
                options = listOf(
                    ConnectedOption(true, stringResource(R.string.kernel_channel_stable)),
                    ConnectedOption(false, stringResource(R.string.kernel_channel_alpha))
                ),
                selected = isStable,
                onSelect = onSetMihomoStable,
                enabled = !state.busy && state.hasRoot,
                itemHeight = 42.dp
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.kernel_mirror_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.kernel_mirror_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.settings.useGhproxy,
                        onCheckedChange = onToggleGhproxy,
                        enabled = !state.busy && state.hasRoot
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckKernel,
                    enabled = !state.busy && state.hasRoot,
                    modifier = Modifier
                        .weight(0.85f)
                        .height(46.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(stringResource(R.string.kernel_check))
                }
                Button(
                    onClick = { confirmKernelUpdate = true },
                    enabled = !state.busy && state.hasRoot,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(46.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (kernel.updateAvailable && kernel.latest.isNotBlank()) {
                            stringResource(R.string.kernel_update_to, kernel.latest)
                        } else {
                            stringResource(R.string.kernel_install_update)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
