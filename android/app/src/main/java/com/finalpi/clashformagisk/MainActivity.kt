package com.finalpi.clashformagisk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.data.ToastTone
import com.finalpi.clashformagisk.ui.MainViewModel
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.AppToastController
import com.finalpi.clashformagisk.ui.components.LiveOperationBottomSheet
import com.finalpi.clashformagisk.ui.components.LocalAppToastController
import com.finalpi.clashformagisk.ui.components.RootFloatingToastOverlay
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import kotlinx.coroutines.launch
import com.finalpi.clashformagisk.ui.screens.AdvancedScreen
import com.finalpi.clashformagisk.ui.screens.AppFilterScreen
import com.finalpi.clashformagisk.ui.screens.DashboardWebViewScreen
import com.finalpi.clashformagisk.ui.screens.KernelManagementSheet
import com.finalpi.clashformagisk.ui.screens.LogsScreen
import com.finalpi.clashformagisk.ui.screens.OverrideEditorScreen
import com.finalpi.clashformagisk.ui.screens.OverviewScreen
import com.finalpi.clashformagisk.ui.screens.ProfilesScreen
import com.finalpi.clashformagisk.ui.screens.ProxiesScreen
import com.finalpi.clashformagisk.ui.screens.RequestsScreen
import com.finalpi.clashformagisk.ui.screens.SettingsScreen
import com.finalpi.clashformagisk.ui.screens.WifiRulesScreen
import com.finalpi.clashformagisk.ui.theme.ClashForMagiskTheme

private enum class MainTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    OVERVIEW(R.string.tab_overview, Icons.Rounded.Home),
    PROXIES(R.string.tab_proxies, Icons.Rounded.Public),
    REQUESTS(R.string.tab_requests, Icons.Rounded.SwapHoriz),
    PROFILES(R.string.tab_profiles, Icons.Rounded.CloudSync),
    SETTINGS(R.string.tab_settings, Icons.Rounded.Tune)
}

private enum class SubScreen {
    NONE,
    DASHBOARD,
    APP_FILTER,
    WIFI_RULES,
    LOGS,
    ADVANCED,
    OVERRIDE_EDITOR
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Isolated theme flow: traffic & proxy ticks NEVER recompose the root theme!
            val themePrefs by viewModel.themePrefs.collectAsStateWithLifecycle()
            ClashForMagiskTheme(
                themeMode = themePrefs.themeMode,
                dynamicColor = themePrefs.dynamicColor,
                accentPreset = themePrefs.accentPreset
            ) {
                ClashForMagiskApp(viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.setAppForeground(true)
    }

    override fun onStop() {
        viewModel.setAppForeground(false)
        super.onStop()
    }
}

@Composable
private fun ClashForMagiskApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themePrefs by viewModel.themePrefs.collectAsStateWithLifecycle()
    var activeTab by remember { mutableStateOf(MainTab.OVERVIEW) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    var showKernelSheet by remember { mutableStateOf(false) }
    var pendingOpenAddProfile by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    fun openAddProfileFlow() {
        pendingOpenAddProfile = true
        activeTab = MainTab.PROFILES
    }

    fun handleStartProxy() {
        val st = viewModel.uiState.value
        if (!st.hasRoot) {
            viewModel.showToast(context.getString(R.string.root_missing_toast), ToastTone.ERROR)
            return
        }
        val coreInstalled = st.status.mihomoInstalled && st.kernelInfo.current != "not-installed"
        val hasConfig = st.status.hasValidConfig || viewModel.profilesState.value.profiles.any { it.hasLocalFile }
        when {
            st.statusLoaded && !coreInstalled -> {
                viewModel.showToast(context.getString(R.string.setup_need_core_toast), ToastTone.WARNING)
                showKernelSheet = true
            }
            st.statusLoaded && !hasConfig -> {
                viewModel.showToast(context.getString(R.string.setup_need_sub_toast), ToastTone.WARNING)
                openAddProfileFlow()
            }
            else -> viewModel.runInlineServiceToggle("start", R.string.op_start)
        }
    }

    fun handleUpdateSubscriptionQuick() {
        val pState = viewModel.profilesState.value
        val st = viewModel.uiState.value
        val hasAnySub = pState.profiles.any { !it.isLocal && it.url.isNotBlank() } ||
            st.settings.subscriptionUrls.isNotEmpty()
        if (!hasAnySub) {
            viewModel.showToast(context.getString(R.string.setup_need_sub_toast), ToastTone.INFO)
            openAddProfileFlow()
        } else {
            viewModel.updateActiveSubscriptionQuick()
        }
    }
    val activeModalCount = remember { mutableIntStateOf(0) }
    val toastController = remember(viewModel) {
        AppToastController(
            toastFlow = viewModel.toastState,
            onDismiss = viewModel::dismissToast,
            activeModalCount = activeModalCount
        )
    }

    // Preserve scroll positions across all 5 main tabs + enable tap-active-tab smooth scroll-to-top
    val overviewListState = rememberLazyListState()
    val proxiesBoardGridState = rememberLazyGridState()
    val requestsListState = rememberLazyListState()
    val profilesListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()
    val navScope = rememberCoroutineScope()

    // Stream WebSockets ONLY while viewing Overview or Requests in foreground
    LaunchedEffect(activeTab, subScreen) {
        val onMain = subScreen == SubScreen.NONE
        viewModel.setViewportVisibility(
            showTraffic = onMain && (activeTab == MainTab.OVERVIEW || activeTab == MainTab.REQUESTS),
            showRequestsFeed = onMain && activeTab == MainTab.REQUESTS
        )
    }

    CompositionLocalProvider(LocalAppToastController provides toastController) {
        if (state.operation.visible) {
            LiveOperationBottomSheet(
                title = state.operation.title,
                output = state.operation.output,
                running = state.operation.running,
                success = state.operation.success,
                onDismiss = viewModel::dismissOperationDialog
            )
        }

        if (showKernelSheet) {
            KernelManagementSheet(
                state = state,
                onDismiss = { showKernelSheet = false },
                onCheckKernel = viewModel::refreshKernelInfo,
                onUpdateKernel = { viewModel.runServiceAction("update-kernel", R.string.op_kernel) },
                onToggleGhproxy = viewModel::toggleGhproxy,
                onSetMihomoStable = viewModel::setMihomoStable
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Render WebView outside AnimatedContent's alpha-modulating graphicsLayer so Adreno Vulkan
            // never drops or blanks the Chromium WebView surface during enter/exit transitions.
            if (subScreen == SubScreen.DASHBOARD) {
                DashboardWebViewScreen(
                    dashboardUrl = state.controller.dashboardUrl,
                    onBack = { subScreen = SubScreen.NONE }
                )
            } else {
                // Seal-inspired Material 3 Shared Axis X (35% Out / 65% In staggered transition) for Sub-Screens
                AnimatedContent(
                    targetState = subScreen,
                    transitionSpec = {
                        val isForward = (initialState == SubScreen.NONE && targetState != SubScreen.NONE) ||
                            (initialState == SubScreen.ADVANCED && targetState == SubScreen.OVERRIDE_EDITOR)
                        val isBackward = (initialState != SubScreen.NONE && targetState == SubScreen.NONE) ||
                            (initialState == SubScreen.OVERRIDE_EDITOR && targetState == SubScreen.ADVANCED)
                        if (isForward) {
                            AppMotion.sharedAxisX(forward = true, slideFraction = 0.14f, durationMillis = 300)
                        } else if (isBackward) {
                            AppMotion.sharedAxisX(forward = false, slideFraction = 0.14f, durationMillis = 280)
                        } else {
                            AppMotion.sharedAxisZ(forward = true, durationMillis = 240)
                        }
                    },
                    label = "rootNavigation"
                ) { currentSub ->
                    when (currentSub) {
                        SubScreen.DASHBOARD -> Unit
                        SubScreen.APP_FILTER -> AppFilterScreen(
                        state = state,
                        onLoad = viewModel::loadAppFilterData,
                        onSave = viewModel::saveAppFilter,
                        onBack = { subScreen = SubScreen.NONE }
                    )
                    SubScreen.WIFI_RULES -> WifiRulesScreen(
                        state = state,
                        onRefreshWifi = viewModel::loadWifiNetworks,
                        onSaveWifiRules = viewModel::saveWifiRules,
                        onBack = { subScreen = SubScreen.NONE }
                    )
                    SubScreen.LOGS -> LogsScreen(
                        state = state,
                        onSelectSource = viewModel::loadLogs,
                        onRefresh = { viewModel.loadLogs() },
                        onShowMessage = viewModel::showMessage,
                        onBack = { subScreen = SubScreen.NONE }
                    )
                    SubScreen.ADVANCED -> AdvancedScreen(
                        state = state,
                        overrideStateFlow = viewModel.overrideState,
                        onToggleOverrideEnabled = viewModel::toggleOverrideEnabled,
                        onOpenOverrideEditor = { subScreen = SubScreen.OVERRIDE_EDITOR },
                        onSaveSettings = viewModel::saveSettings,
                        onSetAutoStartOnBoot = viewModel::setAutoStartOnBoot,
                        onLoadHotspotConfig = viewModel::loadHotspotConfig,
                        onSaveHotspotConfig = viewModel::saveHotspotConfig,
                        onClearFakeIpCache = viewModel::runClearFakeIpCache,
                        onCheckConfig = { viewModel.runToolAction("check", R.string.op_check_config) },
                        onRunDiagnostics = viewModel::runDiagnostics,
                        onShowToast = viewModel::showToast,
                        onBack = { subScreen = SubScreen.NONE }
                    )
                    SubScreen.OVERRIDE_EDITOR -> OverrideEditorScreen(
                        overrideStateFlow = viewModel.overrideState,
                        proxyStateFlow = viewModel.proxyState,
                        newRuleId = viewModel::newOverrideRuleId,
                        onSaveAndApply = viewModel::saveAndApplyOverride,
                        onPreviewMerged = viewModel::loadOverridePreview,
                        onClearPreview = viewModel::clearOverridePreview,
                        onShowMessage = viewModel::showMessage,
                        onBack = { subScreen = SubScreen.ADVANCED }
                    )
                    SubScreen.NONE -> {
                        val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                        val floatingDockClearance = navBarInset + 94.dp

                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.statusBars
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = innerPadding.calculateTopPadding())
                            ) {
                                // Directional Material 3 Shared Axis X between top-level tabs
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = {
                                        AppMotion.sharedAxisX(
                                            forward = targetState.ordinal >= initialState.ordinal,
                                            slideFraction = 0.055f,
                                            durationMillis = 250
                                        )
                                    },
                                    label = "mainTabSharedAxis"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.OVERVIEW -> OverviewScreen(
                                            state = state,
                                            proxyStateFlow = viewModel.proxyState,
                                            trafficStateFlow = viewModel.trafficState,
                                            profilesStateFlow = viewModel.profilesState,
                                            unlockStateFlow = viewModel.unlockState,
                                            listState = overviewListState,
                                            bottomContentPadding = floatingDockClearance,
                                            onRefreshAll = viewModel::refreshAll,
                                            onRetryRoot = viewModel::bootstrap,
                                            onStart = ::handleStartProxy,
                                            onStop = { viewModel.runInlineServiceToggle("stop", R.string.op_stop) },
                                            onRestart = { viewModel.runInlineServiceToggle("restart", R.string.op_restart) },
                                            onUpdateSubscription = ::handleUpdateSubscriptionQuick,
                                            onSwitchOutboundMode = viewModel::switchOutboundMode,
                                            onRefreshLatency = viewModel::refreshLatencies,
                                            onRefreshSingleLatency = viewModel::refreshSingleLatency,
                                            onRunUnlockTests = viewModel::runUnlockTests,
                                            onRunSingleUnlockTest = viewModel::runSingleUnlockTest,
                                            onSelectUnlockCategory = viewModel::setUnlockCategory,
                                            onOpenProxies = {
                                                activeTab = MainTab.PROXIES
                                                if (state.status.running) viewModel.refreshProxies()
                                            },
                                            onOpenRequests = { activeTab = MainTab.REQUESTS },
                                            onOpenKernelSheet = { showKernelSheet = true },
                                            onOpenDashboard = { subScreen = SubScreen.DASHBOARD },
                                            onInstallCoreEssentials = viewModel::installCoreEssentials,
                                            onToggleGhproxy = viewModel::toggleGhproxy,
                                            onOpenAddProfile = ::openAddProfileFlow
                                        )
                                        MainTab.PROXIES -> {
                                            val proxyState by viewModel.proxyState.collectAsStateWithLifecycle()
                                            ProxiesScreen(
                                                running = state.status.running,
                                                serviceTransition = state.serviceTransition,
                                                busy = state.busy,
                                                hasRoot = state.hasRoot,
                                                proxyState = proxyState,
                                                boardGridState = proxiesBoardGridState,
                                                bottomContentPadding = floatingDockClearance,
                                                onRefreshProxies = viewModel::refreshProxies,
                                                onSelectGroup = viewModel::selectGroup,
                                                onSelectNode = viewModel::selectProxyNode,
                                                onTestGroupDelay = viewModel::testGroupDelay,
                                                onTestSingleNode = viewModel::testSingleNodeDelay,
                                                onSetViewMode = viewModel::setProxyViewMode,
                                                onSetSortMode = viewModel::setProxySortMode,
                                                onSetColumns = viewModel::setProxyColumns,
                                                onSetHideTimeout = viewModel::setHideTimeoutProxies,
                                                onSwitchMode = viewModel::switchOutboundMode,
                                                onStartService = ::handleStartProxy,
                                                onOpenDashboard = { subScreen = SubScreen.DASHBOARD }
                                            )
                                        }
                                        MainTab.REQUESTS -> RequestsScreen(
                                            running = state.status.running,
                                            serviceTransition = state.serviceTransition,
                                            busy = state.busy,
                                            hasRoot = state.hasRoot,
                                            connectionsFlow = viewModel.connectionsState,
                                            trafficFlow = viewModel.trafficState,
                                            listState = requestsListState,
                                            bottomContentPadding = floatingDockClearance,
                                            onTogglePaused = viewModel::toggleConnectionsPaused,
                                            onSetFilterTab = viewModel::setConnectionFilterTab,
                                            onSetRouteFilter = viewModel::setConnectionRouteFilter,
                                            onSetSortMode = viewModel::setConnectionSortMode,
                                            onCloseConnection = viewModel::closeConnection,
                                            onCloseAllConnections = viewModel::closeAllConnections,
                                            onClearClosed = viewModel::clearClosedConnections,
                                            onStartService = ::handleStartProxy,
                                            onShowToast = viewModel::showToast
                                        )
                                        MainTab.PROFILES -> ProfilesScreen(
                                            state = state,
                                            profilesStateFlow = viewModel.profilesState,
                                            listState = profilesListState,
                                            bottomContentPadding = floatingDockClearance,
                                            autoOpenAddSheet = pendingOpenAddProfile,
                                            onAutoOpenAddSheetConsumed = { pendingOpenAddProfile = false },
                                            onAddProfile = viewModel::addSubscriptionProfile,
                                            onEditProfile = viewModel::editSubscriptionProfile,
                                            onActivateProfile = viewModel::activateSubscriptionProfile,
                                            onRefreshProfile = viewModel::refreshSubscriptionProfile,
                                            onRefreshAllProfiles = viewModel::refreshAllSubscriptionProfiles,
                                            onDeleteProfile = viewModel::deleteSubscriptionProfile,
                                            onMoveProfile = viewModel::moveSubscriptionProfile,
                                            onSaveSettings = viewModel::saveSettings,
                                            onUpdateGeoX = { viewModel.runToolAction("geox", R.string.op_geox) },
                                            onUpdateDashboard = { viewModel.runToolAction("upxui", R.string.op_zashboard) },
                                            onLoadRawConfig = viewModel::loadRawConfig,
                                            onLoadProfileConfig = viewModel::loadProfileRawConfig,
                                            onShowMessage = viewModel::showMessage
                                        )
                                        MainTab.SETTINGS -> SettingsScreen(
                                            state = state,
                                            themePrefs = themePrefs,
                                            overrideStateFlow = viewModel.overrideState,
                                            listState = settingsListState,
                                            bottomContentPadding = floatingDockClearance,
                                            onSaveSettings = viewModel::saveSettings,
                                            onSetThemeMode = viewModel::setThemeMode,
                                            onSetDynamicColor = viewModel::setDynamicColor,
                                            onSetAccentPreset = viewModel::setAccentPreset,
                                            onOpenKernelSheet = { showKernelSheet = true },
                                            onOpenAppFilter = { subScreen = SubScreen.APP_FILTER },
                                            onOpenWifiRules = { subScreen = SubScreen.WIFI_RULES },
                                            onOpenLogs = { subScreen = SubScreen.LOGS },
                                            onOpenDashboard = { subScreen = SubScreen.DASHBOARD },
                                            onOpenAdvanced = { subScreen = SubScreen.ADVANCED }
                                        )
                                    }
                                }

                                // Delicate top viewport fade scrim so scrolling cards dissolve smoothly beneath the status bar
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .fillMaxWidth()
                                        .height(16.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )

                                // Soft translucent gradient fade beneath the Floating Capsule Dock
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(navBarInset + 96.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                                                )
                                            )
                                        )
                                )

                                // Flagship Floating Capsule Navigation Dock with Spring-Gliding Pill Indicator
                                FloatingCapsuleNavBar(
                                    tabs = MainTab.entries,
                                    activeTab = activeTab,
                                    mihomoRunning = state.status.running,
                                    navBarInset = navBarInset,
                                    onSelectTab = { tab ->
                                        if (tab != activeTab) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeTab = tab
                                            if (tab == MainTab.PROXIES && state.status.running) {
                                                viewModel.refreshProxies()
                                            }
                                        } else {
                                            // Re-tapping active tab smoothly scrolls back to top!
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navScope.launch {
                                                when (tab) {
                                                    MainTab.OVERVIEW -> overviewListState.animateScrollToItem(0)
                                                    MainTab.PROXIES -> proxiesBoardGridState.animateScrollToItem(0)
                                                    MainTab.REQUESTS -> requestsListState.animateScrollToItem(0)
                                                    MainTab.PROFILES -> profilesListState.animateScrollToItem(0)
                                                    MainTab.SETTINGS -> settingsListState.animateScrollToItem(0)
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
            }

            // Dynamic Floating Top Pill Toast (isolated leaf composable -> zero root recomposition!)
            RootFloatingToastOverlay(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}

/**
 * Flagship Floating Capsule Navigation Dock with Liquid Scrubbing:
 * - Hovers above the system navigation bar with specular top-lit glass rim & inner sheen.
 * - Supports BOTH crisp tapping AND horizontal touch-drag scrubbing across all 5 tabs
 *   with live elastic squash-and-stretch pill morphing and boundary haptic ticks.
 * - Unobtrusive live emerald indicator dot on Overview when Mihomo is running.
 */
@Composable
private fun FloatingCapsuleNavBar(
    tabs: List<MainTab>,
    activeTab: MainTab,
    mihomoRunning: Boolean,
    navBarInset: Dp,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val latestOnSelect by rememberUpdatedState(onSelectTab)
    val latestActive by rememberUpdatedState(activeTab)

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubOffsetPx by remember { mutableFloatStateOf(0f) }
    var scrubHoverIndex by remember { mutableIntStateOf(activeTab.ordinal) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, bottom = navBarInset + 10.dp)
            .height(64.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.94f else 0.97f),
        border = specularCardBorder(width = 0.85.dp),
        shadowElevation = 14.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle inner top glass reflection sheen
            if (isDark) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.06f), Color.Transparent)
                            )
                        )
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                val slotWidth = maxWidth / tabs.size
                val slotWidthPx = with(density) { slotWidth.toPx() }.coerceAtLeast(1f)
                val maxOffsetPx = slotWidthPx * (tabs.size - 1)

                val animatedOffset by animateDpAsState(
                    targetValue = if (isScrubbing) {
                        with(density) { scrubOffsetPx.toDp() }
                    } else {
                        slotWidth * activeTab.ordinal
                    },
                    animationSpec = if (isScrubbing) AppMotion.fastSpatial() else AppMotion.expressiveBloom(),
                    label = "floatingDockPillOffset"
                )
                val pillScaleX by animateFloatAsState(
                    targetValue = if (isScrubbing) 1.06f else 1f,
                    animationSpec = AppMotion.fastSpatial(),
                    label = "dockPillStretchX"
                )
                val pillScaleY by animateFloatAsState(
                    targetValue = if (isScrubbing) 0.94f else 1f,
                    animationSpec = AppMotion.fastSpatial(),
                    label = "dockPillStretchY"
                )

                val highlightedIdx = if (isScrubbing) scrubHoverIndex else activeTab.ordinal

                // Physically sliding liquid-glass capsule behind the active tab
                Surface(
                    modifier = Modifier
                        .offset(x = animatedOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = pillScaleX
                            scaleY = pillScaleY
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                ) {}

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(tabs.size, slotWidthPx) {
                            detectHorizontalDragGestures(
                                onDragStart = { startOffset ->
                                    isScrubbing = true
                                    val idx = (startOffset.x / slotWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                                    scrubHoverIndex = idx
                                    scrubOffsetPx = (startOffset.x - slotWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                                },
                                onDragCancel = {
                                    isScrubbing = false
                                },
                                onDragEnd = {
                                    val target = tabs.getOrNull(scrubHoverIndex)
                                    isScrubbing = false
                                    if (target != null && target != latestActive) {
                                        latestOnSelect(target)
                                    }
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val nextPx = (scrubOffsetPx + dragAmount).coerceIn(0f, maxOffsetPx)
                                    scrubOffsetPx = nextPx
                                    val newIdx = ((nextPx + slotWidthPx / 2f) / slotWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                                    if (newIdx != scrubHoverIndex) {
                                        scrubHoverIndex = newIdx
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val target = tabs[newIdx]
                                        if (target != latestActive) {
                                            latestOnSelect(target)
                                        }
                                    }
                                }
                            )
                        }
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = index == highlightedIdx
                        val label = stringResource(tab.labelRes)
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1f,
                            animationSpec = AppMotion.fastSpatial(),
                            label = "dockIconScale"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = AppMotion.effects(180),
                            label = "dockIconTint"
                        )
                        val textTint by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            animationSpec = AppMotion.effects(180),
                            label = "dockTextTint"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectTab(tab) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = label,
                                        tint = iconTint,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                    if (tab == MainTab.OVERVIEW && mihomoRunning) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 3.dp, y = (-2).dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = textTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
