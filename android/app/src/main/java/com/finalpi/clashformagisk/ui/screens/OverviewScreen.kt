package com.finalpi.clashformagisk.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.SiteLatency
import com.finalpi.clashformagisk.data.TrafficState
import com.finalpi.clashformagisk.data.UnlockCategory
import com.finalpi.clashformagisk.data.UnlockChecker
import com.finalpi.clashformagisk.data.UnlockNote
import com.finalpi.clashformagisk.data.UnlockServiceId
import com.finalpi.clashformagisk.data.UnlockServiceResult
import com.finalpi.clashformagisk.data.UnlockStatus
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.ProfilesUiState
import com.finalpi.clashformagisk.ui.ProxyUiState
import com.finalpi.clashformagisk.ui.UnlockUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.AppSheetDragHandle
import com.finalpi.clashformagisk.ui.components.AppSheetShape
import com.finalpi.clashformagisk.ui.components.BloomCardBackdrop
import com.finalpi.clashformagisk.ui.components.BloomPowerButton
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.ConnectedButtonGroup
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.GroupBadgeIcon
import com.finalpi.clashformagisk.ui.components.LatencyPill
import com.finalpi.clashformagisk.ui.components.MiniAreaSparkline
import com.finalpi.clashformagisk.ui.components.RollingNumberText
import com.finalpi.clashformagisk.ui.components.SheetToastPortal
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.StatusPulseDot
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.formatBytes
import com.finalpi.clashformagisk.ui.components.formatSpeedParts
import com.finalpi.clashformagisk.ui.components.specularCardBorder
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
    unlockStateFlow: StateFlow<UnlockUiState>,
    listState: LazyListState = rememberLazyListState(),
    bottomContentPadding: Dp = 28.dp,
    onRefreshAll: () -> Unit,
    onRetryRoot: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onUpdateSubscription: () -> Unit,
    onSwitchOutboundMode: (String) -> Unit,
    onRefreshLatency: () -> Unit,
    onRefreshSingleLatency: (String) -> Unit,
    onRunUnlockTests: (UnlockCategory) -> Unit,
    onRunSingleUnlockTest: (UnlockServiceId) -> Unit,
    onSelectUnlockCategory: (UnlockCategory) -> Unit,
    onOpenProxies: () -> Unit,
    onOpenRequests: () -> Unit,
    onOpenKernelSheet: () -> Unit,
    onOpenDashboard: () -> Unit,
    onInstallCoreEssentials: () -> Unit,
    onToggleGhproxy: (Boolean) -> Unit,
    onOpenAddProfile: () -> Unit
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Minimal Brand Header + Isolated Smart First-Time Setup Checklist (0dp gap when complete!)
            item(key = "__header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val brandSub = buildList {
                                val ver = state.kernelInfo.current
                                    .takeIf { it.isNotBlank() && it != "not-installed" }
                                if (ver != null) add("Mihomo $ver")
                                if (state.status.mode.isNotBlank()) add(state.status.mode.uppercase())
                            }.joinToString(" · ")
                            if (brandSub.isNotEmpty()) {
                                Spacer(Modifier.height(1.dp))
                                Text(
                                    text = brandSub,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum",
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .tactileClickable(pressedScale = 0.96f, onClick = onOpenDashboard),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = specularCardBorder()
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
                    OnboardingChecklistSection(
                        state = state,
                        profilesStateFlow = profilesStateFlow,
                        onRetryRoot = onRetryRoot,
                        onInstallCoreEssentials = onInstallCoreEssentials,
                        onToggleGhproxy = onToggleGhproxy,
                        onOpenAddProfile = onOpenAddProfile,
                        onStartProxy = onStart
                    )
                }
            }

            // Flagship FlClash Bloom Status Hero Card (30dp plush corners + dual-orb aurora backdrop + 9-lobed Bloom power toggle)
            item(key = "__hero") {
                val heroShape = RoundedCornerShape(30.dp)
                val heroAccent = when {
                    transitioning -> MaterialTheme.colorScheme.tertiary
                    running -> MaterialTheme.colorScheme.primary
                    else -> null
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = heroShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = specularCardBorder(accent = heroAccent)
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
                                    // Status Pill Tag + Compact Mode Chip
                                    val statusTextRes = when (state.serviceTransition) {
                                        "start" -> R.string.status_starting
                                        "stop" -> R.string.status_stopping
                                        "restart" -> R.string.status_restarting
                                        else -> if (running) R.string.status_running else R.string.status_stopped
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f)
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
                                        if (running && state.status.pid.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.58f)
                                            ) {
                                                Text(
                                                    text = "PID ${state.status.pid}",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))

                                    // Bold Primary Readout (Apple-grade feathered Rolling Odometer Uptime when running)
                                    val needsSetup = state.rootChecked && (
                                        !state.hasRoot ||
                                            (state.statusLoaded && (!state.status.mihomoInstalled || !state.status.hasValidConfig))
                                        )
                                    val showUptimeOdometer = running && state.status.uptime.isNotBlank() && !transitioning
                                    AnimatedContent(
                                        targetState = showUptimeOdometer,
                                        transitionSpec = { AppMotion.sharedAxisY(forward = running, durationMillis = 260) },
                                        label = "heroBigReadoutMode"
                                    ) { isUptime ->
                                        if (isUptime) {
                                            val (uptimeDisplay, uptimeSeconds) = remember(state.status.uptime) {
                                                formatUptimeDisplay(state.status.uptime)
                                            }
                                            RollingNumberText(
                                                text = uptimeDisplay,
                                                style = MaterialTheme.typography.displaySmall.copy(
                                                    fontSize = 35.sp,
                                                    lineHeight = 40.sp,
                                                    letterSpacing = (-1.0).sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                numericValueHint = uptimeSeconds
                                            )
                                        } else {
                                            val headline = when {
                                                transitioning -> stringResource(statusTextRes)
                                                running -> stringResource(R.string.status_running_sub)
                                                needsSetup -> stringResource(R.string.status_setup_needed_sub)
                                                else -> stringResource(R.string.status_stopped_sub)
                                            }
                                            Text(
                                                text = headline,
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.width(12.dp))

                                // Dual-Color Aurora 9-Lobed Scalloped Cookie Bloom Power Button
                                BloomPowerButton(
                                    running = running,
                                    transitioning = transitioning,
                                    enabled = !state.busy && state.hasRoot,
                                    onClick = { if (running) onStop() else onStart() },
                                    size = 86.dp
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            // Recessed Frosted Sliding Pill Outbound Mode Track (keeps visual spotlight on Bloom CTA!)
                            SlidingPillTabs(
                                options = listOf(
                                    ConnectedOption("rule", stringResource(R.string.mode_rule), Icons.AutoMirrored.Rounded.AltRoute),
                                    ConnectedOption("global", stringResource(R.string.mode_global), Icons.Rounded.Public),
                                    ConnectedOption("direct", stringResource(R.string.mode_direct), Icons.Rounded.NearMe)
                                ),
                                selected = proxyState.overview.outboundMode.lowercase(),
                                onSelect = onSwitchOutboundMode,
                                enabled = running && !transitioning,
                                height = 50.dp,
                                cornerRadius = 17.dp,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                frostedIndicator = true,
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
                    // Left Bento: Active Proxy Node (clean Stash/iOS widget proportions)
                    Surface(
                        modifier = Modifier
                            .weight(1.18f)
                            .height(126.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .tactileClickable(pressedScale = 0.975f, onClick = onOpenProxies),
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = specularCardBorder()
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
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = cleanGroupTitle.ifBlank { stringResource(R.string.overview_active_node) },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                LatencyPill(
                                    delayMs = activeNodeDelay,
                                    timedOut = activeNodeDelay == -1
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                val nodeDisplayText = if (running && resolvedLeaf.isNotBlank()) resolvedLeaf
                                else stringResource(if (running) R.string.overview_tap_select_node else R.string.status_stopped)
                                AnimatedContent(
                                    targetState = nodeDisplayText,
                                    transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 220) },
                                    label = "bentoActiveNode"
                                ) { display ->
                                    Text(
                                        text = display,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (running && groupCount > 0) {
                                            stringResource(R.string.overview_group_count, groupCount)
                                        } else {
                                            stringResource(R.string.overview_active_node)
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                        maxLines = 1
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Right Bento: Stacked Concentric Action Pills (with micro-subtitles & inline spinners)
                    Column(
                        modifier = Modifier
                            .weight(0.86f)
                            .height(126.dp),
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
                            subtitle = stringResource(R.string.action_restart_sub),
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

            // Flagship 1-RTT Connectivity Bento Card (2x2 spacious tiles + single-tile retest)
            item(key = "__connectivity") {
                ConnectivityCard(
                    latencies = state.latencies,
                    onRefreshAll = onRefreshLatency,
                    onRefreshSingle = onRefreshSingleLatency
                )
            }

            // Isolated Streaming & AI Unlock Detection Card (FlClash / Stash / Surge inspired)
            item(key = "__unlock") {
                MediaUnlockCard(
                    unlockStateFlow = unlockStateFlow,
                    onRunTests = onRunUnlockTests,
                    onRunSingleTest = onRunSingleUnlockTest,
                    onSelectCategory = onSelectUnlockCategory
                )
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
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = specularCardBorder(accent = if (kernel.updateAvailable) MaterialTheme.colorScheme.tertiary else null)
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

private val ROOT_MANAGER_CANDIDATES = listOf(
    "me.weishu.kernelsu" to "KernelSU",
    "com.rifsxd.ksunext" to "KernelSU Next",
    "me.weishu.kernelsu.next" to "KernelSU Next",
    "com.sukisu.ultra" to "SukiSU Ultra",
    "me.bmax.apatch" to "APatch",
    "com.topjohnwu.magisk" to "Magisk",
    "io.github.huskydg.magisk" to "Kitsune Mask"
)

private fun detectRootManager(context: Context): Pair<String, Intent>? {
    val pm = context.packageManager
    for ((pkg, label) in ROOT_MANAGER_CANDIDATES) {
        val intent = runCatching { pm.getLaunchIntentForPackage(pkg) }.getOrNull()
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return label to intent
        }
    }
    return null
}

/**
 * Isolated First-Time Setup Checklist Card.
 * Appears ONLY when Root, Mihomo Core, or Subscription Config is missing (and briefly finishes
 * Step 4 "Start Proxy" within that same setup session), then collapses smoothly to 0dp so
 * already-configured users experience zero visual clutter.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingChecklistSection(
    state: MainUiState,
    profilesStateFlow: StateFlow<ProfilesUiState>,
    onRetryRoot: () -> Unit,
    onInstallCoreEssentials: () -> Unit,
    onToggleGhproxy: (Boolean) -> Unit,
    onOpenAddProfile: () -> Unit,
    onStartProxy: () -> Unit
) {
    val profilesState by profilesStateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val rootOk = state.hasRoot
    val coreOk = rootOk && state.status.mihomoInstalled && state.kernelInfo.current != "not-installed"
    val configOk = rootOk && (state.status.hasValidConfig || profilesState.profiles.any { it.hasLocalFile })
    val running = state.status.running

    val readyForChecklist = state.rootChecked && (!rootOk || state.statusLoaded)
    val missingPrerequisites = readyForChecklist && (!rootOk || !coreOk || !configOk)

    var sawIncompleteInSession by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(missingPrerequisites) {
        if (missingPrerequisites) sawIncompleteInSession = true
    }
    LaunchedEffect(running, coreOk, configOk) {
        if (running && coreOk && configOk) sawIncompleteInSession = false
    }

    val visible = readyForChecklist && (missingPrerequisites || (sawIncompleteInSession && !running))

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects(220)),
        exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(180))
    ) {
        val completedCount = (if (rootOk) 1 else 0) +
            (if (coreOk) 1 else 0) +
            (if (configOk) 1 else 0) +
            (if (running) 1 else 0)
        val totalSteps = 4
        val progressTarget = completedCount.toFloat() / totalSteps.toFloat()
        val animatedProgress by animateFloatAsState(
            targetValue = progressTarget,
            animationSpec = AppMotion.defaultSpatial(),
            label = "setupProgress"
        )
        val detectedRootMgr = remember(rootOk) {
            if (!rootOk) detectRootManager(context) else null
        }

        val activeStep = when {
            !rootOk -> 1
            !coreOk -> 2
            !configOk -> 3
            else -> 4
        }

        val accentColor = if (!rootOk) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        val cardBorder = BorderStroke(
            width = 1.dp,
            color = accentColor.copy(alpha = if (!rootOk) 0.32f else 0.22f)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = cardBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header + progress badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (!rootOk) Icons.Rounded.WarningAmber else Icons.Rounded.RocketLaunch,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = stringResource(if (!rootOk) R.string.root_missing_title else R.string.setup_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(R.string.setup_progress, completedCount, totalSteps),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = accentColor
                            )
                        }
                    }

                    // Smooth progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0.06f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(accentColor)
                        )
                    }

                    // Step 1: Root Access
                    OnboardingStepItem(
                        stepNumber = 1,
                        title = stringResource(R.string.setup_step_root_title),
                        subtitle = if (rootOk) {
                            stringResource(R.string.setup_step_root_done)
                        } else {
                            stringResource(R.string.root_missing_ksu_hint)
                        },
                        completed = rootOk,
                        active = activeStep == 1,
                        errorAccent = !rootOk,
                        actions = if (!rootOk) {
                            {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (detectedRootMgr != null) {
                                        Button(
                                            onClick = {
                                                runCatching { context.startActivity(detectedRootMgr.second) }
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.root_open_manager, detectedRootMgr.first))
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = onRetryRoot,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(stringResource(R.string.action_retry))
                                    }
                                }
                            }
                        } else null
                    )

                    // Step 2: Install Mihomo Core + GeoX + Zashboard UI
                    val kernelVer = state.kernelInfo.current.takeIf { it.isNotBlank() && it != "not-installed" }
                        ?: state.status.version.takeIf { it.isNotBlank() }
                    OnboardingStepItem(
                        stepNumber = 2,
                        title = stringResource(R.string.setup_step_core_title),
                        subtitle = when {
                            coreOk && !kernelVer.isNullOrBlank() -> stringResource(R.string.setup_step_core_done, kernelVer)
                            coreOk -> stringResource(R.string.setup_step_core_done_generic)
                            else -> stringResource(R.string.setup_step_core_desc)
                        },
                        completed = coreOk,
                        active = activeStep == 2,
                        actions = if (activeStep == 2) {
                            {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onInstallCoreEssentials,
                                        enabled = !state.busy,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.SystemUpdateAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.setup_step_core_btn))
                                    }
                                    val mirrorOn = state.settings.useGhproxy
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .tactileClickable(
                                                enabled = !state.busy,
                                                pressedScale = 0.96f,
                                                onClick = { onToggleGhproxy(!mirrorOn) }
                                            ),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (mirrorOn) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (mirrorOn) Icons.Rounded.Check else Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = if (mirrorOn) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = stringResource(R.string.setup_mirror_chip),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (mirrorOn) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        } else null
                    )

                    // Step 3: Add First Subscription
                    OnboardingStepItem(
                        stepNumber = 3,
                        title = stringResource(R.string.setup_step_sub_title),
                        subtitle = if (configOk) {
                            stringResource(R.string.setup_step_sub_done)
                        } else {
                            stringResource(R.string.setup_step_sub_desc)
                        },
                        completed = configOk,
                        active = activeStep == 3,
                        actions = if (activeStep == 3) {
                            {
                                Button(
                                    onClick = onOpenAddProfile,
                                    enabled = !state.busy,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CloudDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.setup_step_sub_btn))
                                }
                            }
                        } else null
                    )

                    // Step 4: Start Proxy
                    OnboardingStepItem(
                        stepNumber = 4,
                        title = stringResource(R.string.setup_step_start_title),
                        subtitle = stringResource(R.string.setup_step_start_desc),
                        completed = running,
                        active = activeStep == 4,
                        actions = if (activeStep == 4) {
                            {
                                Button(
                                    onClick = onStartProxy,
                                    enabled = !state.busy,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.setup_step_start_btn))
                                }
                            }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepItem(
    stepNumber: Int,
    title: String,
    subtitle: String,
    completed: Boolean,
    active: Boolean,
    errorAccent: Boolean = false,
    actions: (@Composable () -> Unit)? = null
) {
    val containerColor = when {
        active -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.Transparent
    }
    val badgeBg = when {
        completed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        errorAccent -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val badgeFg = when {
        completed -> MaterialTheme.colorScheme.primary
        errorAccent -> MaterialTheme.colorScheme.error
        active -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (active) 12.dp else 4.dp,
                    vertical = if (active) 12.dp else 5.dp
                ),
            verticalAlignment = if (active) Alignment.Top else Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(top = if (active) 1.dp else 0.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = badgeFg,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = stepNumber.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = badgeFg
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else if (active) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    }
                )
                if (active || completed) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (active) 0.92f else 0.75f
                        )
                    )
                }
                if (actions != null) {
                    Spacer(Modifier.height(10.dp))
                    actions()
                }
            }
        }
    }
}

/**
 * Flagship 1-RTT Unified-Delay Connectivity Bento Card:
 * 2x2 spacious concentric tiles with individual tap-to-retest and live progressive status updates.
 */
@Composable
private fun ConnectivityCard(
    latencies: List<SiteLatency>,
    onRefreshAll: () -> Unit,
    onRefreshSingle: (String) -> Unit
) {
    val anyLoading = latencies.any { it.loading }
    val secondary = MaterialTheme.colorScheme.secondary

    TonalCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(secondary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = secondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.section_connectivity),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = stringResource(R.string.connectivity_unified_badge),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .tactileClickable(enabled = !anyLoading, pressedScale = 0.94f, onClick = onRefreshAll),
                shape = RoundedCornerShape(999.dp),
                color = secondary.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (anyLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.8.dp,
                            color = secondary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = secondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = stringResource(if (anyLoading) R.string.latency_testing else R.string.action_test),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = secondary
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            latencies.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { site ->
                        ConnectivityTile(
                            site = site,
                            onClick = { onRefreshSingle(site.url) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectivityTile(
    site: SiteLatency,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dotTarget = when {
        site.loading -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
        site.timedOut -> MaterialTheme.colorScheme.error
        site.delayMs == null || site.delayMs <= 0 -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        site.delayMs < 220 -> MaterialTheme.colorScheme.primary
        site.delayMs < 600 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }
    val siteDotColor by animateColorAsState(dotTarget, AppMotion.effects(220), label = "siteDotColor")
    val borderTarget = when {
        site.loading -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        site.delayMs != null && site.delayMs in 1..219 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        else -> Color.Transparent
    }
    val tileBorder by animateColorAsState(borderTarget, AppMotion.effects(220), label = "siteTileBorder")

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .tactileClickable(pressedScale = 0.965f, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (tileBorder.alpha > 0.01f) BorderStroke(0.85.dp, tileBorder) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(siteDotColor)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = site.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            LatencyPill(
                delayMs = site.delayMs,
                timedOut = site.timedOut,
                loading = site.loading
            )
        }
    }
}

/**
 * Isolated Streaming & AI Unlock Detection Card inspired by FlClash, Stash & Surge:
 * - On-demand concurrent probing (zero background network/battery wakeups).
 * - Exit IP & Cloudflare edge colo banner with tap-to-mask IP privacy toggle.
 * - Segmented unlock health distribution bar + category switcher (All / AI / Media).
 * - 2-column brand-coded service Bento grid + rich detail bottom sheet per service.
 */
@Composable
private fun MediaUnlockCard(
    unlockStateFlow: StateFlow<UnlockUiState>,
    onRunTests: (UnlockCategory) -> Unit,
    onRunSingleTest: (UnlockServiceId) -> Unit,
    onSelectCategory: (UnlockCategory) -> Unit
) {
    val unlockState by unlockStateFlow.collectAsStateWithLifecycle()
    var inspectedServiceId by rememberSaveable { mutableStateOf<UnlockServiceId?>(null) }
    var revealExitIp by rememberSaveable { mutableStateOf(false) }

    val visibleResults = remember(unlockState.results, unlockState.selectedCategory) {
        if (unlockState.selectedCategory == UnlockCategory.ALL) {
            unlockState.results
        } else {
            unlockState.results.filter { it.id.category == unlockState.selectedCategory }
        }
    }
    val unlockedCount = visibleResults.count { it.status == UnlockStatus.UNLOCKED }
    val partialCount = visibleResults.count { it.status == UnlockStatus.PARTIAL }
    val blockedCount = visibleResults.count {
        it.status == UnlockStatus.UNSUPPORTED || it.status == UnlockStatus.BLOCKED || it.status == UnlockStatus.ERROR
    }
    val doneCount = unlockedCount + partialCount + blockedCount
    val totalCount = visibleResults.size.coerceAtLeast(1)
    val anyTesting = unlockState.testing || visibleResults.any { it.status == UnlockStatus.TESTING }
    val showSummaryStrip = unlockState.exitNode.loading ||
        unlockState.exitNode.ip.isNotBlank() ||
        doneCount > 0 ||
        anyTesting

    inspectedServiceId?.let { activeId ->
        val liveResult = unlockState.results.firstOrNull { it.id == activeId }
        if (liveResult != null) {
            UnlockDetailBottomSheet(
                result = liveResult,
                exitNode = unlockState.exitNode,
                revealExitIp = revealExitIp,
                onDismiss = { inspectedServiceId = null },
                onRetest = { onRunSingleTest(activeId) }
            )
        }
    }

    val primary = MaterialTheme.colorScheme.primary

    TonalCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
        // Card Header + Live Summary Pill + Primary Tonal Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.section_unlock),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (anyTesting || doneCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    val okCount = unlockedCount + partialCount
                    val summaryColor = when {
                        anyTesting -> primary
                        okCount == totalCount -> primary
                        okCount > 0 -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = summaryColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (anyTesting) {
                                "$doneCount/$totalCount"
                            } else {
                                stringResource(R.string.unlock_summary_ratio, okCount, totalCount)
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = summaryColor,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .tactileClickable(enabled = !anyTesting, pressedScale = 0.94f) {
                        onRunTests(unlockState.selectedCategory)
                    },
                shape = RoundedCornerShape(999.dp),
                color = primary.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (anyTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.8.dp,
                            color = primary
                        )
                    } else {
                        Icon(
                            imageVector = if (doneCount > 0) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = stringResource(
                            when {
                                anyTesting -> R.string.unlock_action_testing
                                doneCount > 0 -> R.string.unlock_action_retest
                                else -> R.string.unlock_action_check
                            }
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = primary
                    )
                }
            }
        }

        // Animated Exit Node Banner + Unlock Health Distribution Bar
        AnimatedVisibility(
            visible = showSummaryStrip,
            enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects(200)),
            exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(160))
        ) {
            Column {
                Spacer(Modifier.height(11.dp))
                UnlockExitHealthStrip(
                    exitNode = unlockState.exitNode,
                    revealIp = revealExitIp,
                    onToggleRevealIp = { revealExitIp = !revealExitIp },
                    unlockedCount = unlockedCount,
                    partialCount = partialCount,
                    blockedCount = blockedCount,
                    totalCount = totalCount
                )
            }
        }

        Spacer(Modifier.height(11.dp))

        // Spring-Gliding Category Filter Capsule (All / AI / Streaming)
        SlidingPillTabs(
            options = listOf(
                ConnectedOption(UnlockCategory.ALL, stringResource(R.string.unlock_cat_all), Icons.Rounded.Apps),
                ConnectedOption(UnlockCategory.AI, stringResource(R.string.unlock_cat_ai), Icons.Rounded.SmartToy),
                ConnectedOption(UnlockCategory.STREAMING, stringResource(R.string.unlock_cat_streaming), Icons.Rounded.LiveTv)
            ),
            selected = unlockState.selectedCategory,
            onSelect = onSelectCategory,
            height = 36.dp,
            cornerRadius = 13.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            frostedIndicator = true
        )

        Spacer(Modifier.height(10.dp))

        // Symmetrical 2-Column Service Bento Grid (zero orphan rows across all 3 tabs!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(AppMotion.defaultSpatial()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleResults.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        UnlockServiceTile(
                            result = item,
                            onClick = {
                                when (item.status) {
                                    UnlockStatus.IDLE -> onRunSingleTest(item.id)
                                    UnlockStatus.TESTING -> Unit
                                    else -> inspectedServiceId = item.id
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = doneCount == 0 && !anyTesting,
            enter = fadeIn(AppMotion.effects(180)),
            exit = fadeOut(AppMotion.effects(140))
        ) {
            Text(
                text = stringResource(R.string.unlock_idle_hint),
                modifier = Modifier.padding(top = 10.dp, start = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun UnlockExitHealthStrip(
    exitNode: com.finalpi.clashformagisk.data.ExitNodeInfo,
    revealIp: Boolean,
    onToggleRevealIp: () -> Unit,
    unlockedCount: Int,
    partialCount: Int,
    blockedCount: Int,
    totalCount: Int
) {
    val totalF = totalCount.coerceAtLeast(1).toFloat()
    val okFrac by animateFloatAsState(unlockedCount / totalF, AppMotion.effects(320), label = "ulOk")
    val partFrac by animateFloatAsState(partialCount / totalF, AppMotion.effects(320), label = "ulPart")
    val blockFrac by animateFloatAsState(blockedCount / totalF, AppMotion.effects(320), label = "ulBlock")
    val idleFrac by animateFloatAsState(
        (totalCount - unlockedCount - partialCount - blockedCount).coerceAtLeast(0) / totalF,
        AppMotion.effects(320),
        label = "ulIdle"
    )

    val flag = remember(exitNode.regionCode) { UnlockChecker.countryCodeToFlag(exitNode.regionCode) }
    val displayIp = remember(exitNode.ip, revealIp) {
        if (revealIp) exitNode.ip else UnlockChecker.maskIpAddress(exitNode.ip)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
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
                    if (exitNode.loading && exitNode.ip.isBlank()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.6.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.unlock_exit_detecting),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    } else if (exitNode.regionCode.isNotBlank() || exitNode.ip.isNotBlank()) {
                        val regionBadge = buildList {
                            if (flag.isNotEmpty() && exitNode.regionCode.isNotEmpty()) {
                                add("$flag ${exitNode.regionCode}")
                            } else if (exitNode.regionCode.isNotEmpty()) {
                                add(exitNode.regionCode)
                            }
                            if (exitNode.colo.isNotEmpty()) add(exitNode.colo)
                        }.joinToString(" · ")
                        if (regionBadge.isNotEmpty()) {
                            Text(
                                text = regionBadge,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                        if (displayIp.isNotEmpty()) {
                            Spacer(Modifier.width(7.dp))
                            Surface(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clip(RoundedCornerShape(8.dp))
                                    .tactileClickable(pressedScale = 0.95f, onClick = onToggleRevealIp),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = displayIp,
                                        modifier = Modifier.weight(1f, fill = false),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = if (revealIp) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.unlock_exit_unavailable),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Compact color-coded legend counters
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (unlockedCount > 0) {
                        UnlockCounterDot(count = unlockedCount, color = MaterialTheme.colorScheme.primary)
                    }
                    if (partialCount > 0) {
                        UnlockCounterDot(count = partialCount, color = MaterialTheme.colorScheme.tertiary)
                    }
                    if (blockedCount > 0) {
                        UnlockCounterDot(count = blockedCount, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Smooth segmented Unlock Health Distribution Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f))
            ) {
                if (okFrac > 0.002f) {
                    Box(
                        modifier = Modifier
                            .weight(okFrac)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                if (partFrac > 0.002f) {
                    Box(
                        modifier = Modifier
                            .weight(partFrac)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                }
                if (blockFrac > 0.002f) {
                    Box(
                        modifier = Modifier
                            .weight(blockFrac)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.error)
                    )
                }
                if (idleFrac > 0.002f) {
                    Box(
                        modifier = Modifier
                            .weight(idleFrac)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun UnlockCounterDot(count: Int, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = color
        )
    }
}

@Composable
private fun UnlockServiceTile(
    result: UnlockServiceResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val brandColor = remember(result.id, isDark) {
        if (result.id == UnlockServiceId.GROK && !isDark) {
            Color(0xFF334155)
        } else {
            Color(result.id.brandColorHex)
        }
    }

    val statusTintTarget = when (result.status) {
        UnlockStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
        UnlockStatus.TESTING -> MaterialTheme.colorScheme.primary
        UnlockStatus.UNLOCKED -> MaterialTheme.colorScheme.primary
        UnlockStatus.PARTIAL -> MaterialTheme.colorScheme.tertiary
        UnlockStatus.UNSUPPORTED, UnlockStatus.BLOCKED, UnlockStatus.ERROR -> MaterialTheme.colorScheme.error
    }
    val statusTint by animateColorAsState(statusTintTarget, AppMotion.effects(220), label = "unlockTileTint")

    val borderTarget = when (result.status) {
        UnlockStatus.UNLOCKED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
        UnlockStatus.PARTIAL -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.26f)
        UnlockStatus.TESTING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
        else -> Color.Transparent
    }
    val tileBorder by animateColorAsState(borderTarget, AppMotion.effects(220), label = "unlockTileBorder")

    val badgeLabel = when (result.status) {
        UnlockStatus.IDLE -> "—"
        UnlockStatus.TESTING -> "__loading__"
        UnlockStatus.UNLOCKED -> {
            val flag = UnlockChecker.countryCodeToFlag(result.regionCode)
            when {
                flag.isNotEmpty() && result.regionCode.isNotEmpty() -> "$flag ${result.regionCode}"
                result.regionCode.isNotEmpty() -> result.regionCode
                else -> stringResource(R.string.unlock_badge_yes)
            }
        }
        UnlockStatus.PARTIAL -> when (result.note) {
            UnlockNote.ORIGINALS_ONLY -> stringResource(R.string.unlock_badge_originals)
            UnlockNote.API_ONLY -> stringResource(R.string.unlock_badge_api_only)
            else -> stringResource(R.string.unlock_badge_partial)
        }
        UnlockStatus.UNSUPPORTED -> stringResource(R.string.unlock_badge_unsupported)
        UnlockStatus.BLOCKED -> stringResource(R.string.unlock_badge_blocked)
        UnlockStatus.ERROR -> stringResource(R.string.unlock_badge_error)
    }

    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .tactileClickable(pressedScale = 0.965f, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (tileBorder.alpha > 0.01f) BorderStroke(0.85.dp, tileBorder) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(brandColor.copy(alpha = if (isDark) 0.18f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = result.id.badgeGlyph,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (result.id.badgeGlyph.length > 1) 10.5.sp else 12.5.sp
                        ),
                        color = brandColor,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    text = result.id.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(4.dp))

            Surface(
                modifier = Modifier.animateContentSize(AppMotion.fastSpatial()),
                shape = RoundedCornerShape(999.dp),
                color = if (result.status == UnlockStatus.IDLE) {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
                } else {
                    statusTint.copy(alpha = 0.15f)
                }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = badgeLabel,
                        transitionSpec = {
                            (fadeIn(AppMotion.effects(150)) + scaleIn(AppMotion.fastSpatial(), 0.86f)) togetherWith
                                (fadeOut(AppMotion.effects(110)) + scaleOut(AppMotion.fastSpatial(), 0.86f))
                        },
                        label = "unlockBadgeAnim"
                    ) { content ->
                        if (content == "__loading__") {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = statusTint
                            )
                        } else {
                            Text(
                                text = content,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = statusTint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnlockDetailBottomSheet(
    result: UnlockServiceResult,
    exitNode: com.finalpi.clashformagisk.data.ExitNodeInfo,
    revealExitIp: Boolean,
    onDismiss: () -> Unit,
    onRetest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val brandColor = if (result.id == UnlockServiceId.GROK && !isDark) {
        Color(0xFF334155)
    } else {
        Color(result.id.brandColorHex)
    }
    val statusColor = when (result.status) {
        UnlockStatus.UNLOCKED -> MaterialTheme.colorScheme.primary
        UnlockStatus.PARTIAL -> MaterialTheme.colorScheme.tertiary
        UnlockStatus.TESTING -> MaterialTheme.colorScheme.primary
        UnlockStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
        UnlockStatus.UNSUPPORTED, UnlockStatus.BLOCKED, UnlockStatus.ERROR -> MaterialTheme.colorScheme.error
    }
    val statusTitleRes = when (result.status) {
        UnlockStatus.UNLOCKED -> R.string.unlock_status_unlocked
        UnlockStatus.PARTIAL -> when (result.note) {
            UnlockNote.ORIGINALS_ONLY -> R.string.unlock_status_originals
            UnlockNote.API_ONLY -> R.string.unlock_status_api_only
            else -> R.string.unlock_status_partial
        }
        UnlockStatus.UNSUPPORTED -> R.string.unlock_status_unsupported
        UnlockStatus.BLOCKED -> R.string.unlock_status_blocked
        UnlockStatus.ERROR -> R.string.unlock_status_error
        UnlockStatus.TESTING -> R.string.unlock_action_testing
        UnlockStatus.IDLE -> R.string.unlock_status_idle
    }
    val noteDescRes = when (result.note) {
        UnlockNote.FULL_ACCESS -> R.string.unlock_note_full
        UnlockNote.ORIGINALS_ONLY -> R.string.unlock_note_originals
        UnlockNote.API_ONLY -> R.string.unlock_note_api_only
        UnlockNote.REGION_RESTRICTED -> R.string.unlock_note_region
        UnlockNote.IP_BANNED -> R.string.unlock_note_banned
        UnlockNote.WAF_CHALLENGE -> R.string.unlock_note_waf
        UnlockNote.RATE_LIMITED -> R.string.unlock_note_rate_limited
        UnlockNote.NETWORK_ERROR -> R.string.unlock_note_network
        UnlockNote.NONE -> R.string.unlock_idle_hint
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
            // Brand Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(brandColor.copy(alpha = if (isDark) 0.18f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = result.id.badgeGlyph,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = brandColor
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.id.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            if (result.id.category == UnlockCategory.AI) R.string.unlock_cat_ai_full
                            else R.string.unlock_cat_streaming_full
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (result.status == UnlockStatus.TESTING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.2.dp,
                        color = statusColor
                    )
                }
            }

            // Status Explanation Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = statusColor.copy(alpha = 0.12f),
                border = BorderStroke(0.85.dp, statusColor.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(statusTitleRes),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                    Text(
                        text = stringResource(noteDescRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }

            // Metadata Bento Row: Detected Region + Probe Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(modifier = Modifier.padding(13.dp)) {
                        Text(
                            text = stringResource(R.string.unlock_detail_region),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        val flag = UnlockChecker.countryCodeToFlag(result.regionCode)
                        Text(
                            text = when {
                                flag.isNotEmpty() && result.regionCode.isNotEmpty() -> "$flag ${result.regionCode}"
                                result.regionCode.isNotEmpty() -> result.regionCode
                                else -> "—"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(modifier = Modifier.padding(13.dp)) {
                        Text(
                            text = stringResource(R.string.unlock_detail_latency),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = result.latencyMs?.let { "$it ms" } ?: "—",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (result.detailText.isNotBlank() || exitNode.ip.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (result.detailText.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.unlock_detail_probe),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = result.detailText,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (exitNode.ip.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.unlock_detail_exit_ip),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val ipLabel = if (revealExitIp) exitNode.ip else UnlockChecker.maskIpAddress(exitNode.ip)
                                Text(
                                    text = if (exitNode.colo.isNotBlank()) "$ipLabel (${exitNode.colo})" else ipLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = onRetest,
                enabled = result.status != UnlockStatus.TESTING,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.unlock_action_retest_single))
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
                        RollingNumberText(
                            text = traffic.activeConnections.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (traffic.activeConnections > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            suffix = stringResource(R.string.traffic_connections, traffic.activeConnections)
                                .removePrefix(traffic.activeConnections.toString()),
                            suffixStyle = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            suffixColor = if (traffic.activeConnections > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            numericValueHint = traffic.activeConnections.toDouble()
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
    val activeFlowBorder by animateColorAsState(
        targetValue = if (bytesPerSec > 0L) accentColor.copy(alpha = 0.28f) else Color.Transparent,
        animationSpec = AppMotion.effects(320),
        label = "speedTileFlowBorder"
    )

    Surface(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (activeFlowBorder.alpha > 0.01f) BorderStroke(0.85.dp, activeFlowBorder) else null
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Upper Telemetry Header + Baseline-Locked Apple Rolling Readout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 12.dp, top = 11.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = totalStr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
                RollingNumberText(
                    text = valueStr,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    suffix = " $unitStr",
                    suffixStyle = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    suffixColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    numericValueHint = bytesPerSec.toDouble()
                )
            }

            // Dedicated lower wave stage (completely clean & unobstructed!)
            MiniAreaSparkline(
                history = history,
                lineColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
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
        subtitle = stringResource(R.string.action_update_sub_sub),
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
    subtitle: String = "",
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
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = specularCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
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
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
                    }
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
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

private val BUSYBOX_HOURS_REGEX = Regex("^(\\d+)h(\\d{1,2})$", RegexOption.IGNORE_CASE)
private val BUSYBOX_DAYS_REGEX = Regex("^(\\d+)d(\\d{1,2})$", RegexOption.IGNORE_CASE)
private val COLON_MMSS_REGEX = Regex("^(\\d{1,2}):(\\d{2})$")
private val COLON_HHMMSS_REGEX = Regex("^(\\d+):(\\d{2}):(\\d{2})$")
private val COLON_D_HHMMSS_REGEX = Regex("^(\\d+)-(\\d{1,2}):(\\d{2}):(\\d{2})$")

/**
 * Formats BusyBox / Toybox `ps -o etime` strings cleanly (e.g. `8h12` -> `8h 12m`, `2d05` -> `2d 05h`)
 * and returns monotonic total seconds so [RollingNumberText] always rolls upward across unit boundaries.
 */
internal fun formatUptimeDisplay(raw: String): Pair<String, Double?> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return "" to null

    BUSYBOX_HOURS_REGEX.matchEntire(trimmed)?.let { m ->
        val h = m.groupValues[1].toLongOrNull() ?: return trimmed to null
        val min = m.groupValues[2].toLongOrNull() ?: return trimmed to null
        val display = "${h}h ${m.groupValues[2].padStart(2, '0')}m"
        return display to (h * 3600L + min * 60L).toDouble()
    }
    BUSYBOX_DAYS_REGEX.matchEntire(trimmed)?.let { m ->
        val d = m.groupValues[1].toLongOrNull() ?: return trimmed to null
        val h = m.groupValues[2].toLongOrNull() ?: return trimmed to null
        val display = "${d}d ${m.groupValues[2].padStart(2, '0')}h"
        return display to (d * 86400L + h * 3600L).toDouble()
    }
    COLON_D_HHMMSS_REGEX.matchEntire(trimmed)?.let { m ->
        val d = m.groupValues[1].toLongOrNull() ?: return trimmed to null
        val h = m.groupValues[2].toLongOrNull() ?: return trimmed to null
        val min = m.groupValues[3].toLongOrNull() ?: return trimmed to null
        val sec = m.groupValues[4].toLongOrNull() ?: return trimmed to null
        val display = "${d}d ${h.toString().padStart(2, '0')}h"
        return display to (d * 86400L + h * 3600L + min * 60L + sec).toDouble()
    }
    COLON_HHMMSS_REGEX.matchEntire(trimmed)?.let { m ->
        val h = m.groupValues[1].toLongOrNull() ?: return trimmed to null
        val min = m.groupValues[2].toLongOrNull() ?: return trimmed to null
        val sec = m.groupValues[3].toLongOrNull() ?: return trimmed to null
        val display = "${h}h ${m.groupValues[2]}m"
        return display to (h * 3600L + min * 60L + sec).toDouble()
    }
    COLON_MMSS_REGEX.matchEntire(trimmed)?.let { m ->
        val min = m.groupValues[1].toLongOrNull() ?: return trimmed to null
        val sec = m.groupValues[2].toLongOrNull() ?: return trimmed to null
        return trimmed to (min * 60L + sec).toDouble()
    }
    return trimmed to null
}
