package com.finalpi.clashformagisk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ConnectionFilterTab
import com.finalpi.clashformagisk.data.ConnectionItem
import com.finalpi.clashformagisk.data.ConnectionRouteFilter
import com.finalpi.clashformagisk.data.ConnectionSortMode
import com.finalpi.clashformagisk.data.ToastTone
import com.finalpi.clashformagisk.data.TrafficState
import com.finalpi.clashformagisk.ui.ConnectionsUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.AppSheetDragHandle
import com.finalpi.clashformagisk.ui.components.AppSheetShape
import com.finalpi.clashformagisk.ui.components.BloomCardBackdrop
import com.finalpi.clashformagisk.ui.components.BloomPowerButton
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.RollingNumberText
import com.finalpi.clashformagisk.ui.components.SheetToastPortal
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.StatusPulseDot
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.formatBytes
import com.finalpi.clashformagisk.ui.components.formatBytesPerSecCompact
import com.finalpi.clashformagisk.ui.components.formatClockTime
import com.finalpi.clashformagisk.ui.components.formatElapsedCompact
import com.finalpi.clashformagisk.ui.components.formatSpeedParts
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import com.finalpi.clashformagisk.ui.components.tactileClickable
import kotlinx.coroutines.flow.StateFlow

/**
 * Flagship Real-Time Proxy Traffic Requests & Connections Monitor
 * (inspired by FlClash requests_connections.dart + Zashboard ConnectionCard/Details).
 */
@Composable
fun RequestsScreen(
    running: Boolean,
    serviceTransition: String?,
    busy: Boolean,
    hasRoot: Boolean,
    connectionsFlow: StateFlow<ConnectionsUiState>,
    trafficFlow: StateFlow<TrafficState>,
    listState: LazyListState = rememberLazyListState(),
    bottomContentPadding: Dp = 28.dp,
    onTogglePaused: () -> Unit,
    onSetFilterTab: (ConnectionFilterTab) -> Unit,
    onSetRouteFilter: (ConnectionRouteFilter) -> Unit,
    onSetSortMode: (ConnectionSortMode) -> Unit,
    onCloseConnection: (String) -> Unit,
    onCloseAllConnections: () -> Unit,
    onClearClosed: () -> Unit,
    onStartService: () -> Unit,
    onShowToast: (String, ToastTone) -> Unit
) {
    val connState by connectionsFlow.collectAsStateWithLifecycle()
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedConn by remember { mutableStateOf<ConnectionItem?>(null) }
    var confirmCloseAll by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val hostCopiedMsg = stringResource(R.string.req_host_copied)

    if (confirmCloseAll) {
        AlertDialog(
            onDismissRequest = { confirmCloseAll = false },
            title = { Text(stringResource(R.string.req_close_all_title)) },
            text = { Text(stringResource(R.string.req_close_all_msg, connState.active.size)) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmCloseAll = false
                        onCloseAllConnections()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.req_close_all_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmCloseAll = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    inspectedConn?.let { selected ->
        // Keep details live while open if connection is still active
        val liveItem = connState.active.find { it.id == selected.id }
            ?: connState.closed.find { it.id == selected.id }
            ?: selected
        ConnectionDetailSheet(
            item = liveItem,
            onCopyHost = { host ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("host", host))
                onShowToast(hostCopiedMsg, ToastTone.INFO)
            },
            onCloseConnection = {
                onCloseConnection(liveItem.id)
                inspectedConn = null
            },
            onDismiss = { inspectedConn = null }
        )
    }

    val baseList = remember(connState.active, connState.closed, connState.filterTab) {
        when (connState.filterTab) {
            ConnectionFilterTab.ACTIVE -> connState.active
            ConnectionFilterTab.CLOSED -> connState.closed
            ConnectionFilterTab.ALL -> connState.active + connState.closed
        }
    }

    val routeCounts = remember(baseList) {
        var proxy = 0
        var direct = 0
        var reject = 0
        baseList.forEach { item ->
            when (item.routeCategory) {
                ConnectionRouteFilter.PROXY -> proxy++
                ConnectionRouteFilter.DIRECT -> direct++
                ConnectionRouteFilter.REJECT -> reject++
                ConnectionRouteFilter.ALL -> Unit
            }
        }
        Triple(proxy, direct, reject)
    }

    val filteredList = remember(baseList, connState.routeFilter, connState.sortMode, searchQuery) {
        val q = searchQuery.trim()
        val matched = baseList.filter { item ->
            val routeOk = connState.routeFilter == ConnectionRouteFilter.ALL || item.routeCategory == connState.routeFilter
            if (!routeOk) return@filter false
            if (q.isEmpty()) return@filter true
            item.displayTarget.contains(q, ignoreCase = true) ||
                item.destinationIp.contains(q, ignoreCase = true) ||
                item.rule.contains(q, ignoreCase = true) ||
                item.rulePayload.contains(q, ignoreCase = true) ||
                item.process.contains(q, ignoreCase = true) ||
                item.chains.any { it.contains(q, ignoreCase = true) }
        }
        when (connState.sortMode) {
            ConnectionSortMode.TIME -> matched.sortedByDescending { it.startEpochMs }
            ConnectionSortMode.TRAFFIC -> matched.sortedByDescending { it.totalBytes }
            ConnectionSortMode.SPEED -> matched.sortedWith(
                compareByDescending<ConnectionItem> { it.totalSpeed }.thenByDescending { it.totalBytes }
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sleek Top Header with Search, Pause/Resume, Sort & Close All
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val searchFocusRequester = remember { FocusRequester() }
            AnimatedContent(
                targetState = searchExpanded,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    if (targetState) {
                        (slideInHorizontally(AppMotion.fastSpatial()) { it / 6 } + fadeIn(AppMotion.effects(170))) togetherWith
                            fadeOut(AppMotion.effects(100))
                    } else {
                        fadeIn(AppMotion.effects(170)) togetherWith
                            (slideOutHorizontally(AppMotion.fastSpatial()) { it / 6 } + fadeOut(AppMotion.effects(110)))
                    }
                },
                label = "reqHeaderSearch"
            ) { searching ->
                if (searching) {
                    LaunchedEffect(Unit) {
                        runCatching { searchFocusRequester.requestFocus() }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.req_search_hint),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(searchFocusRequester)
                                )
                            }
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    searchExpanded = false
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_clear),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.title_requests),
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (!searchExpanded && running) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { searchExpanded = true }) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePaused()
                    }) {
                        Icon(
                            imageVector = if (connState.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = stringResource(if (connState.paused) R.string.req_resume else R.string.req_pause),
                            tint = if (connState.paused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = when (connState.sortMode) {
                            ConnectionSortMode.TIME -> ConnectionSortMode.SPEED
                            ConnectionSortMode.SPEED -> ConnectionSortMode.TRAFFIC
                            ConnectionSortMode.TRAFFIC -> ConnectionSortMode.TIME
                        }
                        onSetSortMode(next)
                    }) {
                        Icon(
                            Icons.Rounded.SwapVert,
                            contentDescription = stringResource(R.string.proxies_sort_title),
                            tint = if (connState.sortMode != ConnectionSortMode.TIME) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    if (connState.filterTab == ConnectionFilterTab.CLOSED) {
                        IconButton(
                            onClick = onClearClosed,
                            enabled = connState.closed.isNotEmpty()
                        ) {
                            Icon(
                                Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.action_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { if (connState.active.isNotEmpty()) confirmCloseAll = true },
                            enabled = connState.active.isNotEmpty()
                        ) {
                            Icon(
                                Icons.Rounded.LinkOff,
                                contentDescription = stringResource(R.string.req_close_all_title),
                                tint = if (connState.active.isNotEmpty()) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = running,
            modifier = Modifier.weight(1f),
            transitionSpec = { AppMotion.sharedAxisZ(forward = targetState, durationMillis = 280) },
            label = "requestsRunningState"
        ) { isRunning ->
            if (!isRunning) {
                RequestsStoppedHero(
                    serviceTransition = serviceTransition,
                    busy = busy,
                    hasRoot = hasRoot,
                    bottomContentPadding = bottomContentPadding,
                    onStartService = onStartService
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Isolated Live Telemetry Ribbon Card (collects 1Hz speed privately!)
                    RequestsTelemetryRibbon(
                        activeCount = connState.active.size,
                        paused = connState.paused,
                        sortMode = connState.sortMode,
                        trafficFlow = trafficFlow,
                        onCycleSortMode = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = when (connState.sortMode) {
                                ConnectionSortMode.TIME -> ConnectionSortMode.SPEED
                                ConnectionSortMode.SPEED -> ConnectionSortMode.TRAFFIC
                                ConnectionSortMode.TRAFFIC -> ConnectionSortMode.TIME
                            }
                            onSetSortMode(next)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    Spacer(Modifier.height(6.dp))

                    // Physics-Driven Sliding Capsule Tab Strip (Active / Closed / All)
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SlidingPillTabs(
                            options = listOf(
                                ConnectedOption(
                                    ConnectionFilterTab.ACTIVE,
                                    stringResource(R.string.req_tab_active, connState.active.size)
                                ),
                                ConnectedOption(
                                    ConnectionFilterTab.CLOSED,
                                    stringResource(R.string.req_tab_closed, connState.closed.size)
                                ),
                                ConnectedOption(
                                    ConnectionFilterTab.ALL,
                                    stringResource(R.string.req_tab_all)
                                )
                            ),
                            selected = connState.filterTab,
                            onSelect = onSetFilterTab,
                            height = 39.dp,
                            cornerRadius = 15.dp
                        )
                    }

                    // Quick Route Category Pills (All / Proxy / Direct / Reject)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RouteFilterChip(
                            label = stringResource(R.string.req_route_all, baseList.size),
                            selected = connState.routeFilter == ConnectionRouteFilter.ALL,
                            dotColor = null,
                            onClick = { onSetRouteFilter(ConnectionRouteFilter.ALL) }
                        )
                        RouteFilterChip(
                            label = stringResource(R.string.req_route_proxy, routeCounts.first),
                            selected = connState.routeFilter == ConnectionRouteFilter.PROXY,
                            dotColor = MaterialTheme.colorScheme.primary,
                            onClick = { onSetRouteFilter(ConnectionRouteFilter.PROXY) }
                        )
                        RouteFilterChip(
                            label = stringResource(R.string.req_route_direct, routeCounts.second),
                            selected = connState.routeFilter == ConnectionRouteFilter.DIRECT,
                            dotColor = MaterialTheme.colorScheme.secondary,
                            onClick = { onSetRouteFilter(ConnectionRouteFilter.DIRECT) }
                        )
                        RouteFilterChip(
                            label = stringResource(R.string.req_route_reject, routeCounts.third),
                            selected = connState.routeFilter == ConnectionRouteFilter.REJECT,
                            dotColor = MaterialTheme.colorScheme.error,
                            onClick = { onSetRouteFilter(ConnectionRouteFilter.REJECT) }
                        )
                    }

                    // Connections Feed
                    if (filteredList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            TonalCard(contentPadding = 28.dp) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(
                                            if (searchQuery.isNotBlank() || connState.routeFilter != ConnectionRouteFilter.ALL) {
                                                R.string.req_empty_filtered
                                            } else {
                                                R.string.req_empty
                                            }
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.req_empty_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        val maxActiveSpeed = remember(filteredList) {
                            filteredList.maxOfOrNull { if (it.active) it.totalSpeed else 0L }?.coerceAtLeast(1024L) ?: 1024L
                        }
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = bottomContentPadding),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredList, key = { it.id }) { item ->
                                val bwFrac = if (item.active && item.totalSpeed >= 512L) {
                                    (item.totalSpeed.toFloat() / maxActiveSpeed.toFloat()).coerceIn(0.08f, 1f)
                                } else {
                                    0f
                                }
                                ConnectionRequestCard(
                                    item = item,
                                    bandwidthFraction = bwFrac,
                                    onClick = { inspectedConn = item },
                                    modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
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
private fun RequestsTelemetryRibbon(
    activeCount: Int,
    paused: Boolean,
    sortMode: ConnectionSortMode,
    trafficFlow: StateFlow<TrafficState>,
    onCycleSortMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val traffic by trafficFlow.collectAsStateWithLifecycle()
    val sortTag = when (sortMode) {
        ConnectionSortMode.TIME -> stringResource(R.string.req_sort_time)
        ConnectionSortMode.SPEED -> stringResource(R.string.req_sort_speed)
        ConnectionSortMode.TRAFFIC -> stringResource(R.string.req_sort_traffic)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = specularCardBorder(accent = if (paused) MaterialTheme.colorScheme.tertiary else null)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .tactileClickable(pressedScale = 0.97f, onClick = onCycleSortMode)
                    .padding(end = 6.dp)
            ) {
                StatusPulseDot(running = !paused, transitioning = paused)
                Spacer(Modifier.width(7.dp))
                Column {
                    if (paused) {
                        Text(
                            text = stringResource(R.string.req_paused_badge),
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    } else {
                        val connFull = stringResource(R.string.traffic_connections, activeCount)
                        RollingNumberText(
                            text = activeCount.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            suffix = connFull.removePrefix(activeCount.toString()),
                            suffixStyle = MaterialTheme.typography.titleSmall,
                            suffixColor = MaterialTheme.colorScheme.onSurface,
                            numericValueHint = activeCount.toDouble()
                        )
                    }
                    AnimatedContent(
                        targetState = sortTag,
                        transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 190) },
                        label = "reqSortModeTag"
                    ) { tag ->
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val (downVal, downUnit) = remember(traffic.downBytesPerSec) { formatSpeedParts(traffic.downBytesPerSec) }
            val (upVal, upUnit) = remember(traffic.upBytesPerSec) { formatSpeedParts(traffic.upBytesPerSec) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        RollingNumberText(
                            text = downVal,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            suffix = " $downUnit",
                            suffixStyle = MaterialTheme.typography.labelSmall,
                            suffixColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            numericValueHint = traffic.downBytesPerSec.toDouble()
                        )
                    }
                    Text(
                        text = formatBytes(traffic.totalDownload),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        RollingNumberText(
                            text = upVal,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            suffix = " $upUnit",
                            suffixStyle = MaterialTheme.typography.labelSmall,
                            suffixColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            numericValueHint = traffic.upBytesPerSec.toDouble()
                        )
                    }
                    Text(
                        text = formatBytes(traffic.totalUpload),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteFilterChip(
    label: String,
    selected: Boolean,
    dotColor: Color?,
    onClick: () -> Unit
) {
    val activeBg = when (dotColor) {
        null -> MaterialTheme.colorScheme.primaryContainer
        else -> dotColor.copy(alpha = 0.20f)
    }
    val activeFg = dotColor ?: MaterialTheme.colorScheme.onPrimaryContainer
    val bg by animateColorAsState(
        targetValue = if (selected) activeBg else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = AppMotion.effects(180),
        label = "routeChipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effects(180),
        label = "routeChipFg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) activeFg.copy(alpha = 0.42f) else Color.Transparent,
        animationSpec = AppMotion.effects(180),
        label = "routeChipBorder"
    )

    Surface(
        modifier = Modifier
            .height(33.dp)
            .clip(RoundedCornerShape(999.dp))
            .tactileClickable(pressedScale = 0.95f, onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = if (borderColor.alpha > 0.01f) BorderStroke(0.9.dp, borderColor) else specularCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ConnectionRequestCard(
    item: ConnectionItem,
    bandwidthFraction: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val routeTint = when (item.routeCategory) {
        ConnectionRouteFilter.PROXY -> MaterialTheme.colorScheme.primary
        ConnectionRouteFilter.DIRECT -> MaterialTheme.colorScheme.secondary
        ConnectionRouteFilter.REJECT -> MaterialTheme.colorScheme.error
        ConnectionRouteFilter.ALL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val chainSummary = remember(item.chains) {
        when {
            item.chains.isEmpty() -> "—"
            item.chains.size <= 2 -> item.chains.joinToString(" › ")
            else -> "${item.chains.first()} › ${item.chains.last()}"
        }
    }
    val ruleSummary = remember(item.rule, item.rulePayload) {
        when {
            item.rule.isBlank() -> ""
            item.rulePayload.isBlank() -> item.rule
            else -> "${item.rule} (${item.rulePayload})"
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (item.active) 1f else 0.72f }
            .clip(RoundedCornerShape(20.dp))
            .tactileClickable(pressedScale = 0.985f, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = specularCardBorder(
            accent = if (item.active && item.totalSpeed >= 512L) routeTint else null
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Crisp Proxyman/Surge-style left semantic route accent bar
            Box(
                modifier = Modifier
                    .padding(start = 5.dp, top = 10.dp, bottom = 10.dp)
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(routeTint.copy(alpha = if (item.active) 0.88f else 0.38f))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 9.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
            // Top Row: Route Accent Dot + Host:Port + Live Speed / Protocol Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(routeTint)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.displayTarget,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                if (item.active && item.totalSpeed >= 512L) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = routeTint.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = formatBytesPerSecCompact(item.totalSpeed),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = routeTint,
                            maxLines = 1
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = item.network,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            // Middle Row: Visual Routing Chain + Process Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = routeTint.copy(alpha = 0.12f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = chainSummary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = routeTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item.process.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.process,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom Row: Matched Rule (with protocol when speed badge takes top slot) + Tabular Transfer Totals
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val baseFoot = ruleSummary.ifBlank { item.inboundType.ifBlank { formatClockTime(item.startEpochMs) } }
                val footText = if (item.active && item.totalSpeed >= 512L && item.network.isNotBlank()) {
                    "${item.network} · $baseFoot"
                } else {
                    baseFoot
                }
                Text(
                    text = footText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "↓ ${formatBytes(item.downloadBytes)}  ↑ ${formatBytes(item.uploadBytes)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (bandwidthFraction > 0.01f) {
                val animatedBw by animateFloatAsState(
                    targetValue = bandwidthFraction,
                    animationSpec = AppMotion.effects(280),
                    label = "connBwBar"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedBw.coerceIn(0.06f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(routeTint.copy(alpha = 0.45f), routeTint)
                                )
                            )
                    )
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConnectionDetailSheet(
    item: ConnectionItem,
    onCopyHost: (String) -> Unit,
    onCloseConnection: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val routeTint = when (item.routeCategory) {
        ConnectionRouteFilter.PROXY -> MaterialTheme.colorScheme.primary
        ConnectionRouteFilter.DIRECT -> MaterialTheme.colorScheme.secondary
        ConnectionRouteFilter.REJECT -> MaterialTheme.colorScheme.error
        ConnectionRouteFilter.ALL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val onRouteTint = when (item.routeCategory) {
        ConnectionRouteFilter.PROXY -> MaterialTheme.colorScheme.onPrimary
        ConnectionRouteFilter.DIRECT -> MaterialTheme.colorScheme.onSecondary
        ConnectionRouteFilter.REJECT -> MaterialTheme.colorScheme.onError
        ConnectionRouteFilter.ALL -> MaterialTheme.colorScheme.surface
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Host + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = (if (item.active) routeTint else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = stringResource(if (item.active) R.string.req_status_active else R.string.req_status_closed),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (item.active) routeTint else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = listOf(item.network, item.inboundType).filter { it.isNotBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.displayTarget,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Visual Proxy Chain Strip
            if (item.chains.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item.chains.forEachIndexed { idx, step ->
                        val isLast = idx == item.chains.lastIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isLast) routeTint else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = step,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isLast) onRouteTint else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (!isLast) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Transfer Metrics Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailMetricTile(
                    label = stringResource(R.string.traffic_download),
                    value = formatBytes(item.downloadBytes),
                    sub = if (item.active) formatBytesPerSecCompact(item.downloadSpeed) else null,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                DetailMetricTile(
                    label = stringResource(R.string.traffic_upload),
                    value = formatBytes(item.uploadBytes),
                    sub = if (item.active) formatBytesPerSecCompact(item.uploadSpeed) else null,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Structured Metadata Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val destIpLine = listOf(item.destinationIp, item.destinationPort)
                        .filter { it.isNotBlank() }.joinToString(":")
                    if (destIpLine.isNotBlank()) {
                        DetailInfoRow(stringResource(R.string.req_detail_dest_ip), destIpLine)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                    val srcLine = listOf(item.sourceIp, item.sourcePort)
                        .filter { it.isNotBlank() }.joinToString(":")
                    if (srcLine.isNotBlank()) {
                        DetailInfoRow(stringResource(R.string.req_detail_source), srcLine)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                    val ruleText = listOf(item.rule, item.rulePayload)
                        .filter { it.isNotBlank() }.joinToString(" · ")
                    if (ruleText.isNotBlank()) {
                        DetailInfoRow(stringResource(R.string.req_detail_rule), ruleText)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                    if (item.process.isNotBlank()) {
                        DetailInfoRow(stringResource(R.string.req_detail_process), item.process)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                    DetailInfoRow(
                        stringResource(R.string.req_detail_started),
                        "${formatClockTime(item.startEpochMs)} (${formatElapsedCompact(item.startEpochMs)})"
                    )
                }
            }

            // Bottom Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onCopyHost(item.host.ifBlank { item.destinationIp }) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.req_copy_host))
                }
                if (item.active) {
                    FilledTonalButton(
                        onClick = onCloseConnection,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.req_disconnect))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailMetricTile(
    label: String,
    value: String,
    sub: String?,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = accent
            )
            if (!sub.isNullOrBlank()) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(84.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RequestsStoppedHero(
    serviceTransition: String?,
    busy: Boolean,
    hasRoot: Boolean,
    bottomContentPadding: Dp = 28.dp,
    onStartService: () -> Unit
) {
    val isStarting = serviceTransition == "start" || serviceTransition == "restart"
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = bottomContentPadding)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = specularCardBorder(accent = if (isStarting) MaterialTheme.colorScheme.tertiary else null)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    BloomCardBackdrop(
                        running = false,
                        transitioning = isStarting,
                        anchorEndFraction = 0.5f,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BloomPowerButton(
                            running = false,
                            transitioning = isStarting,
                            enabled = !busy && hasRoot,
                            onClick = onStartService,
                            size = 90.dp
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = stringResource(if (isStarting) R.string.proxies_starting_title else R.string.req_stopped_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(if (isStarting) R.string.proxies_starting_hint else R.string.req_stopped_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(22.dp))
                        Button(
                            onClick = onStartService,
                            enabled = !busy && hasRoot && !isStarting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            if (isStarting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.2.dp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(stringResource(R.string.status_starting))
                            } else {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.proxies_start_btn))
                            }
                        }
                    }
                }
            }
        }
    }
}
