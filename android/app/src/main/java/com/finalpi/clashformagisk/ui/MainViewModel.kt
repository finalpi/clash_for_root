package com.finalpi.clashformagisk.ui

import android.app.Application
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.AppFilterConfig
import com.finalpi.clashformagisk.data.AutoUpdateScheduler
import com.finalpi.clashformagisk.data.ConnectionFilterTab
import com.finalpi.clashformagisk.data.ConnectionItem
import com.finalpi.clashformagisk.data.ConnectionRouteFilter
import com.finalpi.clashformagisk.data.ConnectionSortMode
import com.finalpi.clashformagisk.data.ConnectionsSnapshot
import com.finalpi.clashformagisk.data.ControllerConfig
import com.finalpi.clashformagisk.data.ExitNodeInfo
import com.finalpi.clashformagisk.data.HotspotProxyConfig
import com.finalpi.clashformagisk.data.InstalledAppItem
import com.finalpi.clashformagisk.data.KernelInfo
import com.finalpi.clashformagisk.data.LogSource
import com.finalpi.clashformagisk.data.ModuleRepository
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.data.ModuleStatus
import com.finalpi.clashformagisk.data.OverrideRepository
import com.finalpi.clashformagisk.data.OverrideStoreData
import com.finalpi.clashformagisk.data.ProfileRepository
import com.finalpi.clashformagisk.data.YamlOverrideEngine
import com.finalpi.clashformagisk.data.ProxyOverview
import com.finalpi.clashformagisk.data.ProxySortMode
import com.finalpi.clashformagisk.data.ProxyViewMode
import com.finalpi.clashformagisk.data.RootShell
import com.finalpi.clashformagisk.data.SiteLatency
import com.finalpi.clashformagisk.data.SubscriptionProfile
import com.finalpi.clashformagisk.data.AccentPreset
import com.finalpi.clashformagisk.data.ThemeMode
import com.finalpi.clashformagisk.data.ThemePrefs
import com.finalpi.clashformagisk.data.ToastEvent
import com.finalpi.clashformagisk.data.ToastTone
import com.finalpi.clashformagisk.data.TrafficState
import com.finalpi.clashformagisk.data.UnlockCategory
import com.finalpi.clashformagisk.data.UnlockChecker
import com.finalpi.clashformagisk.data.UnlockServiceId
import com.finalpi.clashformagisk.data.UnlockServiceResult
import com.finalpi.clashformagisk.data.UnlockStatus
import com.finalpi.clashformagisk.data.WifiNetworkInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

@Immutable
data class OperationDialogState(
    val visible: Boolean = false,
    val title: String = "",
    val output: String = "",
    val running: Boolean = false,
    val success: Boolean? = null
)

@Immutable
data class ProxyUiState(
    val overview: ProxyOverview = ProxyOverview(),
    val selectedGroupName: String = "",
    val viewMode: ProxyViewMode = ProxyViewMode.BOARD,
    val sortMode: ProxySortMode = ProxySortMode.DEFAULT,
    val columns: Int = 1,
    val hideTimeout: Boolean = false,
    val expandedGroups: Set<String> = emptySet(),
    val loading: Boolean = false,
    val testingGroupName: String? = null,
    val testingNodeName: String? = null,
    val error: String? = null
)

@Immutable
data class ConnectionsUiState(
    val active: List<ConnectionItem> = emptyList(),
    val closed: List<ConnectionItem> = emptyList(),
    val downloadTotal: Long = 0L,
    val uploadTotal: Long = 0L,
    val paused: Boolean = false,
    val filterTab: ConnectionFilterTab = ConnectionFilterTab.ACTIVE,
    val routeFilter: ConnectionRouteFilter = ConnectionRouteFilter.ALL,
    val sortMode: ConnectionSortMode = ConnectionSortMode.TIME
)

@Immutable
data class ProfilesUiState(
    val profiles: List<SubscriptionProfile> = emptyList(),
    val activeProfileId: String? = null,
    val loading: Boolean = false,
    val refreshingAll: Boolean = false,
    val addingBusy: Boolean = false,
    val updatingIds: Set<String> = emptySet(),
    val activatingId: String? = null
)

@Immutable
data class OverrideUiState(
    val data: OverrideStoreData = OverrideStoreData(),
    val loaded: Boolean = false,
    val saving: Boolean = false,
    val previewYaml: String? = null,
    val previewLoading: Boolean = false
)

@Immutable
data class UnlockUiState(
    val exitNode: ExitNodeInfo = ExitNodeInfo(),
    val results: List<UnlockServiceResult> = UnlockServiceId.entries.map { UnlockServiceResult(id = it) },
    val selectedCategory: UnlockCategory = UnlockCategory.ALL,
    val testing: Boolean = false,
    val lastCheckedAtMs: Long = 0L
)

@Immutable
data class MainUiState(
    val rootChecked: Boolean = false,
    val hasRoot: Boolean = true,
    val statusLoaded: Boolean = false,
    val refreshing: Boolean = false,
    val serviceTransition: String? = null, // "start", "stop", "restart"
    val status: ModuleStatus = ModuleStatus(),
    val settings: ModuleSettings = ModuleSettings(),
    val hotspotConfig: HotspotProxyConfig = HotspotProxyConfig(),
    val hotspotLoaded: Boolean = false,
    val kernelInfo: KernelInfo = KernelInfo(),
    val controller: ControllerConfig = ControllerConfig(),
    val latencies: List<SiteLatency> = listOf(
        SiteLatency("Baidu", "http://www.baidu.com/"),
        SiteLatency("Cloudflare", "http://cp.cloudflare.com/generate_204"),
        SiteLatency("Google", "http://www.google.com/generate_204"),
        SiteLatency("YouTube", "http://www.youtube.com/generate_204")
    ),
    val wifiInfo: WifiNetworkInfo = WifiNetworkInfo(),
    val wifiInfoLoading: Boolean = false,
    val rawConfig: String = "",
    val rawConfigLoading: Boolean = false,
    val logSource: LogSource = LogSource.RUNS,
    val logsText: String = "",
    val logsLoading: Boolean = false,
    val appFilter: AppFilterConfig = AppFilterConfig(),
    val installedApps: List<InstalledAppItem> = emptyList(),
    val appsLoading: Boolean = false,
    val busy: Boolean = false,
    val operation: OperationDialogState = OperationDialogState()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("clash_ui_prefs", Context.MODE_PRIVATE)
    private val repo = ModuleRepository(application.applicationContext)
    private val profileRepo = ProfileRepository(application.applicationContext)
    private val overrideRepo = OverrideRepository(application.applicationContext)
    private val unlockChecker = UnlockChecker()
    private val toastIdGen = AtomicLong(1L)

    // Isolated Theme StateFlow -> never recomposes on traffic, proxy or connection ticks
    private val _themePrefs = MutableStateFlow(
        ThemePrefs(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            dynamicColor = prefs.getBoolean("dynamic_color", false),
            accentPreset = runCatching {
                AccentPreset.valueOf(
                    prefs.getString("accent_preset", AccentPreset.AURORA_MINT.name) ?: AccentPreset.AURORA_MINT.name
                )
            }.getOrDefault(AccentPreset.AURORA_MINT)
        )
    )
    val themePrefs: StateFlow<ThemePrefs> = _themePrefs.asStateFlow()

    // Isolated Floating Pill Toast StateFlow -> zero snackbar queueing lag!
    private val _toastState = MutableStateFlow<ToastEvent?>(null)
    val toastState: StateFlow<ToastEvent?> = _toastState.asStateFlow()

    // Isolated 1Hz Traffic StateFlow -> collected ONLY by LiveTrafficCard & Requests summary!
    private val _trafficState = MutableStateFlow(TrafficState())
    val trafficState: StateFlow<TrafficState> = _trafficState.asStateFlow()

    // Isolated Connections StateFlow -> collected ONLY by RequestsScreen!
    private val _connectionsState = MutableStateFlow(ConnectionsUiState())
    val connectionsState: StateFlow<ConnectionsUiState> = _connectionsState.asStateFlow()

    // Isolated Multi-Subscription Profiles StateFlow -> collected by ProfilesScreen & Overview quick update!
    private val _profilesState = MutableStateFlow(ProfilesUiState())
    val profilesState: StateFlow<ProfilesUiState> = _profilesState.asStateFlow()

    // Isolated Override StateFlow -> collected ONLY by AdvancedScreen & OverrideEditorScreen!
    private val _overrideState = MutableStateFlow(OverrideUiState())
    val overrideState: StateFlow<OverrideUiState> = _overrideState.asStateFlow()

    // Isolated Proxies StateFlow -> collected by ProxiesScreen & active-node summary card
    private val _proxyState = MutableStateFlow(
        ProxyUiState(
            selectedGroupName = prefs.getString("proxy_last_group", "").orEmpty(),
            viewMode = runCatching {
                ProxyViewMode.valueOf(prefs.getString("proxy_view_mode_v2", ProxyViewMode.BOARD.name) ?: ProxyViewMode.BOARD.name)
            }.getOrDefault(ProxyViewMode.BOARD),
            sortMode = runCatching {
                ProxySortMode.valueOf(prefs.getString("proxy_sort_mode", ProxySortMode.DEFAULT.name) ?: ProxySortMode.DEFAULT.name)
            }.getOrDefault(ProxySortMode.DEFAULT),
            columns = prefs.getInt("proxy_columns_v2", 1).coerceIn(1, 2),
            hideTimeout = prefs.getBoolean("proxy_hide_timeout", false)
        )
    )
    val proxyState: StateFlow<ProxyUiState> = _proxyState.asStateFlow()

    // Isolated Streaming & AI Unlock StateFlow -> collected ONLY by Overview Unlock Card!
    private val _unlockState = MutableStateFlow(UnlockUiState())
    val unlockState: StateFlow<UnlockUiState> = _unlockState.asStateFlow()

    // Core non-ticking UI state
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    @Volatile
    private var appForeground: Boolean = true
    @Volatile
    private var viewportShowsTraffic: Boolean = true
    @Volatile
    private var viewportShowsRequests: Boolean = false
    private var lastBackgroundedAtMs: Long = 0L
    private var activeConnectionsIntervalMs: Int = 0

    private val connSnapshotLock = Any()
    private var lastConnPollMs: Long = 0L
    private var previousConnBytes: Map<String, Pair<Long, Long>> = emptyMap()
    private var previousActiveById: Map<String, ConnectionItem> = emptyMap()

    private var trafficJob: Job? = null
    private var connectionsJob: Job? = null
    private var latencyJob: Job? = null
    private var unlockJob: Job? = null

    private fun str(@StringRes resId: Int, vararg args: Any): String {
        return getApplication<Application>().getString(resId, *args)
    }

    init {
        bootstrap()
    }

    /**
     * Pauses all live WebSocket/traffic monitors immediately when backgrounded (0 background wakeups)
     * and refreshes core state when returning after >= 5 seconds away.
     */
    fun setAppForeground(foreground: Boolean) {
        if (appForeground == foreground) return
        appForeground = foreground
        if (!foreground) {
            lastBackgroundedAtMs = System.currentTimeMillis()
            reconcileMonitors()
        } else {
            val awayMs = System.currentTimeMillis() - lastBackgroundedAtMs
            reconcileMonitors()
            if (_uiState.value.rootChecked && _uiState.value.hasRoot && awayMs >= 5000L) {
                viewModelScope.launch { refreshCoreState() }
            }
        }
    }

    /**
     * Only streams `/traffic` & `/connections` WebSockets while the user is actually looking at
     * Overview or Requests; suspends streams completely on Proxies/Profiles/Settings/SubScreens.
     */
    fun setViewportVisibility(showTraffic: Boolean, showRequestsFeed: Boolean) {
        if (viewportShowsTraffic == showTraffic && viewportShowsRequests == showRequestsFeed) return
        viewportShowsTraffic = showTraffic
        viewportShowsRequests = showRequestsFeed
        reconcileMonitors()
    }

    fun toggleConnectionsPaused() {
        _connectionsState.update { it.copy(paused = !it.paused) }
    }

    fun setConnectionFilterTab(tab: ConnectionFilterTab) {
        _connectionsState.update { it.copy(filterTab = tab) }
    }

    fun setConnectionRouteFilter(filter: ConnectionRouteFilter) {
        _connectionsState.update { it.copy(routeFilter = filter) }
    }

    fun setConnectionSortMode(mode: ConnectionSortMode) {
        _connectionsState.update { it.copy(sortMode = mode) }
    }

    fun clearClosedConnections() {
        _connectionsState.update { it.copy(closed = emptyList()) }
        showToast(str(R.string.req_cleared_closed), ToastTone.INFO)
    }

    fun closeConnection(connectionId: String) {
        viewModelScope.launch {
            val ok = repo.apiClient.closeConnection(_uiState.value.controller, connectionId)
            if (ok) {
                showToast(str(R.string.req_closed_one), ToastTone.SUCCESS)
                pollConnectionsOnce(forceEvenIfPaused = true)
            } else {
                showToast(str(R.string.req_close_failed), ToastTone.ERROR)
            }
        }
    }

    fun closeAllConnections() {
        viewModelScope.launch {
            val ok = repo.apiClient.closeAllConnections(_uiState.value.controller)
            if (ok) {
                showToast(str(R.string.req_closed_all), ToastTone.SUCCESS)
                pollConnectionsOnce(forceEvenIfPaused = true)
            } else {
                showToast(str(R.string.req_close_failed), ToastTone.ERROR)
            }
        }
    }

    fun bootstrap() {
        viewModelScope.launch {
            val rooted = repo.checkRoot()
            _uiState.update { it.copy(rootChecked = true, hasRoot = rooted) }
            if (!rooted) {
                showToast(str(R.string.root_missing_toast), ToastTone.ERROR)
                return@launch
            }
            refreshCoreState()
            launch { refreshKernelInfo() }
            if (_uiState.value.status.running || _uiState.value.status.hasValidConfig) {
                launch { refreshLatencies() }
            }
            reconcileMonitors()
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(refreshing = true) }
            try {
                refreshCoreState()
                launch { refreshKernelInfo() }
                launch { refreshLatencies() }
            } finally {
                _uiState.update { it.copy(refreshing = false) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _themePrefs.update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean("dynamic_color", enabled).apply()
        _themePrefs.update { it.copy(dynamicColor = enabled) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        prefs.edit().putString("accent_preset", preset.name).apply()
        _themePrefs.update { it.copy(accentPreset = preset) }
    }

    fun setProxyViewMode(mode: ProxyViewMode) {
        prefs.edit().putString("proxy_view_mode_v2", mode.name).apply()
        _proxyState.update { it.copy(viewMode = mode) }
    }

    fun setProxySortMode(mode: ProxySortMode) {
        prefs.edit().putString("proxy_sort_mode", mode.name).apply()
        _proxyState.update { it.copy(sortMode = mode) }
    }

    fun setProxyColumns(columns: Int) {
        val clamped = columns.coerceIn(1, 2)
        prefs.edit().putInt("proxy_columns_v2", clamped).apply()
        _proxyState.update { it.copy(columns = clamped) }
    }

    fun setHideTimeoutProxies(hide: Boolean) {
        prefs.edit().putBoolean("proxy_hide_timeout", hide).apply()
        _proxyState.update { it.copy(hideTimeout = hide) }
    }

    fun toggleExpandedGroup(groupName: String) {
        _proxyState.update { state ->
            val next = if (groupName in state.expandedGroups) {
                state.expandedGroups - groupName
            } else {
                state.expandedGroups + groupName
            }
            state.copy(expandedGroups = next)
        }
    }

    suspend fun refreshCoreState() {
        val statusResult = repo.fetchStatus()
        val settingsResult = repo.fetchSettings()
        val controller = repo.fetchControllerConfig()

        _uiState.update { state ->
            var next = state.copy(controller = controller)
            statusResult.onSuccess { st -> next = next.copy(status = st, statusLoaded = true) }
            settingsResult.onSuccess { cfg -> next = next.copy(settings = cfg) }
            next
        }
        settingsResult.onSuccess { cfg ->
            AutoUpdateScheduler.sync(getApplication(), cfg)
        }
        loadProfilesStore(_uiState.value.settings.subscriptionUrls)
        loadOverrideStore()

        if (_uiState.value.status.running) {
            refreshProxies()
            if (appForeground && viewportShowsTraffic) {
                pollConnectionsOnce(forceEvenIfPaused = true)
            }
        } else {
            _proxyState.update {
                it.copy(
                    overview = ProxyOverview(),
                    error = str(R.string.proxies_stopped),
                    loading = false
                )
            }
            synchronized(connSnapshotLock) {
                previousActiveById = emptyMap()
                previousConnBytes = emptyMap()
            }
            _connectionsState.update { it.copy(active = emptyList()) }
            _trafficState.update { cur ->
                if (cur.downBytesPerSec != 0L || cur.upBytesPerSec != 0L || cur.activeConnections != 0) {
                    cur.copy(downBytesPerSec = 0L, upBytesPerSec = 0L, activeConnections = 0)
                } else cur
            }
        }
        reconcileMonitors()
    }

    private suspend fun pollConnectionsOnce(forceEvenIfPaused: Boolean = false) {
        val state = _uiState.value
        if (!state.hasRoot || !state.status.running) return
        val snap = repo.apiClient.getConnectionsSnapshot(state.controller) ?: return
        applyConnectionsSnapshot(snap, forceEvenIfPaused)
    }

    private fun applyConnectionsSnapshot(snap: ConnectionsSnapshot, forceEvenIfPaused: Boolean = false) {
        synchronized(connSnapshotLock) {
            val nowMs = System.currentTimeMillis()
            val dtSec = ((nowMs - lastConnPollMs).coerceAtLeast(500L)) / 1000.0
            lastConnPollMs = nowMs

            _trafficState.update { cur ->
                cur.copy(
                    totalDownload = snap.downloadTotal,
                    totalUpload = snap.uploadTotal,
                    activeConnections = snap.connections.size
                )
            }

            if (_connectionsState.value.paused && !forceEvenIfPaused) return

            val enrichedActive = snap.connections.map { item ->
                val prev = previousConnBytes[item.id]
                val downSpd = if (prev != null) {
                    ((item.downloadBytes - prev.first).coerceAtLeast(0L) / dtSec).toLong()
                } else 0L
                val upSpd = if (prev != null) {
                    ((item.uploadBytes - prev.second).coerceAtLeast(0L) / dtSec).toLong()
                } else 0L
                item.copy(downloadSpeed = downSpd, uploadSpeed = upSpd, active = true)
            }

            val currentIds = enrichedActive.mapTo(HashSet()) { it.id }
            val newlyClosed = previousActiveById.values
                .filter { it.id !in currentIds }
                .map { it.copy(active = false, downloadSpeed = 0L, uploadSpeed = 0L) }

            previousConnBytes = enrichedActive.associate { it.id to (it.downloadBytes to it.uploadBytes) }
            previousActiveById = enrichedActive.associateBy { it.id }

            _connectionsState.update { cur ->
                val mergedClosed = if (newlyClosed.isEmpty()) {
                    cur.closed
                } else {
                    val seen = HashSet<String>()
                    (newlyClosed + cur.closed).filter { seen.add(it.id) }.take(150)
                }
                cur.copy(
                    active = enrichedActive,
                    closed = mergedClosed,
                    downloadTotal = snap.downloadTotal,
                    uploadTotal = snap.uploadTotal
                )
            }
        }
    }

    /**
     * Lifecycle & viewport-aware WebSocket monitor controller:
     * - Zero active sockets when app is backgrounded, stopped, or on Proxies/Profiles/Settings/SubScreens.
     * - Uses persistent OkHttp WebSockets (`ws://.../traffic` + `ws://.../connections?interval=...`)
     *   with automatic HTTP fallback and <1ms socket teardown on cancellation.
     */
    private fun reconcileMonitors() {
        val st = _uiState.value
        val canStream = appForeground && st.hasRoot && st.status.running

        val needTraffic = canStream && viewportShowsTraffic
        if (!needTraffic) {
            trafficJob?.cancel()
            trafficJob = null
        } else if (trafficJob?.isActive != true) {
            trafficJob = viewModelScope.launch {
                while (isActive) {
                    val curState = _uiState.value
                    if (!appForeground || !curState.hasRoot || !curState.status.running || !viewportShowsTraffic) break
                    val onSample: (Long, Long) -> Unit = { down, up ->
                        _trafficState.update { cur ->
                            cur.copy(
                                downBytesPerSec = down,
                                upBytesPerSec = up,
                                downHistory = (cur.downHistory + down).takeLast(32),
                                upHistory = (cur.upHistory + up).takeLast(32)
                            )
                        }
                    }
                    val wsOk = runCatching {
                        repo.apiClient.streamTrafficWebSocket(curState.controller, onSample)
                    }.getOrDefault(false)
                    if (!wsOk && isActive && appForeground && viewportShowsTraffic) {
                        runCatching { repo.apiClient.streamTraffic(curState.controller, onSample) }
                    }
                    delay(1800L)
                }
            }
        }

        val desiredConnInterval = when {
            !canStream || !viewportShowsTraffic -> 0
            viewportShowsRequests -> 1000
            else -> 3000
        }

        if (desiredConnInterval == 0) {
            connectionsJob?.cancel()
            connectionsJob = null
            activeConnectionsIntervalMs = 0
        } else if (connectionsJob?.isActive != true || activeConnectionsIntervalMs != desiredConnInterval) {
            connectionsJob?.cancel()
            activeConnectionsIntervalMs = desiredConnInterval
            connectionsJob = viewModelScope.launch {
                while (isActive) {
                    val curState = _uiState.value
                    if (!appForeground || !curState.hasRoot || !curState.status.running || !viewportShowsTraffic) break
                    val wsOk = runCatching {
                        repo.apiClient.streamConnectionsWebSocket(
                            config = curState.controller,
                            intervalMs = desiredConnInterval
                        ) { snap ->
                            applyConnectionsSnapshot(snap)
                        }
                    }.getOrDefault(false)
                    if (!wsOk && isActive && appForeground && viewportShowsTraffic) {
                        pollConnectionsOnce()
                        delay(desiredConnInterval.toLong())
                    } else if (isActive) {
                        delay(1200L)
                    }
                }
            }
        }
    }

    fun refreshKernelInfo() {
        viewModelScope.launch {
            _uiState.update { it.copy(kernelInfo = it.kernelInfo.copy(checked = false)) }
            repo.fetchKernelInfo().onSuccess { info ->
                _uiState.update { it.copy(kernelInfo = info) }
            }
        }
    }

    fun toggleGhproxy(enabled: Boolean) {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            val res = repo.saveSetting("use_ghproxy", enabled.toString())
            if (res.isSuccess) {
                _uiState.update { it.copy(settings = it.settings.copy(useGhproxy = enabled)) }
                showToast(str(if (enabled) R.string.mirror_enabled else R.string.mirror_disabled), ToastTone.SUCCESS)
            } else {
                showToast(res.combinedOutput.ifBlank { str(R.string.settings_save_failed) }, ToastTone.ERROR)
            }
        }
    }

    fun setMihomoStable(stable: Boolean) {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            val value = if (stable) "enable" else "disable"
            val res = repo.saveSetting("mihomo_stable", value)
            if (res.isSuccess) {
                _uiState.update {
                    it.copy(
                        settings = it.settings.copy(mihomoStable = stable),
                        kernelInfo = it.kernelInfo.copy(
                            latest = "",
                            updateAvailable = false,
                            channel = if (stable) "stable" else "alpha",
                            checked = false
                        )
                    )
                }
                showToast(str(if (stable) R.string.channel_stable_toast else R.string.channel_alpha_toast), ToastTone.SUCCESS)
                refreshKernelInfo()
            } else {
                showToast(res.combinedOutput.ifBlank { str(R.string.settings_save_failed) }, ToastTone.ERROR)
            }
        }
    }

    fun refreshLatencies() {
        latencyJob?.cancel()
        latencyJob = viewModelScope.launch {
            val targets = _uiState.value.latencies
            _uiState.update { state ->
                state.copy(latencies = state.latencies.map { it.copy(loading = true, timedOut = false) })
            }
            coroutineScope {
                targets.forEach { site ->
                    launch {
                        val ms = repo.apiClient.probeSiteLatency(site.url)
                        _uiState.update { state ->
                            state.copy(
                                latencies = state.latencies.map { item ->
                                    if (item.url == site.url) {
                                        item.copy(delayMs = ms, timedOut = ms == null, loading = false)
                                    } else {
                                        item
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    fun refreshSingleLatency(url: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    latencies = state.latencies.map { item ->
                        if (item.url == url) item.copy(loading = true, timedOut = false) else item
                    }
                )
            }
            val ms = repo.apiClient.probeSiteLatency(url)
            _uiState.update { state ->
                state.copy(
                    latencies = state.latencies.map { item ->
                        if (item.url == url) {
                            item.copy(delayMs = ms, timedOut = ms == null, loading = false)
                        } else {
                            item
                        }
                    }
                )
            }
        }
    }

    fun setUnlockCategory(category: UnlockCategory) {
        _unlockState.update { it.copy(selectedCategory = category) }
    }

    fun runUnlockTests(category: UnlockCategory = _unlockState.value.selectedCategory) {
        unlockJob?.cancel()
        val targetIds = UnlockServiceId.entries.filter {
            category == UnlockCategory.ALL || it.category == category
        }.toSet()
        unlockJob = viewModelScope.launch {
            _unlockState.update { state ->
                state.copy(
                    testing = true,
                    exitNode = state.exitNode.copy(loading = true),
                    results = state.results.map { item ->
                        if (item.id in targetIds) {
                            item.copy(status = UnlockStatus.TESTING, latencyMs = null)
                        } else {
                            item
                        }
                    }
                )
            }
            try {
                coroutineScope {
                    launch {
                        val exitInfo = unlockChecker.probeExitNodeInfo()
                        _unlockState.update { it.copy(exitNode = exitInfo) }
                    }
                    targetIds.forEach { serviceId ->
                        launch {
                            val result = unlockChecker.probeService(serviceId)
                            _unlockState.update { state ->
                                state.copy(
                                    results = state.results.map { existing ->
                                        if (existing.id == serviceId) result else existing
                                    }
                                )
                            }
                        }
                    }
                }
            } finally {
                _unlockState.update { state ->
                    state.copy(
                        testing = false,
                        exitNode = state.exitNode.copy(loading = false),
                        results = state.results.map { item ->
                            if (item.status == UnlockStatus.TESTING) item.copy(status = UnlockStatus.IDLE) else item
                        },
                        lastCheckedAtMs = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    fun runSingleUnlockTest(id: UnlockServiceId) {
        viewModelScope.launch {
            val needExitInfo = _unlockState.value.exitNode.ip.isBlank() && !_unlockState.value.exitNode.loading
            _unlockState.update { state ->
                state.copy(
                    exitNode = if (needExitInfo) state.exitNode.copy(loading = true) else state.exitNode,
                    results = state.results.map { item ->
                        if (item.id == id) item.copy(status = UnlockStatus.TESTING, latencyMs = null) else item
                    }
                )
            }
            coroutineScope {
                if (needExitInfo) {
                    launch {
                        val exitInfo = unlockChecker.probeExitNodeInfo()
                        _unlockState.update { it.copy(exitNode = exitInfo) }
                    }
                }
                launch {
                    val result = unlockChecker.probeService(id)
                    _unlockState.update { state ->
                        state.copy(
                            results = state.results.map { item ->
                                if (item.id == id) result else item
                            },
                            lastCheckedAtMs = System.currentTimeMillis()
                        )
                    }
                }
            }
        }
    }

    fun refreshProxies() {
        viewModelScope.launch {
            _proxyState.update { it.copy(loading = true, error = null) }
            val controller = _uiState.value.controller
            runCatching { repo.apiClient.getProxyOverview(controller) }
                .onSuccess { overview ->
                    _proxyState.update { state ->
                        val currentGroup = state.selectedGroupName
                        val resolvedGroup = if (overview.groups.any { it.name == currentGroup }) {
                            currentGroup
                        } else {
                            overview.groups.firstOrNull()?.name.orEmpty()
                        }
                        state.copy(
                            overview = overview,
                            selectedGroupName = resolvedGroup,
                            loading = false,
                            error = null
                        )
                    }
                }
                .onFailure { err ->
                    _proxyState.update {
                        it.copy(
                            loading = false,
                            error = err.message ?: controller.baseUrl
                        )
                    }
                }
        }
    }

    fun selectGroup(groupName: String) {
        if (groupName == _proxyState.value.selectedGroupName) return
        prefs.edit().putString("proxy_last_group", groupName).apply()
        _proxyState.update { it.copy(selectedGroupName = groupName) }
    }

    fun switchOutboundMode(mode: String) {
        viewModelScope.launch {
            val ok = runCatching {
                repo.apiClient.setOutboundMode(_uiState.value.controller, mode)
            }.getOrDefault(false)
            if (ok) {
                _proxyState.update {
                    it.copy(overview = it.overview.copy(outboundMode = mode))
                }
                val label = when (mode) {
                    "global" -> str(R.string.mode_global)
                    "direct" -> str(R.string.mode_direct)
                    else -> str(R.string.mode_rule)
                }
                showToast(str(R.string.mode_switched, label), ToastTone.SUCCESS)
                refreshProxies()
            } else {
                showToast(str(R.string.mode_switch_failed), ToastTone.ERROR)
            }
        }
    }

    fun selectProxyNode(groupName: String, nodeName: String) {
        viewModelScope.launch {
            _proxyState.update { state ->
                val updatedGroups = state.overview.groups.map { g ->
                    if (g.name == groupName) g.copy(now = nodeName) else g
                }
                state.copy(overview = state.overview.copy(groups = updatedGroups))
            }

            val ok = runCatching {
                repo.apiClient.selectProxy(_uiState.value.controller, groupName, nodeName)
            }.getOrDefault(false)
            if (ok) {
                showToast(str(R.string.proxies_switched, groupName, nodeName), ToastTone.SUCCESS)
            } else {
                showToast(str(R.string.proxies_switch_failed), ToastTone.WARNING)
                refreshProxies()
            }
        }
    }

    fun testGroupDelay(groupName: String) {
        viewModelScope.launch {
            _proxyState.update { it.copy(testingGroupName = groupName) }
            val delays = runCatching {
                repo.apiClient.testGroupDelay(_uiState.value.controller, groupName)
            }.getOrDefault(emptyMap())

            if (delays.isNotEmpty()) {
                _proxyState.update { state ->
                    val updatedNodes = state.overview.nodes.toMutableMap()
                    delays.forEach { (name, ms) ->
                        val existing = updatedNodes[name]
                        if (existing != null) {
                            updatedNodes[name] = existing.copy(delayMs = if (ms > 0) ms else -1)
                        }
                    }
                    state.copy(
                        overview = state.overview.copy(nodes = updatedNodes),
                        testingGroupName = null
                    )
                }
                showToast(str(R.string.proxies_delay_done, delays.size), ToastTone.INFO)
            } else {
                _proxyState.update { it.copy(testingGroupName = null) }
                refreshProxies()
                showToast(str(R.string.proxies_delay_empty), ToastTone.WARNING)
            }
        }
    }

    fun testSingleNodeDelay(nodeName: String) {
        viewModelScope.launch {
            _proxyState.update { it.copy(testingNodeName = nodeName) }
            val ms = repo.apiClient.testNodeDelay(_uiState.value.controller, nodeName)
            _proxyState.update { state ->
                val updatedNodes = state.overview.nodes.toMutableMap()
                val existing = updatedNodes[nodeName]
                if (existing != null) {
                    updatedNodes[nodeName] = existing.copy(delayMs = ms)
                }
                state.copy(
                    overview = state.overview.copy(nodes = updatedNodes),
                    testingNodeName = null
                )
            }
        }
    }

    fun runInlineServiceToggle(action: String, @StringRes titleRes: Int) {
        if (_uiState.value.busy || _uiState.value.serviceTransition != null) return
        val title = str(titleRes)
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, serviceTransition = action) }
            val result = repo.runServiceActionStream(action) { _ -> }
            _uiState.update { it.copy(busy = false, serviceTransition = null) }
            refreshCoreState()
            if (result.isSuccess) {
                showToast(str(R.string.op_done, title), ToastTone.SUCCESS)
                if (action == "start" || action == "restart") {
                    launch { refreshLatencies() }
                }
            } else {
                val finalOutput = result.combinedOutput.ifBlank {
                    str(R.string.op_failed_fallback, result.exitCode)
                }
                _uiState.update {
                    it.copy(
                        operation = OperationDialogState(
                            visible = true,
                            title = title,
                            output = finalOutput,
                            running = false,
                            success = false
                        )
                    )
                }
                showToast(str(R.string.op_failed, title), ToastTone.ERROR)
            }
        }
    }

    fun runServiceAction(action: String, @StringRes titleRes: Int) {
        val title = str(titleRes)
        if (_uiState.value.busy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    busy = true,
                    operation = OperationDialogState(
                        visible = true,
                        title = title,
                        output = str(R.string.op_connecting),
                        running = true,
                        success = null
                    )
                )
            }
            val sb = StringBuilder()
            val result = repo.runServiceActionStream(action) { line ->
                if (sb.isNotEmpty()) sb.append('\n')
                sb.append(line)
                val snapshot = sb.toString()
                _uiState.update { st ->
                    st.copy(operation = st.operation.copy(output = snapshot))
                }
            }
            val finalOutput = result.combinedOutput.ifBlank {
                if (result.isSuccess) str(R.string.op_finished_fallback)
                else str(R.string.op_failed_fallback, result.exitCode)
            }
            _uiState.update {
                it.copy(
                    busy = false,
                    operation = it.operation.copy(
                        output = finalOutput,
                        running = false,
                        success = result.isSuccess
                    )
                )
            }
            showToast(
                str(if (result.isSuccess) R.string.op_done else R.string.op_failed, title),
                if (result.isSuccess) ToastTone.SUCCESS else ToastTone.ERROR
            )
            refreshCoreState()
            if (action == "update-kernel") refreshKernelInfo()
        }
    }

    fun runToolAction(subcommand: String, @StringRes titleRes: Int) {
        val title = str(titleRes)
        if (_uiState.value.busy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    busy = true,
                    operation = OperationDialogState(
                        visible = true,
                        title = title,
                        output = str(R.string.op_connecting),
                        running = true,
                        success = null
                    )
                )
            }
            val sb = StringBuilder()
            val result = repo.runToolStream(subcommand) { line ->
                if (sb.isNotEmpty()) sb.append('\n')
                sb.append(line)
                val snapshot = sb.toString()
                _uiState.update { st ->
                    st.copy(operation = st.operation.copy(output = snapshot))
                }
            }
            val finalOutput = result.combinedOutput.ifBlank {
                if (result.isSuccess) str(R.string.op_finished_fallback)
                else str(R.string.op_failed_fallback, result.exitCode)
            }
            _uiState.update {
                it.copy(
                    busy = false,
                    operation = it.operation.copy(
                        output = finalOutput,
                        running = false,
                        success = result.isSuccess
                    )
                )
            }
            showToast(
                str(if (result.isSuccess) R.string.op_done else R.string.op_failed, title),
                if (result.isSuccess) ToastTone.SUCCESS else ToastTone.ERROR
            )
            refreshCoreState()
            if (subcommand == "all" || subcommand == "upkernel" || subcommand == "upmihomo") {
                refreshKernelInfo()
            }
        }
    }

    fun installCoreEssentials() {
        runToolAction("all", R.string.op_setup_install_core)
    }

    fun saveSettings(newSettings: ModuleSettings, restartAfter: Boolean) {
        if (_uiState.value.busy) return
        val previous = _uiState.value.settings
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true) }
            val saved = repo.saveAllSettings(newSettings, previous = previous)
            if (saved.isFailure) {
                _uiState.update { it.copy(busy = false) }
                showToast(saved.exceptionOrNull()?.message ?: str(R.string.settings_save_failed), ToastTone.ERROR)
                return@launch
            }
            _uiState.update { it.copy(settings = newSettings, busy = false) }
            AutoUpdateScheduler.sync(getApplication(), newSettings)
            if (restartAfter) {
                runInlineServiceToggle("restart", R.string.op_apply_settings)
            } else {
                showToast(str(R.string.settings_saved), ToastTone.SUCCESS)
            }
        }
    }

    fun saveWifiRules(
        listMode: String,
        ssids: List<String>
    ) {
        val updated = _uiState.value.settings.copy(
            enableNetworkServiceControl = true,
            useModuleOnWifi = true,
            useSsidMatching = true,
            useWifiListMode = listMode,
            wifiSsids = ssids
        )
        saveSettings(updated, restartAfter = false)
    }

    fun saveSubscriptionsOnly(urls: List<String>) {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true) }
            val res = repo.saveSubscriptions(urls)
            _uiState.update { state ->
                state.copy(
                    busy = false,
                    settings = if (res.isSuccess) state.settings.copy(subscriptionUrls = urls) else state.settings
                )
            }
            showToast(
                if (res.isSuccess) str(R.string.sub_saved, urls.size)
                else res.combinedOutput.ifBlank { str(R.string.sub_save_failed) },
                if (res.isSuccess) ToastTone.SUCCESS else ToastTone.ERROR
            )
        }
    }

    fun loadWifiNetworks() {
        viewModelScope.launch {
            _uiState.update { it.copy(wifiInfoLoading = true) }
            repo.fetchWifiNetworks()
                .onSuccess { info ->
                    _uiState.update { it.copy(wifiInfo = info, wifiInfoLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(wifiInfoLoading = false) }
                    showToast(err.message ?: str(R.string.err_saved_ssids_failed), ToastTone.ERROR)
                }
        }
    }

    private suspend fun loadProfilesStore(legacyUrls: List<String>) {
        if (!_uiState.value.hasRoot) return
        val firstLoad = _profilesState.value.profiles.isEmpty()
        if (firstLoad) _profilesState.update { it.copy(loading = true) }
        profileRepo.loadProfiles(legacyUrls)
            .onSuccess { data ->
                _profilesState.update {
                    it.copy(
                        profiles = data.profiles,
                        activeProfileId = data.activeProfileId,
                        loading = false
                    )
                }
            }
            .onFailure {
                _profilesState.update { it.copy(loading = false) }
            }
    }

    fun addSubscriptionProfile(
        nameInput: String,
        urlInput: String,
        activateImmediately: Boolean,
        onCompleted: () -> Unit
    ) {
        val url = urlInput.trim()
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            showToast(str(R.string.sub_url_invalid), ToastTone.WARNING)
            return
        }
        if (_profilesState.value.addingBusy) return

        viewModelScope.launch {
            _profilesState.update { it.copy(addingBusy = true) }
            val draft = SubscriptionProfile(
                id = profileRepo.generateId(),
                name = nameInput.trim(),
                url = url,
                isLocal = false
            )
            val downloaded = profileRepo.downloadAndValidateProfile(
                profile = draft,
                preserveUserName = nameInput.trim().isNotEmpty()
            )
            downloaded.onFailure { err ->
                _profilesState.update { it.copy(addingBusy = false) }
                showToast(err.message ?: str(R.string.profile_err_download), ToastTone.ERROR)
                return@launch
            }
            val ready = downloaded.getOrThrow()
            val cur = _profilesState.value
            val updatedList = cur.profiles + ready
            val shouldActivate = activateImmediately || cur.activeProfileId == null
            var nextActiveId = cur.activeProfileId

            if (shouldActivate) {
                val act = profileRepo.activateProfile(ready, _uiState.value.status.running, _overrideState.value.data)
                if (act.isSuccess) {
                    nextActiveId = ready.id
                } else {
                    // Still keep the downloaded profile saved, but report activation error
                    profileRepo.saveManifest(updatedList, nextActiveId)
                    _profilesState.update {
                        it.copy(profiles = updatedList, activeProfileId = nextActiveId, addingBusy = false)
                    }
                    onCompleted()
                    showToast(act.exceptionOrNull()?.message ?: str(R.string.profile_err_activate), ToastTone.WARNING)
                    return@launch
                }
            }

            profileRepo.saveManifest(updatedList, nextActiveId)
            _profilesState.update {
                it.copy(
                    profiles = updatedList,
                    activeProfileId = nextActiveId,
                    addingBusy = false
                )
            }
            onCompleted()
            if (shouldActivate) {
                showToast(str(R.string.profile_added_activated, ready.name), ToastTone.SUCCESS)
                refreshCoreState()
            } else {
                showToast(str(R.string.profile_added, ready.name), ToastTone.SUCCESS)
            }
        }
    }

    fun editSubscriptionProfile(
        profileId: String,
        newNameInput: String,
        newUrlInput: String,
        onCompleted: () -> Unit
    ) {
        val existing = _profilesState.value.profiles.find { it.id == profileId } ?: return
        val trimmedName = newNameInput.trim()
        val trimmedUrl = newUrlInput.trim()
        if (!existing.isLocal &&
            !trimmedUrl.startsWith("http://", ignoreCase = true) &&
            !trimmedUrl.startsWith("https://", ignoreCase = true)
        ) {
            showToast(str(R.string.sub_url_invalid), ToastTone.WARNING)
            return
        }
        val urlChanged = !existing.isLocal && trimmedUrl != existing.url
        val updated = existing.copy(
            name = trimmedName.ifBlank { existing.name },
            url = if (existing.isLocal) "" else trimmedUrl
        )
        viewModelScope.launch {
            val list = _profilesState.value.profiles.map { if (it.id == profileId) updated else it }
            profileRepo.saveManifest(list, _profilesState.value.activeProfileId)
            _profilesState.update { it.copy(profiles = list) }
            onCompleted()
            if (urlChanged) {
                refreshSubscriptionProfile(profileId)
            } else {
                showToast(str(R.string.profile_saved_toast), ToastTone.SUCCESS)
            }
        }
    }

    fun refreshSubscriptionProfile(profileId: String) {
        val target = _profilesState.value.profiles.find { it.id == profileId } ?: return
        if (target.isLocal || target.url.isBlank()) return
        if (profileId in _profilesState.value.updatingIds) return

        viewModelScope.launch {
            _profilesState.update { it.copy(updatingIds = it.updatingIds + profileId) }
            val result = profileRepo.downloadAndValidateProfile(target, preserveUserName = true)
            result.onFailure { err ->
                _profilesState.update { it.copy(updatingIds = it.updatingIds - profileId) }
                showToast(err.message ?: str(R.string.profile_err_download), ToastTone.ERROR)
                return@launch
            }
            val fresh = result.getOrThrow()
            val isActive = _profilesState.value.activeProfileId == profileId
            if (isActive) {
                val act = profileRepo.activateProfile(fresh, _uiState.value.status.running, _overrideState.value.data)
                if (act.isFailure) {
                    _profilesState.update { st ->
                        st.copy(
                            profiles = st.profiles.map { if (it.id == profileId) fresh else it },
                            updatingIds = st.updatingIds - profileId
                        )
                    }
                    profileRepo.saveManifest(_profilesState.value.profiles, _profilesState.value.activeProfileId)
                    showToast(act.exceptionOrNull()?.message ?: str(R.string.profile_err_activate), ToastTone.ERROR)
                    return@launch
                }
            }
            val newList = _profilesState.value.profiles.map { if (it.id == profileId) fresh else it }
            profileRepo.saveManifest(newList, _profilesState.value.activeProfileId)
            _profilesState.update {
                it.copy(
                    profiles = newList,
                    updatingIds = it.updatingIds - profileId
                )
            }
            showToast(str(R.string.profile_updated_toast, fresh.name), ToastTone.SUCCESS)
            if (isActive) {
                refreshCoreState()
            }
        }
    }

    fun refreshAllSubscriptionProfiles() {
        val state = _profilesState.value
        val remotes = state.profiles.filter { !it.isLocal && it.url.isNotBlank() }
        if (remotes.isEmpty()) {
            showToast(str(R.string.profile_no_remote), ToastTone.INFO)
            return
        }
        if (state.refreshingAll) return

        viewModelScope.launch {
            _profilesState.update { it.copy(refreshingAll = true) }
            var okCount = 0
            var failCount = 0
            var activeUpdated = false
            val activeId = _profilesState.value.activeProfileId

            for (profile in remotes) {
                _profilesState.update { it.copy(updatingIds = it.updatingIds + profile.id) }
                val res = profileRepo.downloadAndValidateProfile(profile, preserveUserName = true)
                if (res.isSuccess) {
                    val fresh = res.getOrThrow()
                    okCount++
                    _profilesState.update { st ->
                        st.copy(
                            profiles = st.profiles.map { if (it.id == profile.id) fresh else it },
                            updatingIds = st.updatingIds - profile.id
                        )
                    }
                    if (profile.id == activeId) {
                        val act = profileRepo.activateProfile(fresh, _uiState.value.status.running, _overrideState.value.data)
                        if (act.isSuccess) activeUpdated = true else failCount++
                    }
                } else {
                    failCount++
                    _profilesState.update { it.copy(updatingIds = it.updatingIds - profile.id) }
                }
            }

            profileRepo.saveManifest(_profilesState.value.profiles, _profilesState.value.activeProfileId)
            _profilesState.update { it.copy(refreshingAll = false) }

            if (failCount == 0) {
                showToast(str(R.string.profile_refresh_all_ok, okCount), ToastTone.SUCCESS)
            } else {
                showToast(str(R.string.profile_refresh_all_partial, okCount, failCount), ToastTone.WARNING)
            }
            if (activeUpdated) {
                refreshCoreState()
            }
        }
    }

    fun activateSubscriptionProfile(profileId: String) {
        val state = _profilesState.value
        if (state.activatingId != null) return
        val target = state.profiles.find { it.id == profileId } ?: return
        if (state.activeProfileId == profileId && target.hasLocalFile) return

        viewModelScope.launch {
            _profilesState.update { it.copy(activatingId = profileId) }
            var ready = target
            if (!ready.hasLocalFile && !ready.isLocal && ready.url.isNotBlank()) {
                val dl = profileRepo.downloadAndValidateProfile(ready, preserveUserName = true)
                if (dl.isFailure) {
                    _profilesState.update { it.copy(activatingId = null) }
                    showToast(dl.exceptionOrNull()?.message ?: str(R.string.profile_err_download), ToastTone.ERROR)
                    return@launch
                }
                ready = dl.getOrThrow()
                _profilesState.update { st ->
                    st.copy(profiles = st.profiles.map { if (it.id == profileId) ready else it })
                }
            }

            val act = profileRepo.activateProfile(ready, _uiState.value.status.running, _overrideState.value.data)
            if (act.isFailure) {
                _profilesState.update { it.copy(activatingId = null) }
                showToast(act.exceptionOrNull()?.message ?: str(R.string.profile_err_activate), ToastTone.ERROR)
                return@launch
            }

            val updatedList = _profilesState.value.profiles.map { if (it.id == profileId) ready else it }
            profileRepo.saveManifest(updatedList, profileId)
            _profilesState.update {
                it.copy(
                    profiles = updatedList,
                    activeProfileId = profileId,
                    activatingId = null
                )
            }
            showToast(str(R.string.profile_switched_toast, ready.name), ToastTone.SUCCESS)
            refreshCoreState()
        }
    }

    fun updateActiveSubscriptionQuick() {
        val state = _profilesState.value
        val active = state.profiles.find { it.id == state.activeProfileId }
        if (active != null && !active.isLocal && active.url.isNotBlank()) {
            refreshSubscriptionProfile(active.id)
        } else {
            runServiceAction("subscription", R.string.op_subscription)
        }
    }

    fun deleteSubscriptionProfile(profileId: String) {
        val state = _profilesState.value
        val target = state.profiles.find { it.id == profileId } ?: return
        viewModelScope.launch {
            profileRepo.deleteProfileFile(profileId)
            val remaining = state.profiles.filterNot { it.id == profileId }
            val nextActive = if (state.activeProfileId == profileId) null else state.activeProfileId
            profileRepo.saveManifest(remaining, nextActive)
            _profilesState.update { it.copy(profiles = remaining, activeProfileId = nextActive) }
            showToast(str(R.string.profile_deleted_toast, target.name), ToastTone.INFO)
        }
    }

    fun moveSubscriptionProfile(profileId: String, moveUp: Boolean) {
        val list = _profilesState.value.profiles.toMutableList()
        val idx = list.indexOfFirst { it.id == profileId }
        if (idx < 0) return
        val swapIdx = if (moveUp) idx - 1 else idx + 1
        if (swapIdx !in list.indices) return
        val item = list.removeAt(idx)
        list.add(swapIdx, item)
        _profilesState.update { it.copy(profiles = list) }
        viewModelScope.launch {
            profileRepo.saveManifest(list, _profilesState.value.activeProfileId)
        }
    }

    fun loadProfileRawConfig(profileId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(rawConfigLoading = true) }
            val res = profileRepo.readProfileYaml(profileId)
                .recoverCatching {
                    if (profileId == _profilesState.value.activeProfileId) {
                        repo.fetchRawConfig().getOrThrow()
                    } else {
                        throw it
                    }
                }
            res.onSuccess { text -> _uiState.update { it.copy(rawConfig = text, rawConfigLoading = false) } }
                .onFailure { err ->
                    _uiState.update { it.copy(rawConfig = err.message ?: "", rawConfigLoading = false) }
                }
        }
    }

    fun loadRawConfig() {
        viewModelScope.launch {
            _uiState.update { it.copy(rawConfigLoading = true) }
            repo.fetchRawConfig()
                .onSuccess { text -> _uiState.update { it.copy(rawConfig = text, rawConfigLoading = false) } }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(rawConfig = err.message ?: "", rawConfigLoading = false)
                    }
                }
        }
    }

    fun loadLogs(source: LogSource = _uiState.value.logSource) {
        viewModelScope.launch {
            _uiState.update { it.copy(logSource = source, logsLoading = true) }
            repo.fetchLogs(source)
                .onSuccess { text -> _uiState.update { it.copy(logsText = text, logsLoading = false) } }
                .onFailure { err ->
                    _uiState.update { it.copy(logsText = err.message ?: "", logsLoading = false) }
                }
        }
    }

    fun loadAppFilterData() {
        viewModelScope.launch {
            _uiState.update { it.copy(appsLoading = true) }
            val filterRes = repo.fetchAppFilterConfig()
            val apps = if (_uiState.value.installedApps.isEmpty()) {
                repo.loadInstalledApps()
            } else {
                _uiState.value.installedApps
            }
            _uiState.update { state ->
                state.copy(
                    appFilter = filterRes.getOrDefault(state.appFilter),
                    installedApps = apps,
                    appsLoading = false
                )
            }
        }
    }

    fun saveAppFilter(config: AppFilterConfig, restartAfter: Boolean) {
        viewModelScope.launch {
            val res = repo.saveAppFilterConfig(config)
            if (res.isSuccess) {
                _uiState.update { it.copy(appFilter = config) }
                if (restartAfter) {
                    runInlineServiceToggle("restart", R.string.op_apply_app_filter)
                } else {
                    showToast(str(R.string.app_filter_saved, config.selectedPackages.size), ToastTone.SUCCESS)
                }
            } else {
                showToast(res.exceptionOrNull()?.message ?: str(R.string.app_filter_save_failed), ToastTone.ERROR)
            }
        }
    }

    private suspend fun loadOverrideStore() {
        if (!_uiState.value.hasRoot) return
        overrideRepo.load().onSuccess { data ->
            _overrideState.update { it.copy(data = data, loaded = true) }
        }
    }

    fun newOverrideRuleId(): String = overrideRepo.newRuleId()

    fun toggleOverrideEnabled(enabled: Boolean) {
        val current = _overrideState.value.data
        if (current.config.enabled == enabled || _overrideState.value.saving) return
        val next = current.copy(config = current.config.copy(enabled = enabled))
        saveAndApplyOverride(next, onCompleted = {})
    }

    fun saveAndApplyOverride(
        data: OverrideStoreData,
        onCompleted: () -> Unit
    ) {
        if (_overrideState.value.saving) return
        if (data.config.enabled && data.hasCustomYaml) {
            val syntax = YamlOverrideEngine.validateOverrideSyntax(data.rawYaml)
            if (syntax.isFailure) {
                showToast(syntax.exceptionOrNull()?.message ?: str(R.string.override_syntax_err), ToastTone.ERROR)
                return
            }
        }
        viewModelScope.launch {
            _overrideState.update { it.copy(saving = true) }
            val saved = overrideRepo.save(data)
            if (saved.isFailure) {
                _overrideState.update { it.copy(saving = false) }
                showToast(saved.exceptionOrNull()?.message ?: str(R.string.err_override_save_failed), ToastTone.ERROR)
                return@launch
            }
            _overrideState.update { it.copy(data = data, loaded = true) }

            val pState = _profilesState.value
            val active = pState.profiles.find { it.id == pState.activeProfileId }
            val hasConfig = _uiState.value.status.hasValidConfig || active?.hasLocalFile == true
            if (hasConfig) {
                val applied = profileRepo.reapplyOverride(active, _uiState.value.status.running, data)
                _overrideState.update { it.copy(saving = false) }
                if (applied.isFailure) {
                    showToast(applied.exceptionOrNull()?.message ?: str(R.string.override_apply_failed), ToastTone.ERROR)
                    return@launch
                }
                onCompleted()
                showToast(
                    str(if (data.config.enabled) R.string.override_applied_toast else R.string.override_disabled_restored_toast),
                    ToastTone.SUCCESS
                )
                refreshCoreState()
            } else {
                _overrideState.update { it.copy(saving = false) }
                onCompleted()
                showToast(str(R.string.override_saved_only_toast), ToastTone.SUCCESS)
            }
        }
    }

    fun loadOverridePreview(draft: OverrideStoreData) {
        if (draft.hasCustomYaml) {
            val syntax = YamlOverrideEngine.validateOverrideSyntax(draft.rawYaml)
            if (syntax.isFailure) {
                showToast(syntax.exceptionOrNull()?.message ?: str(R.string.override_syntax_err), ToastTone.ERROR)
                return
            }
        }
        viewModelScope.launch {
            _overrideState.update { it.copy(previewLoading = true, previewYaml = null) }
            val previewRes = profileRepo.previewMergedYaml(
                activeProfileId = _profilesState.value.activeProfileId,
                overrideData = draft.copy(config = draft.config.copy(enabled = true))
            )
            previewRes.onSuccess { merged ->
                val check = overrideRepo.validateMergedWithMihomo(merged)
                if (check.isSuccess) {
                    _overrideState.update { it.copy(previewYaml = merged, previewLoading = false) }
                    showToast(str(R.string.override_check_passed), ToastTone.SUCCESS)
                } else {
                    _overrideState.update { it.copy(previewYaml = merged, previewLoading = false) }
                    showToast(check.exceptionOrNull()?.message ?: str(R.string.profile_err_validate), ToastTone.WARNING)
                }
            }.onFailure { err ->
                _overrideState.update { it.copy(previewLoading = false) }
                showToast(err.message ?: str(R.string.override_syntax_err), ToastTone.ERROR)
            }
        }
    }

    fun clearOverridePreview() {
        _overrideState.update { it.copy(previewYaml = null, previewLoading = false) }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            val res = repo.setManualMode(!enabled)
            if (res.isSuccess) {
                _uiState.update { it.copy(status = it.status.copy(manualMode = !enabled)) }
                showToast(
                    str(if (enabled) R.string.adv_autostart_on_toast else R.string.adv_autostart_off_toast),
                    ToastTone.SUCCESS
                )
            } else {
                showToast(res.exceptionOrNull()?.message ?: str(R.string.settings_save_failed), ToastTone.ERROR)
            }
        }
    }

    fun loadHotspotConfig() {
        viewModelScope.launch {
            repo.fetchHotspotConfig().onSuccess { cfg ->
                _uiState.update { it.copy(hotspotConfig = cfg, hotspotLoaded = true) }
            }
        }
    }

    fun saveHotspotConfig(config: HotspotProxyConfig, restartAfter: Boolean) {
        viewModelScope.launch {
            val res = repo.saveHotspotConfig(config)
            if (res.isSuccess) {
                _uiState.update { it.copy(hotspotConfig = config, hotspotLoaded = true) }
                if (restartAfter) {
                    runInlineServiceToggle("restart", R.string.op_apply_settings)
                } else {
                    showToast(str(R.string.settings_saved), ToastTone.SUCCESS)
                }
            } else {
                showToast(res.exceptionOrNull()?.message ?: str(R.string.settings_save_failed), ToastTone.ERROR)
            }
        }
    }

    fun runClearFakeIpCache() {
        runServiceAction("clear-cache", R.string.op_clear_cache)
    }

    fun runDiagnostics() {
        runServiceAction("diagnostics", R.string.op_diagnostics)
    }

    fun dismissOperationDialog() {
        _uiState.update { it.copy(operation = it.operation.copy(visible = false)) }
    }

    fun showMessage(message: String) {
        showToast(message, ToastTone.INFO)
    }

    fun showToast(message: String, tone: ToastTone = ToastTone.INFO) {
        _toastState.value = ToastEvent(
            id = toastIdGen.incrementAndGet(),
            message = message,
            tone = tone
        )
    }

    fun dismissToast(id: Long? = null) {
        _toastState.update { current ->
            if (id == null || current?.id == id) null else current
        }
    }

    override fun onCleared() {
        trafficJob?.cancel()
        connectionsJob?.cancel()
        RootShell.closeSessionAsync()
        super.onCleared()
    }
}
