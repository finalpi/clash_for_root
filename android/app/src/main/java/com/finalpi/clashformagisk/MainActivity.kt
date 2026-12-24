package com.finalpi.clashformagisk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.ui.MainViewModel
import com.finalpi.clashformagisk.ui.components.LiveOperationBottomSheet
import com.finalpi.clashformagisk.ui.screens.AppFilterScreen
import com.finalpi.clashformagisk.ui.screens.DashboardWebViewScreen
import com.finalpi.clashformagisk.ui.screens.LogsScreen
import com.finalpi.clashformagisk.ui.screens.OverviewScreen
import com.finalpi.clashformagisk.ui.screens.ProfilesScreen
import com.finalpi.clashformagisk.ui.screens.ProxiesScreen
import com.finalpi.clashformagisk.ui.screens.SettingsScreen
import com.finalpi.clashformagisk.ui.theme.ClashForMagiskTheme

private enum class MainTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    OVERVIEW(R.string.tab_overview, Icons.Rounded.Home),
    PROXIES(R.string.tab_proxies, Icons.Rounded.Public),
    PROFILES(R.string.tab_profiles, Icons.Rounded.CloudSync),
    SETTINGS(R.string.tab_settings, Icons.Rounded.Tune)
}

private enum class SubScreen {
    NONE,
    DASHBOARD,
    APP_FILTER,
    LOGS
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClashForMagiskTheme {
                ClashForMagiskApp(viewModel)
            }
        }
    }
}

@Composable
private fun ClashForMagiskApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeTab by remember { mutableStateOf(MainTab.OVERVIEW) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    if (state.operation.visible) {
        LiveOperationBottomSheet(
            title = state.operation.title,
            output = state.operation.output,
            running = state.operation.running,
            onDismiss = viewModel::dismissOperationDialog
        )
    }

    when (subScreen) {
        SubScreen.DASHBOARD -> {
            DashboardWebViewScreen(
                dashboardUrl = state.controller.dashboardUrl,
                onBack = { subScreen = SubScreen.NONE }
            )
            return
        }
        SubScreen.APP_FILTER -> {
            AppFilterScreen(
                state = state,
                onLoad = viewModel::loadAppFilterData,
                onSave = viewModel::saveAppFilter,
                onBack = { subScreen = SubScreen.NONE }
            )
            return
        }
        SubScreen.LOGS -> {
            LogsScreen(
                state = state,
                onSelectSource = viewModel::loadLogs,
                onRefresh = { viewModel.loadLogs() },
                onShowMessage = viewModel::showMessage,
                onBack = { subScreen = SubScreen.NONE }
            )
            return
        }
        SubScreen.NONE -> Unit
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                MainTab.entries.forEach { tab ->
                    val label = stringResource(tab.labelRes)
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = {
                            activeTab = tab
                            if (tab == MainTab.PROXIES && state.status.running) {
                                viewModel.refreshProxies()
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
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
            Crossfade(targetState = activeTab, label = "mainTabCrossfade") { tab ->
                when (tab) {
                    MainTab.OVERVIEW -> OverviewScreen(
                        state = state,
                        onRefreshAll = viewModel::refreshAll,
                        onRetryRoot = viewModel::bootstrap,
                        onStart = { viewModel.runServiceAction("start", R.string.op_start) },
                        onStop = { viewModel.runServiceAction("stop", R.string.op_stop) },
                        onRestart = { viewModel.runServiceAction("restart", R.string.op_restart) },
                        onUpdateSubscription = { viewModel.runServiceAction("subscription", R.string.op_subscription) },
                        onSwitchOutboundMode = viewModel::switchOutboundMode,
                        onRefreshLatency = viewModel::refreshLatencies,
                        onUpdateKernel = { viewModel.runServiceAction("update-kernel", R.string.op_kernel) },
                        onCheckKernel = viewModel::refreshKernelInfo,
                        onToggleGhproxy = viewModel::toggleGhproxy,
                        onSetMihomoStable = viewModel::setMihomoStable,
                        onOpenDashboard = { subScreen = SubScreen.DASHBOARD }
                    )
                    MainTab.PROXIES -> ProxiesScreen(
                        state = state,
                        onRefreshProxies = viewModel::refreshProxies,
                        onSelectGroup = viewModel::selectGroup,
                        onSelectNode = viewModel::selectProxyNode,
                        onTestGroupDelay = viewModel::testGroupDelay,
                        onTestSingleNode = viewModel::testSingleNodeDelay,
                        onSwitchMode = viewModel::switchOutboundMode,
                        onStartService = { viewModel.runServiceAction("start", R.string.op_start) },
                        onOpenDashboard = { subScreen = SubScreen.DASHBOARD }
                    )
                    MainTab.PROFILES -> ProfilesScreen(
                        state = state,
                        onSaveSubscriptions = viewModel::saveSubscriptionsOnly,
                        onSaveSettings = viewModel::saveSettings,
                        onUpdateSubscription = { viewModel.runServiceAction("subscription", R.string.op_subscription) },
                        onUpdateGeoX = { viewModel.runToolAction("geox", R.string.op_geox) },
                        onUpdateDashboard = { viewModel.runToolAction("upxui", R.string.op_zashboard) },
                        onLoadRawConfig = viewModel::loadRawConfig,
                        onShowMessage = viewModel::showMessage
                    )
                    MainTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onSaveSettings = viewModel::saveSettings,
                        onRefreshSavedSsids = viewModel::loadSavedSsids,
                        onOpenAppFilter = { subScreen = SubScreen.APP_FILTER },
                        onOpenLogs = { subScreen = SubScreen.LOGS },
                        onOpenDashboard = { subScreen = SubScreen.DASHBOARD }
                    )
                }
            }
        }
    }
}
