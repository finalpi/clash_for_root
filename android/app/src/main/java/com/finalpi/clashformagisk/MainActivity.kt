package com.finalpi.clashformagisk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.data.ToastTone
import com.finalpi.clashformagisk.ui.MainViewModel
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.AppToastController
import com.finalpi.clashformagisk.ui.components.LiveOperationBottomSheet
import com.finalpi.clashformagisk.ui.components.LocalAppToastController
import com.finalpi.clashformagisk.ui.components.RootFloatingToastOverlay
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
                dynamicColor = themePrefs.dynamicColor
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

    // Preserve Overview scroll state across tab switches
    val overviewListState = rememberLazyListState()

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
                    SubScreen.NONE -> Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 0.dp
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val label = stringResource(tab.labelRes)
                                    val selected = activeTab == tab
                                    val iconScale by animateFloatAsState(
                                        targetValue = if (selected) 1.12f else 1f,
                                        animationSpec = AppMotion.fastSpatial(),
                                        label = "navIconScale"
                                    )
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (!selected) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                activeTab = tab
                                                if (tab == MainTab.PROXIES && state.status.running) {
                                                    viewModel.refreshProxies()
                                                }
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = label,
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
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
                                        listState = overviewListState,
                                        onRefreshAll = viewModel::refreshAll,
                                        onRetryRoot = viewModel::bootstrap,
                                        onStart = ::handleStartProxy,
                                        onStop = { viewModel.runInlineServiceToggle("stop", R.string.op_stop) },
                                        onRestart = { viewModel.runInlineServiceToggle("restart", R.string.op_restart) },
                                        onUpdateSubscription = ::handleUpdateSubscriptionQuick,
                                        onSwitchOutboundMode = viewModel::switchOutboundMode,
                                        onRefreshLatency = viewModel::refreshLatencies,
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
                                        onSaveSettings = viewModel::saveSettings,
                                        onSetThemeMode = viewModel::setThemeMode,
                                        onSetDynamicColor = viewModel::setDynamicColor,
                                        onOpenKernelSheet = { showKernelSheet = true },
                                        onOpenAppFilter = { subScreen = SubScreen.APP_FILTER },
                                        onOpenWifiRules = { subScreen = SubScreen.WIFI_RULES },
                                        onOpenLogs = { subScreen = SubScreen.LOGS },
                                        onOpenDashboard = { subScreen = SubScreen.DASHBOARD },
                                        onOpenAdvanced = { subScreen = SubScreen.ADVANCED }
                                    )
                                }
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
