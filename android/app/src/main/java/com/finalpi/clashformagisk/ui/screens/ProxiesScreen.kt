package com.finalpi.clashformagisk.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ProxyGroup
import com.finalpi.clashformagisk.data.ProxyNode
import com.finalpi.clashformagisk.data.ProxyOverview
import com.finalpi.clashformagisk.data.ProxySortMode
import com.finalpi.clashformagisk.data.ProxyViewMode
import com.finalpi.clashformagisk.ui.ProxyUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.AppSheetDragHandle
import com.finalpi.clashformagisk.ui.components.AppSheetShape
import com.finalpi.clashformagisk.ui.components.BloomCardBackdrop
import com.finalpi.clashformagisk.ui.components.BloomPowerButton
import com.finalpi.clashformagisk.ui.components.ConnectedButtonGroup
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.GroupBadgeIcon
import com.finalpi.clashformagisk.ui.components.LatencyHealthBar
import com.finalpi.clashformagisk.ui.components.LatencyPill
import com.finalpi.clashformagisk.ui.components.SheetToastPortal
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.formatProtocolShort
import com.finalpi.clashformagisk.ui.components.rememberShimmerBrush
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import com.finalpi.clashformagisk.ui.components.splitLeadingEmoji
import com.finalpi.clashformagisk.ui.components.tactileClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ProxiesBodyState {
    STOPPED_OR_STARTING,
    LOADING_SKELETON,
    EMPTY_GROUPS,
    LIVE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProxiesScreen(
    running: Boolean,
    serviceTransition: String?,
    busy: Boolean,
    hasRoot: Boolean,
    proxyState: ProxyUiState,
    boardGridState: LazyGridState = rememberLazyGridState(),
    bottomContentPadding: Dp = 28.dp,
    onRefreshProxies: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectNode: (groupName: String, nodeName: String) -> Unit,
    onTestGroupDelay: (String) -> Unit,
    onTestSingleNode: (String) -> Unit,
    onSetViewMode: (ProxyViewMode) -> Unit,
    onSetSortMode: (ProxySortMode) -> Unit,
    onSetColumns: (Int) -> Unit,
    onSetHideTimeout: (Boolean) -> Unit,
    onSwitchMode: (String) -> Unit,
    onStartService: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showGroupJumpSheet by remember { mutableStateOf(false) }
    var showDisplayOptionsSheet by remember { mutableStateOf(false) }
    var locateTrigger by remember { mutableIntStateOf(0) }

    // Focus Node Picker sheet stack (supports smooth breadcrumb drill-down into nested sub-groups!)
    val pickerStack = remember { mutableStateListOf<String>() }
    var pickerInitialQuery by remember { mutableStateOf("") }

    val groups = proxyState.overview.groups
    val activeGroupIndex = remember(groups, proxyState.selectedGroupName) {
        groups.indexOfFirst { it.name == proxyState.selectedGroupName }.coerceAtLeast(0)
    }
    val activeGroup = groups.getOrNull(activeGroupIndex)
    val haptics = LocalHapticFeedback.current

    fun openGroupPicker(groupName: String, prefillQuery: String = "") {
        onSelectGroup(groupName)
        pickerInitialQuery = prefillQuery
        pickerStack.clear()
        pickerStack.add(groupName)
    }

    // Focus Node Picker ModalBottomSheet (Zashboard Mobile + Stash ergonomics!)
    if (pickerStack.isNotEmpty() && running) {
        GroupNodePickerSheet(
            groupStack = pickerStack,
            initialQuery = pickerInitialQuery,
            proxyState = proxyState,
            onPushSubGroup = { subGroupName ->
                onSelectGroup(subGroupName)
                pickerStack.add(subGroupName)
            },
            onPopGroup = {
                if (pickerStack.size > 1) {
                    pickerStack.removeAt(pickerStack.lastIndex)
                } else {
                    pickerStack.clear()
                }
            },
            onSelectNode = onSelectNode,
            onTestGroupDelay = onTestGroupDelay,
            onTestSingleNode = onTestSingleNode,
            onSetSortMode = onSetSortMode,
            onSetColumns = onSetColumns,
            onDismiss = { pickerStack.clear() }
        )
    }

    if (showDisplayOptionsSheet) {
        ProxyDisplayOptionsSheet(
            viewMode = proxyState.viewMode,
            sortMode = proxyState.sortMode,
            columns = proxyState.columns,
            hideTimeout = proxyState.hideTimeout,
            onSetViewMode = onSetViewMode,
            onSetSortMode = onSetSortMode,
            onSetColumns = onSetColumns,
            onSetHideTimeout = onSetHideTimeout,
            onOpenDashboard = {
                showDisplayOptionsSheet = false
                onOpenDashboard()
            },
            onDismiss = { showDisplayOptionsSheet = false }
        )
    }

    if (showGroupJumpSheet && groups.isNotEmpty()) {
        GroupJumpSheet(
            groups = groups,
            overview = proxyState.overview,
            selectedGroupName = activeGroup?.name.orEmpty(),
            onSelectGroup = { name ->
                onSelectGroup(name)
                showGroupJumpSheet = false
            },
            onDismiss = { showGroupJumpSheet = false }
        )
    }

    val bodyState = when {
        !running -> ProxiesBodyState.STOPPED_OR_STARTING
        groups.isEmpty() && proxyState.loading -> ProxiesBodyState.LOADING_SKELETON
        groups.isEmpty() -> ProxiesBodyState.EMPTY_GROUPS
        else -> ProxiesBodyState.LIVE
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Minimal, High-Clarity Top Header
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
                label = "proxiesHeaderSearch"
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
                                        text = stringResource(R.string.proxies_search_hint_global),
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
                        text = stringResource(R.string.title_proxies),
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (!searchExpanded) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (bodyState == ProxiesBodyState.LIVE && proxyState.viewMode == ProxyViewMode.TABS) {
                        IconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            locateTrigger++
                        }) {
                            Icon(
                                Icons.Rounded.MyLocation,
                                contentDescription = stringResource(R.string.proxies_locate_active),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    if (bodyState == ProxiesBodyState.LIVE) {
                        IconButton(onClick = { searchExpanded = true }) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = if (proxyState.viewMode == ProxyViewMode.BOARD) ProxyViewMode.TABS else ProxyViewMode.BOARD
                            onSetViewMode(next)
                        }) {
                            Icon(
                                imageVector = if (proxyState.viewMode == ProxyViewMode.BOARD) Icons.Rounded.Tab else Icons.Rounded.GridView,
                                contentDescription = stringResource(R.string.proxies_view_style),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    IconButton(onClick = { showDisplayOptionsSheet = true }) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.proxies_display_options),
                            tint = if (proxyState.sortMode != ProxySortMode.DEFAULT || proxyState.hideTimeout) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        // Unified Frosted Sliding Capsule Outbound Mode Selector
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            SlidingPillTabs(
                options = listOf(
                    ConnectedOption("rule", stringResource(R.string.mode_rule), Icons.AutoMirrored.Rounded.AltRoute),
                    ConnectedOption("global", stringResource(R.string.mode_global), Icons.Rounded.Public),
                    ConnectedOption("direct", stringResource(R.string.mode_direct), Icons.Rounded.NearMe)
                ),
                selected = proxyState.overview.outboundMode.lowercase(),
                onSelect = onSwitchMode,
                enabled = running && serviceTransition == null,
                height = 41.dp,
                cornerRadius = 15.dp,
                frostedIndicator = true
            )
        }

        // Calm notice when Direct mode is active
        AnimatedVisibility(
            visible = running && proxyState.overview.outboundMode.equals("direct", ignoreCase = true),
            enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
            exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NearMe,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.proxies_direct_mode_notice),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Smooth Shared-Axis Z transitions across Stopped/Starting -> Shimmer -> Live Proxies
        AnimatedContent(
            targetState = bodyState,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                AppMotion.sharedAxisZ(forward = targetState.ordinal >= initialState.ordinal, durationMillis = 300)
            },
            label = "proxiesBodyState"
        ) { currentBody ->
            when (currentBody) {
                ProxiesBodyState.STOPPED_OR_STARTING -> ProxiesLaunchHero(
                    serviceTransition = serviceTransition,
                    busy = busy,
                    hasRoot = hasRoot,
                    bottomContentPadding = bottomContentPadding,
                    onStartService = onStartService
                )
                ProxiesBodyState.LOADING_SKELETON -> ProxiesLoadingSkeleton()
                ProxiesBodyState.EMPTY_GROUPS -> PullToRefreshBox(
                    isRefreshing = proxyState.loading,
                    onRefresh = onRefreshProxies,
                    modifier = Modifier.fillMaxSize()
                ) {
                    ProxiesEmptyGroupsCard(
                        error = proxyState.error,
                        onRefreshProxies = onRefreshProxies
                    )
                }
                ProxiesBodyState.LIVE -> AnimatedContent(
                    targetState = proxyState.viewMode,
                    transitionSpec = {
                        AppMotion.sharedAxisZ(forward = targetState == ProxyViewMode.TABS, durationMillis = 250)
                    },
                    label = "proxyViewModeSwitch"
                ) { mode ->
                    when (mode) {
                        ProxyViewMode.BOARD -> ProxiesStrategyBoardView(
                            groups = groups,
                            proxyState = proxyState,
                            searchQuery = searchQuery,
                            gridState = boardGridState,
                            bottomContentPadding = bottomContentPadding,
                            onRefreshProxies = onRefreshProxies,
                            onOpenGroup = { groupName ->
                                val q = searchQuery.trim()
                                val groupMatches = q.isNotEmpty() && groupName.contains(q, ignoreCase = true)
                                openGroupPicker(groupName, prefillQuery = if (groupMatches) "" else q)
                            },
                            onTestGroupDelay = onTestGroupDelay
                        )
                        ProxyViewMode.TABS -> ProxiesTabPagerView(
                            groups = groups,
                            proxyState = proxyState,
                            searchQuery = searchQuery,
                            locateTrigger = locateTrigger,
                            bottomContentPadding = bottomContentPadding,
                            onSelectGroup = onSelectGroup,
                            onOpenGroupJump = { showGroupJumpSheet = true },
                            onRefreshProxies = onRefreshProxies,
                            onSelectNode = onSelectNode,
                            onTestGroupDelay = onTestGroupDelay,
                            onTestSingleNode = onTestSingleNode
                        )
                    }
                }
            }
        }
    }
}

/**
 * FLAGSHIP DEFAULT LAYOUT (Zashboard Mobile + Stash + iOS HomeKit Card Board):
 * - Top full-width Featured Routing Chain Hero Card showing the primary group -> sub-group -> leaf node!
 * - Clean 2-column Strategy Group Board below showing 8-10 groups on screen at once!
 * - Each card shows emoji badge, title, active node, 1-tap tappable latency pill, and Zashboard health bar.
 * - Tap ANY card (or any segment of the routing chain) to open the Focus Node Picker sheet immediately!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProxiesStrategyBoardView(
    groups: List<ProxyGroup>,
    proxyState: ProxyUiState,
    searchQuery: String,
    gridState: LazyGridState,
    bottomContentPadding: Dp,
    onRefreshProxies: () -> Unit,
    onOpenGroup: (String) -> Unit,
    onTestGroupDelay: (String) -> Unit
) {
    val overview = proxyState.overview
    val q = searchQuery.trim()
    val groupLookup = remember(groups) { groups.associateBy { it.name } }

    val primaryGroup = remember(groups, overview.outboundMode) {
        if (overview.outboundMode.equals("global", ignoreCase = true)) {
            groups.find { it.name == "GLOBAL" } ?: groups.firstOrNull()
        } else {
            groups.firstOrNull { it.isSelectable && it.name != "GLOBAL" } ?: groups.firstOrNull()
        }
    }

    val filteredGroups = remember(groups, primaryGroup, q) {
        val base = if (q.isEmpty() && primaryGroup != null) {
            groups.filter { it.name != primaryGroup.name }
        } else {
            groups
        }
        if (q.isEmpty()) {
            base.map { it to 0 }
        } else {
            base.mapNotNull { g ->
                val nameMatch = g.name.contains(q, ignoreCase = true) || g.now.contains(q, ignoreCase = true)
                val nodeMatches = g.all.count { it.contains(q, ignoreCase = true) }
                if (nameMatch || nodeMatches > 0) g to nodeMatches else null
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = proxyState.loading,
        onRefresh = onRefreshProxies,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Full-Width Featured Primary Routing Chain Hero Card (when not searching)
            if (q.isEmpty() && primaryGroup != null) {
                item(key = "__featured_primary", span = { GridItemSpan(2) }) {
                    FeaturedRoutingHeroCard(
                        primaryGroup = primaryGroup,
                        overview = overview,
                        groupLookup = groupLookup,
                        testing = proxyState.testingGroupName == primaryGroup.name,
                        onOpenGroup = onOpenGroup,
                        onTestGroupDelay = { onTestGroupDelay(primaryGroup.name) }
                    )
                }

                if (filteredGroups.isNotEmpty()) {
                    item(key = "__board_section_hdr", span = { GridItemSpan(2) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.proxies_board_all_groups),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.proxies_board_tap_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            if (filteredGroups.isEmpty() && q.isNotEmpty()) {
                item(key = "__no_match_board", span = { GridItemSpan(2) }) {
                    TonalCard(contentPadding = 24.dp) {
                        Text(
                            text = stringResource(R.string.proxies_no_match),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = filteredGroups,
                    key = { (group, _) -> "board::${group.name}" }
                ) { (group, matchCount) ->
                    StrategyGroupTile(
                        group = group,
                        overview = overview,
                        matchCount = matchCount,
                        testing = proxyState.testingGroupName == group.name,
                        onClick = { onOpenGroup(group.name) },
                        onTestDelay = { onTestGroupDelay(group.name) },
                        modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                    )
                }
            }
        }
    }
}

/**
 * Full-width featured primary proxy card showing the interactive routing chain:
 * e.g. [🚀 节点选择] -> [🇭🇰 香港节点] -> [香港 01] — tapping ANY group in the chain opens it directly!
 */
@Composable
private fun FeaturedRoutingHeroCard(
    primaryGroup: ProxyGroup,
    overview: ProxyOverview,
    groupLookup: Map<String, ProxyGroup>,
    testing: Boolean,
    onOpenGroup: (String) -> Unit,
    onTestGroupDelay: () -> Unit
) {
    val chain = remember(primaryGroup, overview) { overview.resolveChain(primaryGroup.name) }
    val leafNode = chain.lastOrNull().orEmpty()
    val leafDelay = remember(leafNode, overview.nodes) { overview.nodes[leafNode]?.delayMs }
    val (_, cleanTitle) = remember(primaryGroup.name) { splitLeadingEmoji(primaryGroup.name) }

    val heroGradTop = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
    val heroGradBottom = MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .tactileClickable(pressedScale = 0.985f) { onOpenGroup(primaryGroup.name) },
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        border = specularCardBorder(accent = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(heroGradTop, heroGradBottom)))
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GroupBadgeIcon(
                    groupName = primaryGroup.name,
                    size = 44.dp,
                    cornerRadius = 14.dp,
                    highlighted = true
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cleanTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = stringResource(R.string.proxies_primary_badge),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    AnimatedContent(
                        targetState = leafNode.ifBlank { primaryGroup.now },
                        transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 220) },
                        label = "featuredLeafNode"
                    ) { activeLeaf ->
                        Text(
                            text = activeLeaf,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Independent 1-tap latency / speedtest pill
                GroupLatencyChip(
                    delayMs = leafDelay,
                    testing = testing,
                    onClick = onTestGroupDelay
                )
            }

            // Interactive Routing Chain Breadcrumbs (tap any sub-group directly!)
            if (chain.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    chain.forEachIndexed { idx, stepName ->
                        val isGroupStep = stepName in groupLookup
                        val isLast = idx == chain.lastIndex
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .then(
                                    if (isGroupStep) {
                                        Modifier.tactileClickable(pressedScale = 0.95f) { onOpenGroup(stepName) }
                                    } else {
                                        Modifier
                                    }
                                ),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isLast) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = stepName,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isLast) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isLast) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            LatencyHealthBar(group = primaryGroup, overview = overview, height = 4.5.dp)
        }
    }
}

/**
 * Clean 2-column Strategy Group Tile (Zashboard Mobile + Control Center feel):
 * Lets the user scan 8-10 groups at a glance, see who is selected + latency + health,
 * tap the latency chip for instant group speedtest, or tap the card to pick a node.
 */
@Composable
private fun StrategyGroupTile(
    group: ProxyGroup,
    overview: ProxyOverview,
    matchCount: Int,
    testing: Boolean,
    onClick: () -> Unit,
    onTestDelay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (_, cleanTitle) = remember(group.name) { splitLeadingEmoji(group.name) }
    val resolvedLeaf = remember(group.now, overview) {
        if (group.now.isBlank()) "" else overview.resolveLeafNode(group.now)
    }
    val activeDelay = remember(resolvedLeaf, overview.nodes) {
        overview.nodes[resolvedLeaf]?.delayMs
    }
    val activeDisplay = remember(group.now, resolvedLeaf) {
        when {
            resolvedLeaf.isNotBlank() && resolvedLeaf != group.now -> resolvedLeaf
            group.now.isNotBlank() -> group.now
            else -> "—"
        }
    }

    val testingBorder by animateColorAsState(
        targetValue = if (testing) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = AppMotion.effects(220),
        label = "groupTileTestingBorder"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(RoundedCornerShape(22.dp))
            .tactileClickable(pressedScale = 0.968f, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (testingBorder.alpha > 0.01f) BorderStroke(1.2.dp, testingBorder) else specularCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top row: Concentric Emoji Badge + Tappable Latency/Test Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GroupBadgeIcon(
                    groupName = group.name,
                    size = 34.dp,
                    cornerRadius = 11.dp
                )
                GroupLatencyChip(
                    delayMs = activeDelay,
                    testing = testing,
                    onClick = onTestDelay
                )
            }

            // Middle: Group Title + Active Node
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = cleanTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (matchCount > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "+$matchCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedContent(
                        targetState = activeDisplay,
                        transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 200) },
                        label = "tileActiveNode",
                        modifier = Modifier.weight(1f)
                    ) { nodeLabel ->
                        Text(
                            text = nodeLabel,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${group.all.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    )
                }
            }

            // Bottom: Zashboard Latency Health Bar
            LatencyHealthBar(group = group, overview = overview, height = 3.5.dp)
        }
    }
}

@Composable
private fun GroupLatencyChip(
    delayMs: Int?,
    testing: Boolean,
    onClick: () -> Unit
) {
    val targetTint = when {
        testing -> MaterialTheme.colorScheme.primary
        delayMs == null -> MaterialTheme.colorScheme.onSurfaceVariant
        delayMs < 0 -> MaterialTheme.colorScheme.error
        else -> delayTintOf(delayMs)
    }
    val tint by animateColorAsState(targetTint, AppMotion.effects(200), label = "grpLatTint")
    val stateKey = when {
        testing -> "__testing__"
        delayMs == null -> "__idle__"
        delayMs < 0 -> "__timeout__"
        else -> "${delayMs}ms"
    }
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(enabled = !testing, onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.13f)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = stateKey,
                transitionSpec = {
                    (fadeIn(AppMotion.effects(160)) + scaleIn(AppMotion.fastSpatial(), 0.84f)) togetherWith
                        (fadeOut(AppMotion.effects(110)) + scaleOut(AppMotion.fastSpatial(), 0.84f))
                },
                label = "grpLatContent"
            ) { key ->
                when (key) {
                    "__testing__" -> CircularProgressIndicator(
                        modifier = Modifier.size(13.dp),
                        strokeWidth = 1.9.dp,
                        color = tint
                    )
                    "__idle__" -> Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = stringResource(R.string.action_test),
                        tint = tint,
                        modifier = Modifier.size(14.dp)
                    )
                    "__timeout__" -> Text(
                        text = stringResource(R.string.latency_timeout),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tint,
                        maxLines = 1
                    )
                    else -> Text(
                        text = key,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * DEDICATED FOCUS NODE PICKER SHEET (Stash / Zashboard PanelReveal / Apple Control Center):
 * - 88% screen height focused purely on picking a node for the tapped group.
 * - Supports in-sheet Breadcrumb Drill-Down into nested sub-groups (with SharedAxisX slide!).
 * - Defaults to crisp, fully readable 1-column node rows (zero chopped airport names!), with 1-tap toggle to 2-column grid.
 * - Inline 1-tap Speedtest, Locate Active (with luminous scale pulse), Sort toggle, and Search!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupNodePickerSheet(
    groupStack: List<String>,
    initialQuery: String,
    proxyState: ProxyUiState,
    onPushSubGroup: (String) -> Unit,
    onPopGroup: () -> Unit,
    onSelectNode: (groupName: String, nodeName: String) -> Unit,
    onTestGroupDelay: (String) -> Unit,
    onTestSingleNode: (String) -> Unit,
    onSetSortMode: (ProxySortMode) -> Unit,
    onSetColumns: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentGroupName = groupStack.lastOrNull() ?: return
    val groupLookup = remember(proxyState.overview.groups) {
        proxyState.overview.groups.associateBy { it.name }
    }
    val group = groupLookup[currentGroupName] ?: return
    val parentGroupName = if (groupStack.size > 1) groupStack[groupStack.lastIndex - 1] else null

    var query by remember(currentGroupName) {
        mutableStateOf(if (groupStack.size == 1) initialQuery else "")
    }
    var highlightedNode by remember { mutableStateOf<String?>(null) }
    var prevStackSize by remember { mutableIntStateOf(groupStack.size) }
    val movingForward = groupStack.size >= prevStackSize
    LaunchedEffect(groupStack.size) { prevStackSize = groupStack.size }

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppSheetShape,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { AppSheetDragHandle() }
    ) {
        SheetToastPortal()
        AnimatedContent(
            targetState = currentGroupName,
            transitionSpec = {
                AppMotion.sharedAxisX(forward = movingForward, slideFraction = 0.14f, durationMillis = 260)
            },
            label = "pickerDrillDown"
        ) { targetName ->
            val currentGroup = groupLookup[targetName] ?: group
            val targetIdxInStack = groupStack.lastIndexOf(targetName)
            val hasParent = targetIdxInStack > 0 || (targetIdxInStack == -1 && parentGroupName != null)
            val testingGroup = proxyState.testingGroupName == currentGroup.name
            val (_, cleanTitle) = remember(currentGroup.name) { splitLeadingEmoji(currentGroup.name) }
            val resolvedLeaf = remember(currentGroup.now, proxyState.overview) {
                if (currentGroup.now.isBlank()) "" else proxyState.overview.resolveLeafNode(currentGroup.now)
            }
            val gridState = remember(currentGroup.name) { LazyGridState() }
            val members = remember(
                currentGroup,
                proxyState.overview.nodes,
                query,
                proxyState.sortMode,
                proxyState.hideTimeout
            ) {
                filterAndSortMembers(
                    group = currentGroup,
                    overview = proxyState.overview,
                    searchQuery = query,
                    sortMode = proxyState.sortMode,
                    hideTimeout = proxyState.hideTimeout
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .padding(horizontal = 16.dp)
            ) {
                // Header Row: Optional Back Breadcrumb + Emoji Badge + Group Title + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasParent) {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .tactileClickable(pressedScale = 0.92f, onClick = onPopGroup),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.action_back),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    GroupBadgeIcon(
                        groupName = currentGroup.name,
                        size = 40.dp,
                        cornerRadius = 12.dp,
                        highlighted = true
                    )
                    Spacer(Modifier.width(11.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cleanTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = buildString {
                            append(localizedGroupType(currentGroup.type))
                            append(" · ")
                            append(members.size)
                            if (resolvedLeaf.isNotBlank()) {
                                append(" · ")
                                append(resolvedLeaf)
                            }
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                LatencyHealthBar(group = currentGroup, overview = proxyState.overview, height = 4.dp)
                Spacer(Modifier.height(12.dp))

                // Thumb-Friendly Action Strip: Speedtest + Locate + Sort + Columns
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PickerActionChip(
                        icon = Icons.Rounded.Bolt,
                        label = stringResource(if (testingGroup) R.string.latency_testing else R.string.proxies_test_group),
                        highlighted = true,
                        loading = testingGroup,
                        onClick = { if (!testingGroup) onTestGroupDelay(currentGroup.name) }
                    )
                    PickerActionChip(
                        icon = Icons.Rounded.MyLocation,
                        label = stringResource(R.string.proxies_locate_short),
                        onClick = {
                            val idx = members.indexOf(currentGroup.now)
                            if (idx >= 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    gridState.animateScrollToItem(idx)
                                    highlightedNode = currentGroup.now
                                    delay(1100)
                                    if (highlightedNode == currentGroup.now) highlightedNode = null
                                }
                            }
                        }
                    )
                    val sortLabel = when (proxyState.sortMode) {
                        ProxySortMode.DEFAULT -> stringResource(R.string.proxies_sort_default)
                        ProxySortMode.DELAY -> stringResource(R.string.proxies_sort_delay_short)
                        ProxySortMode.NAME -> stringResource(R.string.proxies_sort_name)
                    }
                    PickerActionChip(
                        icon = Icons.Rounded.SwapVert,
                        label = sortLabel,
                        highlighted = proxyState.sortMode != ProxySortMode.DEFAULT,
                        onClick = {
                            val next = when (proxyState.sortMode) {
                                ProxySortMode.DEFAULT -> ProxySortMode.DELAY
                                ProxySortMode.DELAY -> ProxySortMode.NAME
                                ProxySortMode.NAME -> ProxySortMode.DEFAULT
                            }
                            onSetSortMode(next)
                        }
                    )
                    PickerActionChip(
                        icon = if (proxyState.columns == 1) Icons.Rounded.ViewStream else Icons.Rounded.GridView,
                        label = stringResource(if (proxyState.columns == 1) R.string.proxies_columns_1 else R.string.proxies_columns_2),
                        onClick = { onSetColumns(if (proxyState.columns == 1) 2 else 1) }
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Clean Tonal Search Pill (when group has > 6 nodes or already filtering)
                if (currentGroup.all.size > 6 || query.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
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
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.proxies_search_hint, currentGroup.all.size),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_clear),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Spacious 1-Column Readable Node List OR 2-Column Compact Grid
                if (members.isEmpty()) {
                    TonalCard(contentPadding = 24.dp) {
                        Text(
                            text = stringResource(R.string.proxies_no_match),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(proxyState.columns),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = members,
                            key = { memberName -> "${currentGroup.name}::$memberName" }
                        ) { memberName ->
                            val node = proxyState.overview.nodes[memberName]
                                ?: ProxyNode(name = memberName, type = "Node")
                            val isSelected = currentGroup.now == memberName
                            val isSubGroup = memberName in groupLookup && memberName != currentGroup.name
                            val resolvedSubNode = remember(node, proxyState.overview) {
                                if (node.isGroup) {
                                    val leaf = proxyState.overview.resolveLeafNode(node.name)
                                    if (leaf != node.name) leaf else null
                                } else null
                            }

                            if (proxyState.columns == 1) {
                                ProxyNodeListRow(
                                    node = node,
                                    resolvedSubNode = resolvedSubNode,
                                    selected = isSelected,
                                    highlighted = highlightedNode == memberName,
                                    isSubGroup = isSubGroup,
                                    testing = proxyState.testingNodeName == memberName || testingGroup,
                                    onSelect = { onSelectNode(currentGroup.name, memberName) },
                                    onDrillSubGroup = { onPushSubGroup(memberName) },
                                    onTestDelay = { onTestSingleNode(memberName) },
                                    modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                                )
                            } else {
                                ProxyNodeCard(
                                    node = node,
                                    resolvedSubNode = resolvedSubNode,
                                    selected = isSelected,
                                    highlighted = highlightedNode == memberName,
                                    compactSingleLine = false,
                                    unselectedContainer = MaterialTheme.colorScheme.surfaceContainerLow,
                                    testing = proxyState.testingNodeName == memberName || testingGroup,
                                    onSelect = { onSelectNode(currentGroup.name, memberName) },
                                    onTestDelay = { onTestSingleNode(memberName) },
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
private fun PickerActionChip(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    val bg = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val fg = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(999.dp))
            .tactileClickable(enabled = !loading, pressedScale = 0.95f, onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = fg
                )
            } else {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1
            )
        }
    }
}

/**
 * Crystal-Clear 1-Column Node Selection Row (Stash / Surge style):
 * - Full, untruncated airport node name!
 * - Leading emoji/flag or short protocol badge.
 * - Independent Sub-Group Drill-Down button (▸) when the member is itself a proxy group!
 * - Tappable latency pill + unmistakable solid primary active highlight.
 */
@Composable
private fun ProxyNodeListRow(
    node: ProxyNode,
    resolvedSubNode: String?,
    selected: Boolean,
    highlighted: Boolean,
    isSubGroup: Boolean,
    testing: Boolean,
    onSelect: () -> Unit,
    onDrillSubGroup: () -> Unit,
    onTestDelay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (emoji, cleanName) = remember(node.name) { splitLeadingEmoji(node.name) }
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = AppMotion.effects(190),
        label = "nodeRowBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color.Transparent,
        animationSpec = AppMotion.effects(190),
        label = "nodeRowBorder"
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        animationSpec = AppMotion.effects(190),
        label = "nodeRowTitle"
    )
    val subColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effects(190),
        label = "nodeRowSub"
    )
    val pulseScale by animateFloatAsState(
        targetValue = if (highlighted) 1.028f else 1f,
        animationSpec = AppMotion.expressiveBloom(),
        label = "nodeRowPulse"
    )

    val subtitle = if (!resolvedSubNode.isNullOrBlank()) {
        "${localizedGroupType(node.type)} → $resolvedSubNode"
    } else if (isSubGroup) {
        localizedGroupType(node.type)
    } else {
        formatProtocolShort(node.type)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(RoundedCornerShape(18.dp))
            .tactileClickable(pressedScale = 0.982f, onClick = onSelect),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = if (borderColor.alpha > 0.01f) BorderStroke(1.35.dp, borderColor) else specularCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(start = if (selected) 5.dp else 13.dp, end = 13.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .width(3.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            // Leading visual anchor: Emoji flag or clean protocol badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (emoji != null) {
                    Text(text = emoji, fontSize = 18.sp)
                } else {
                    Text(
                        text = formatProtocolShort(node.type).take(4),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (emoji != null) cleanName else node.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            // Tappable single-node latency test chip (retains crisp green/amber/red color readability even when selected!)
            val latencyTint = when {
                testing -> MaterialTheme.colorScheme.primary
                node.delayMs == null -> MaterialTheme.colorScheme.onSurfaceVariant
                node.delayMs < 0 -> MaterialTheme.colorScheme.error
                else -> delayTintOf(node.delayMs)
            }
            val latencyBg = if (selected) {
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.82f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val rowLatKey = when {
                testing -> "__testing__"
                node.delayMs == null -> "__idle__"
                node.delayMs < 0 -> "__timeout__"
                else -> "${node.delayMs} ms"
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(latencyBg)
                    .clickable(enabled = !testing, onClick = onTestDelay)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = rowLatKey,
                    transitionSpec = {
                        (fadeIn(AppMotion.effects(160)) + scaleIn(AppMotion.fastSpatial(), 0.85f)) togetherWith
                            (fadeOut(AppMotion.effects(110)) + scaleOut(AppMotion.fastSpatial(), 0.85f))
                    },
                    label = "nodeRowLatAnim"
                ) { key ->
                    when (key) {
                        "__testing__" -> CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 1.9.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        "__idle__" -> Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = stringResource(R.string.action_test),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        "__timeout__" -> Text(
                            text = stringResource(R.string.latency_timeout),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                        else -> Text(
                            text = key,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = latencyTint,
                            maxLines = 1
                        )
                    }
                }
            }

            // Sub-group Drill-Down button (jump straight into e.g. 🇭🇰 香港节点!)
            if (isSubGroup) {
                Spacer(Modifier.width(6.dp))
                Surface(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .tactileClickable(pressedScale = 0.9f, onClick = onDrillSubGroup),
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SubdirectoryArrowRight,
                            contentDescription = stringResource(R.string.proxies_enter_subgroup),
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(AppMotion.expressiveBloom(), initialScale = 0.55f) + fadeIn(AppMotion.effects(150)),
                    exit = scaleOut(AppMotion.fastSpatial(), targetScale = 0.55f) + fadeOut(AppMotion.effects(100))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.proxies_selected),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Expressive Animated Launch Hero for Proxies when Mihomo is stopped or starting.
 */
@Composable
private fun ProxiesLaunchHero(
    serviceTransition: String?,
    busy: Boolean,
    hasRoot: Boolean,
    bottomContentPadding: Dp = 28.dp,
    onStartService: () -> Unit
) {
    val isStarting = serviceTransition == "start" || serviceTransition == "restart"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "__launch_hero") {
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
                            size = 94.dp
                        )

                        Spacer(Modifier.height(18.dp))

                        AnimatedContent(
                            targetState = isStarting,
                            transitionSpec = { AppMotion.sharedAxisY(forward = true, durationMillis = 260) },
                            label = "launchHeroTitle"
                        ) { starting ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(
                                        if (starting) R.string.proxies_starting_title else R.string.proxies_stopped
                                    ),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(
                                        if (starting) R.string.proxies_starting_hint else R.string.proxies_start_hint
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        Button(
                            onClick = onStartService,
                            enabled = !busy && hasRoot && !isStarting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            AnimatedContent(
                                targetState = isStarting,
                                transitionSpec = { fadeIn(AppMotion.effects(160)) togetherWith fadeOut(AppMotion.effects(120)) },
                                label = "launchBtnContent"
                            ) { starting ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (starting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.2.dp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = stringResource(R.string.status_starting),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    } else {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.proxies_start_btn),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "__starting_shimmer") {
            AnimatedVisibility(
                visible = isStarting,
                enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects(240)),
                exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
            ) {
                ProxiesBoardShimmerRows(rowCount = 2)
            }
        }
    }
}

@Composable
private fun ProxiesLoadingSkeleton() {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(shimmer)
        )
        ProxiesBoardShimmerRows(rowCount = 3)
    }
}

@Composable
private fun ProxiesBoardShimmerRows(rowCount: Int) {
    val shimmer = rememberShimmerBrush()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(120.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(shimmer)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProxiesEmptyGroupsCard(
    error: String?,
    onRefreshProxies: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            TonalCard(cornerRadius = 28.dp, contentPadding = 28.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.proxies_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!error.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    FilledTonalButton(
                        onClick = onRefreshProxies,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.proxies_reload))
                    }
                }
            }
        }
    }
}

/**
 * OPTIONAL CLASSIC TABS VIEW: 1:1 Finger-Tracking Sliding Pill Group Tab Strip + HorizontalPager.
 */
@Composable
private fun FingerTrackedGroupTabStrip(
    groups: List<ProxyGroup>,
    pagerState: PagerState,
    onSelectIndex: (Int) -> Unit,
    onOpenGroupJump: () -> Unit
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val tabBounds = remember(groups) { mutableMapOf<Int, Pair<Float, Float>>() }
    var boundsVersion by remember { mutableIntStateOf(0) }
    var viewportWidthPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(pagerState.currentPage, groups.size, viewportWidthPx, boundsVersion) {
        val bounds = tabBounds[pagerState.currentPage]
        if (bounds != null && viewportWidthPx > 0) {
            val center = bounds.first + bounds.second / 2f
            val target = (center - viewportWidthPx / 2f).roundToInt().coerceIn(0, scrollState.maxValue)
            scrollState.animateScrollTo(target)
        }
    }

    val currentPage = pagerState.currentPage.coerceIn(0, (groups.size - 1).coerceAtLeast(0))
    val offsetFraction = pagerState.currentPageOffsetFraction
    val targetPage = when {
        offsetFraction > 0f -> (currentPage + 1).coerceAtMost((groups.size - 1).coerceAtLeast(0))
        offsetFraction < 0f -> (currentPage - 1).coerceAtLeast(0)
        else -> currentPage
    }
    val swipeProgress = abs(offsetFraction).coerceIn(0f, 1f)

    // Read boundsVersion so indicator redraws cleanly once layout bounds arrive
    val curBounds = if (boundsVersion >= 0) tabBounds[currentPage] else null
    val tgtBounds = if (boundsVersion >= 0) tabBounds[targetPage] else null
    val indicatorLeftPx = if (curBounds != null && tgtBounds != null) {
        curBounds.first + (tgtBounds.first - curBounds.first) * swipeProgress
    } else {
        curBounds?.first ?: 0f
    }
    val indicatorWidthPx = if (curBounds != null && tgtBounds != null) {
        curBounds.second + (tgtBounds.second - curBounds.second) * swipeProgress
    } else {
        curBounds?.second ?: 0f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .onGloballyPositioned { viewportWidthPx = it.size.width }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
            ) {
                if (indicatorWidthPx > 0f) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(indicatorLeftPx.roundToInt(), 0) }
                            .width(with(density) { indicatorWidthPx.toDp() })
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 16.dp, end = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeTextColor = MaterialTheme.colorScheme.onPrimary
                    val idleTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val idleChipBg = MaterialTheme.colorScheme.surfaceContainerLow

                    groups.forEachIndexed { index, group ->
                        val selectionFraction = when (index) {
                            currentPage -> 1f - swipeProgress
                            targetPage -> if (targetPage != currentPage) swipeProgress else 1f
                            else -> 0f
                        }
                        val textColor = lerp(idleTextColor, activeTextColor, selectionFraction)
                        val chipBgAlpha = (1f - selectionFraction).coerceIn(0f, 1f)

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .onGloballyPositioned { coords ->
                                    val pair = coords.positionInParent().x to coords.size.width.toFloat()
                                    if (tabBounds[index] != pair) {
                                        tabBounds[index] = pair
                                        boundsVersion++
                                    }
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(idleChipBg.copy(alpha = chipBgAlpha))
                                .tactileClickable(pressedScale = 0.96f) { onSelectIndex(index) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selectionFraction > 0.5f) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            val bgCanvas = MaterialTheme.colorScheme.background
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(28.dp)
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, bgCanvas)))
            )
        }

        Surface(
            modifier = Modifier
                .padding(end = 16.dp, start = 4.dp)
                .size(38.dp)
                .clip(CircleShape)
                .tactileClickable(pressedScale = 0.92f, onClick = onOpenGroupJump),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.proxies_all_groups),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProxiesTabPagerView(
    groups: List<ProxyGroup>,
    proxyState: ProxyUiState,
    searchQuery: String,
    locateTrigger: Int,
    bottomContentPadding: Dp = 28.dp,
    onSelectGroup: (String) -> Unit,
    onOpenGroupJump: () -> Unit,
    onRefreshProxies: () -> Unit,
    onSelectNode: (String, String) -> Unit,
    onTestGroupDelay: (String) -> Unit,
    onTestSingleNode: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val initialIndex = remember(groups.size) {
        groups.indexOfFirst { it.name == proxyState.selectedGroupName }.coerceIn(0, (groups.size - 1).coerceAtLeast(0))
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { groups.size })
    val gridStates = remember { mutableMapOf<String, LazyGridState>() }
    var highlightedNodeKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(proxyState.selectedGroupName, groups) {
        val target = groups.indexOfFirst { it.name == proxyState.selectedGroupName }
        if (target >= 0 && target != pagerState.currentPage && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState, groups) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                groups.getOrNull(page)?.let { group -> onSelectGroup(group.name) }
            }
    }

    LaunchedEffect(locateTrigger) {
        if (locateTrigger <= 0) return@LaunchedEffect
        val group = groups.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
        val members = filterAndSortMembers(
            group = group,
            overview = proxyState.overview,
            searchQuery = searchQuery,
            sortMode = proxyState.sortMode,
            hideTimeout = proxyState.hideTimeout
        )
        val idx = members.indexOf(group.now)
        if (idx >= 0) {
            gridStates[group.name]?.animateScrollToItem(idx + 1)
            val key = "${group.name}::${group.now}"
            highlightedNodeKey = key
            delay(1100)
            if (highlightedNodeKey == key) highlightedNodeKey = null
        }
    }

    val currentGroup = groups.getOrNull(pagerState.currentPage)
    val currentGridState = currentGroup?.let { gridStates.getOrPut(it.name) { LazyGridState() } }
    val showFab by remember(pagerState, currentGridState) {
        derivedStateOf {
            !pagerState.isScrollInProgress &&
                (currentGridState == null || !currentGridState.isScrollInProgress)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FingerTrackedGroupTabStrip(
                groups = groups,
                pagerState = pagerState,
                onSelectIndex = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                onOpenGroupJump = onOpenGroupJump
            )

            PullToRefreshBox(
                isRefreshing = proxyState.loading,
                onRefresh = onRefreshProxies,
                modifier = Modifier.weight(1f)
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    key = { index -> groups.getOrNull(index)?.name ?: index },
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    val group = groups.getOrNull(pageIndex) ?: return@HorizontalPager
                    val gridState = remember(group.name) {
                        gridStates.getOrPut(group.name) { LazyGridState() }
                    }
                    val members = remember(
                        group,
                        proxyState.overview.nodes,
                        searchQuery,
                        proxyState.sortMode,
                        proxyState.hideTimeout
                    ) {
                        filterAndSortMembers(
                            group = group,
                            overview = proxyState.overview,
                            searchQuery = searchQuery,
                            sortMode = proxyState.sortMode,
                            hideTimeout = proxyState.hideTimeout
                        )
                    }

                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(proxyState.columns),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomContentPadding + 72.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "__banner_${group.name}", span = { GridItemSpan(maxLineSpan) }) {
                            ActiveGroupSummaryBanner(
                                group = group,
                                overview = proxyState.overview,
                                visibleCount = members.size
                            )
                        }

                        if (members.isEmpty()) {
                            item(key = "__empty_${group.name}", span = { GridItemSpan(maxLineSpan) }) {
                                TonalCard(contentPadding = 24.dp) {
                                    Text(
                                        text = stringResource(R.string.proxies_no_match),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(
                                items = members,
                                key = { memberName -> "${group.name}::$memberName" }
                            ) { memberName ->
                                val node = proxyState.overview.nodes[memberName]
                                    ?: ProxyNode(name = memberName, type = "Node")
                                val isSelected = group.now == memberName
                                val resolvedSubNode = remember(node, proxyState.overview) {
                                    if (node.isGroup) {
                                        val leaf = proxyState.overview.resolveLeafNode(node.name)
                                        if (leaf != node.name) leaf else null
                                    } else null
                                }
                                if (proxyState.columns == 1) {
                                    ProxyNodeListRow(
                                        node = node,
                                        resolvedSubNode = resolvedSubNode,
                                        selected = isSelected,
                                        highlighted = highlightedNodeKey == "${group.name}::$memberName",
                                        isSubGroup = node.isGroup && groups.any { it.name == memberName && memberName != group.name },
                                        testing = proxyState.testingNodeName == memberName ||
                                            proxyState.testingGroupName == group.name,
                                        onSelect = { onSelectNode(group.name, memberName) },
                                        onDrillSubGroup = {
                                            val targetIdx = groups.indexOfFirst { it.name == memberName }
                                            if (targetIdx >= 0) scope.launch { pagerState.animateScrollToPage(targetIdx) }
                                        },
                                        onTestDelay = { onTestSingleNode(memberName) },
                                        modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                                    )
                                } else {
                                    ProxyNodeCard(
                                        node = node,
                                        resolvedSubNode = resolvedSubNode,
                                        selected = isSelected,
                                        highlighted = highlightedNodeKey == "${group.name}::$memberName",
                                        compactSingleLine = false,
                                        unselectedContainer = MaterialTheme.colorScheme.surfaceContainerLow,
                                        testing = proxyState.testingNodeName == memberName ||
                                            proxyState.testingGroupName == group.name,
                                        onSelect = { onSelectNode(group.name, memberName) },
                                        onTestDelay = { onTestSingleNode(memberName) },
                                        modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = currentGroup != null && showFab,
            enter = slideInVertically(AppMotion.defaultSpatial()) { it } + fadeIn(AppMotion.effects(160)),
            exit = slideOutVertically(AppMotion.defaultSpatial()) { it } + fadeOut(AppMotion.effects(130)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = (bottomContentPadding - 8.dp).coerceAtLeast(16.dp))
        ) {
            val group = currentGroup ?: return@AnimatedVisibility
            val testing = proxyState.testingGroupName == group.name
            ExtendedFloatingActionButton(
                onClick = { if (!testing) onTestGroupDelay(group.name) },
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                if (testing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(if (testing) R.string.latency_testing else R.string.action_test),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ActiveGroupSummaryBanner(
    group: ProxyGroup,
    overview: ProxyOverview,
    visibleCount: Int
) {
    val (_, cleanTitle) = remember(group.name) { splitLeadingEmoji(group.name) }
    val resolvedLeaf = remember(group.now, overview) {
        if (group.now.isBlank()) "" else overview.resolveLeafNode(group.now)
    }
    val activeDelay = remember(resolvedLeaf, overview.nodes) {
        overview.nodes[resolvedLeaf]?.delayMs
    }
    val subtitle = remember(group.now, resolvedLeaf) {
        when {
            group.now.isBlank() -> ""
            resolvedLeaf.isNotBlank() && resolvedLeaf != group.now -> "${group.now} → $resolvedLeaf"
            else -> group.now
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GroupBadgeIcon(
                    groupName = group.name,
                    size = 38.dp,
                    cornerRadius = 11.dp,
                    highlighted = true
                )
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cleanTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${localizedGroupType(group.type)} · $visibleCount",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (subtitle.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                LatencyPill(
                    delayMs = activeDelay,
                    timedOut = activeDelay == -1
                )
            }
            LatencyHealthBar(group = group, overview = overview, height = 4.dp)
        }
    }
}

@Composable
private fun ProxyNodeCard(
    node: ProxyNode,
    resolvedSubNode: String?,
    selected: Boolean,
    highlighted: Boolean,
    compactSingleLine: Boolean,
    unselectedContainer: Color,
    testing: Boolean,
    onSelect: () -> Unit,
    onTestDelay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else unselectedContainer,
        animationSpec = AppMotion.effects(200),
        label = "nodeCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color.Transparent,
        animationSpec = AppMotion.effects(200),
        label = "nodeCardBorder"
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        animationSpec = AppMotion.effects(200),
        label = "nodeTitleFg"
    )
    val subColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effects(200),
        label = "nodeSubFg"
    )
    val locatePulseScale by animateFloatAsState(
        targetValue = if (highlighted) 1.035f else 1f,
        animationSpec = AppMotion.expressiveBloom(),
        label = "locatePulseScale"
    )

    val subtitleText = if (!resolvedSubNode.isNullOrBlank()) {
        "${localizedGroupType(node.type)} · $resolvedSubNode"
    } else {
        formatProtocolShort(node.type)
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = locatePulseScale
                scaleY = locatePulseScale
            }
            .clip(RoundedCornerShape(18.dp))
            .tactileClickable(pressedScale = 0.968f, onClick = onSelect),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = if (borderColor.alpha > 0.01f) BorderStroke(1.35.dp, borderColor) else specularCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = node.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = titleColor,
                    maxLines = if (compactSingleLine) 1 else 2,
                    minLines = if (compactSingleLine) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(AppMotion.expressiveBloom(), initialScale = 0.6f) + fadeIn(AppMotion.effects(140)),
                    exit = scaleOut(AppMotion.fastSpatial(), targetScale = 0.6f) + fadeOut(AppMotion.effects(110))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.proxies_selected),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(17.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))

                val pillBg = if (selected) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.80f) else Color.Transparent
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .clickable(enabled = !testing, onClick = onTestDelay)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        testing -> CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 1.8.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        node.delayMs == null -> Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = stringResource(R.string.action_test),
                            tint = subColor.copy(alpha = 0.72f),
                            modifier = Modifier.size(15.dp)
                        )
                        node.delayMs < 0 -> Text(
                            text = stringResource(R.string.latency_timeout),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                        else -> Text(
                            text = "${node.delayMs} ms",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = delayTintOf(node.delayMs),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupJumpSheet(
    groups: List<ProxyGroup>,
    overview: ProxyOverview,
    selectedGroupName: String,
    onSelectGroup: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppSheetShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { AppSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.proxies_all_groups),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = "${groups.size}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(groups, key = { it.name }) { group ->
                    val selected = group.name == selectedGroupName
                    val (_, cleanTitle) = remember(group.name) { splitLeadingEmoji(group.name) }
                    val leaf = remember(group.now, overview) {
                        if (group.now.isBlank()) "" else overview.resolveLeafNode(group.now)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .tactileClickable(pressedScale = 0.98f) { onSelectGroup(group.name) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GroupBadgeIcon(
                                    groupName = group.name,
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    highlighted = selected
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cleanTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (leaf.isNotBlank()) {
                                        Text(
                                            text = if (leaf != group.now) "${group.now} → $leaf" else leaf,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${group.all.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            LatencyHealthBar(group = group, overview = overview, height = 3.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProxyDisplayOptionsSheet(
    viewMode: ProxyViewMode,
    sortMode: ProxySortMode,
    columns: Int,
    hideTimeout: Boolean,
    onSetViewMode: (ProxyViewMode) -> Unit,
    onSetSortMode: (ProxySortMode) -> Unit,
    onSetColumns: (Int) -> Unit,
    onSetHideTimeout: (Boolean) -> Unit,
    onOpenDashboard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppSheetShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { AppSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.proxies_display_options),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.proxies_view_style),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ConnectedButtonGroup(
                    options = listOf(
                        ConnectedOption(ProxyViewMode.BOARD, stringResource(R.string.proxies_view_board), Icons.Rounded.GridView),
                        ConnectedOption(ProxyViewMode.TABS, stringResource(R.string.proxies_view_tabs), Icons.Rounded.Tab)
                    ),
                    selected = viewMode,
                    onSelect = onSetViewMode,
                    itemHeight = 42.dp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.proxies_sort_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ConnectedButtonGroup(
                    options = listOf(
                        ConnectedOption(ProxySortMode.DEFAULT, stringResource(R.string.proxies_sort_default)),
                        ConnectedOption(ProxySortMode.DELAY, stringResource(R.string.proxies_sort_delay_short)),
                        ConnectedOption(ProxySortMode.NAME, stringResource(R.string.proxies_sort_name))
                    ),
                    selected = sortMode,
                    onSelect = onSetSortMode,
                    itemHeight = 42.dp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.proxies_columns_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ConnectedButtonGroup(
                    options = listOf(
                        ConnectedOption(1, stringResource(R.string.proxies_columns_1), Icons.Rounded.ViewStream),
                        ConnectedOption(2, stringResource(R.string.proxies_columns_2), Icons.Rounded.GridView)
                    ),
                    selected = columns,
                    onSelect = onSetColumns,
                    itemHeight = 42.dp
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSetHideTimeout(!hideTimeout) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.proxies_hide_timeout),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.proxies_hide_timeout_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = hideTimeout, onCheckedChange = onSetHideTimeout)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FilledTonalButton(
                onClick = onOpenDashboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tool_dashboard))
            }
        }
    }
}

private fun filterAndSortMembers(
    group: ProxyGroup,
    overview: ProxyOverview,
    searchQuery: String,
    sortMode: ProxySortMode,
    hideTimeout: Boolean
): List<String> {
    val q = searchQuery.trim()
    val filtered = group.all.filter { name ->
        val matchesQuery = q.isEmpty() || name.contains(q, ignoreCase = true)
        if (!matchesQuery) return@filter false
        if (hideTimeout && name != group.now) {
            val d = overview.nodes[name]?.delayMs
            if (d != null && d < 0) return@filter false
        }
        true
    }
    return when (sortMode) {
        ProxySortMode.DEFAULT -> filtered
        ProxySortMode.NAME -> filtered.sortedBy { it.lowercase() }
        ProxySortMode.DELAY -> filtered.sortedBy { name ->
            val d = overview.nodes[name]?.delayMs
            when {
                d != null && d > 0 -> d
                d == -1 -> Int.MAX_VALUE - 1
                else -> Int.MAX_VALUE
            }
        }
    }
}

@Composable
private fun localizedGroupType(type: String): String = when (type.lowercase()) {
    "selector" -> stringResource(R.string.group_type_selector)
    "urltest" -> stringResource(R.string.group_type_urltest)
    "fallback" -> stringResource(R.string.group_type_fallback)
    "loadbalance" -> stringResource(R.string.group_type_loadbalance)
    else -> type
}

@Composable
private fun delayTintOf(delayMs: Int): Color = when {
    delayMs < 220 -> MaterialTheme.colorScheme.primary
    delayMs < 600 -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.error
}
