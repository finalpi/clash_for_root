package com.finalpi.clashformagisk.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.AppFilterConfig
import com.finalpi.clashformagisk.data.AutoUpdateScheduler
import com.finalpi.clashformagisk.data.ControllerConfig
import com.finalpi.clashformagisk.data.InstalledAppItem
import com.finalpi.clashformagisk.data.KernelInfo
import com.finalpi.clashformagisk.data.LogSource
import com.finalpi.clashformagisk.data.ModuleRepository
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.data.ModuleStatus
import com.finalpi.clashformagisk.data.ProxyOverview
import com.finalpi.clashformagisk.data.SiteLatency
import com.finalpi.clashformagisk.data.TrafficState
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

data class OperationDialogState(
    val visible: Boolean = false,
    val title: String = "",
    val output: String = "",
    val running: Boolean = false
)

data class MainUiState(
    val rootChecked: Boolean = false,
    val hasRoot: Boolean = true,
    val status: ModuleStatus = ModuleStatus(),
    val settings: ModuleSettings = ModuleSettings(),
    val kernelInfo: KernelInfo = KernelInfo(),
    val controller: ControllerConfig = ControllerConfig(),
    val proxyOverview: ProxyOverview = ProxyOverview(),
    val selectedGroupName: String = "",
    val proxiesLoading: Boolean = false,
    val testingGroupName: String? = null,
    val testingNodeName: String? = null,
    val proxyError: String? = null,
    val traffic: TrafficState = TrafficState(),
    val latencies: List<SiteLatency> = listOf(
        SiteLatency("Baidu", "https://www.baidu.com/"),
        SiteLatency("Google", "https://www.google.com/generate_204"),
        SiteLatency("YouTube", "https://www.youtube.com/")
    ),
    val savedSsids: List<String> = emptyList(),
    val savedSsidsLoading: Boolean = false,
    val rawConfig: String = "",
    val rawConfigLoading: Boolean = false,
    val logSource: LogSource = LogSource.RUNS,
    val logsText: String = "",
    val logsLoading: Boolean = false,
    val appFilter: AppFilterConfig = AppFilterConfig(),
    val installedApps: List<InstalledAppItem> = emptyList(),
    val appsLoading: Boolean = false,
    val busy: Boolean = false,
    val operation: OperationDialogState = OperationDialogState(),
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = ModuleRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var trafficJob: Job? = null
    private var connectionsJob: Job? = null

    private fun str(@StringRes resId: Int, vararg args: Any): String {
        return getApplication<Application>().getString(resId, *args)
    }

    init {
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            val rooted = repo.checkRoot()
            _uiState.update { it.copy(rootChecked = true, hasRoot = rooted) }
            if (!rooted) {
                showMessage(str(R.string.root_missing_toast))
                return@launch
            }
            refreshCoreState()
            launch { refreshKernelInfo() }
            launch { refreshLatencies() }
            startTrafficMonitor()
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            refreshCoreState()
            launch { refreshKernelInfo() }
            launch { refreshLatencies() }
        }
    }

    suspend fun refreshCoreState() {
        val statusResult = repo.fetchStatus()
        val settingsResult = repo.fetchSettings()
        val controller = repo.fetchControllerConfig()

        _uiState.update { state ->
            var next = state.copy(controller = controller)
            statusResult.onSuccess { st -> next = next.copy(status = st) }
            settingsResult.onSuccess { cfg -> next = next.copy(settings = cfg) }
            next
        }
        settingsResult.onSuccess { cfg ->
            AutoUpdateScheduler.sync(getApplication(), cfg)
        }

        if (_uiState.value.status.running) {
            refreshProxies()
        } else {
            _uiState.update {
                it.copy(
                    proxyOverview = ProxyOverview(),
                    proxyError = str(R.string.proxies_stopped)
                )
            }
        }
    }

    private fun startTrafficMonitor() {
        trafficJob?.cancel()
        connectionsJob?.cancel()

        trafficJob = viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                if (state.hasRoot && state.status.running) {
                    runCatching {
                        repo.apiClient.streamTraffic(state.controller) { down, up ->
                            _uiState.update { cur ->
                                val downHist = (cur.traffic.downHistory + down).takeLast(45)
                                val upHist = (cur.traffic.upHistory + up).takeLast(45)
                                cur.copy(
                                    traffic = cur.traffic.copy(
                                        downBytesPerSec = down,
                                        upBytesPerSec = up,
                                        downHistory = downHist,
                                        upHistory = upHist
                                    )
                                )
                            }
                        }
                    }
                } else {
                    _uiState.update { cur ->
                        if (cur.traffic.downBytesPerSec != 0L || cur.traffic.upBytesPerSec != 0L) {
                            cur.copy(traffic = cur.traffic.copy(downBytesPerSec = 0L, upBytesPerSec = 0L))
                        } else cur
                    }
                }
                delay(2000)
            }
        }

        connectionsJob = viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                if (state.hasRoot && state.status.running) {
                    val totals = repo.apiClient.getConnectionsTotals(state.controller)
                    if (totals != null) {
                        _uiState.update { cur ->
                            cur.copy(
                                traffic = cur.traffic.copy(
                                    totalDownload = totals.first,
                                    totalUpload = totals.second,
                                    activeConnections = totals.third
                                )
                            )
                        }
                    }
                }
                delay(4000)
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
                showMessage(str(if (enabled) R.string.mirror_enabled else R.string.mirror_disabled))
            } else {
                showMessage(res.combinedOutput.ifBlank { str(R.string.settings_save_failed) })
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
                showMessage(str(if (stable) R.string.channel_stable_toast else R.string.channel_alpha_toast))
                refreshKernelInfo()
            } else {
                showMessage(res.combinedOutput.ifBlank { str(R.string.settings_save_failed) })
            }
        }
    }

    fun refreshLatencies() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(latencies = state.latencies.map { it.copy(loading = true, timedOut = false) })
            }
            val results = coroutineScope {
                _uiState.value.latencies.map { site ->
                    async {
                        val ms = repo.apiClient.probeSiteLatency(site.url)
                        site.copy(
                            delayMs = ms,
                            timedOut = ms == null,
                            loading = false
                        )
                    }
                }.awaitAll()
            }
            _uiState.update { it.copy(latencies = results) }
        }
    }

    fun refreshProxies() {
        viewModelScope.launch {
            _uiState.update { it.copy(proxiesLoading = true, proxyError = null) }
            val controller = _uiState.value.controller
            runCatching { repo.apiClient.getProxyOverview(controller) }
                .onSuccess { overview ->
                    _uiState.update { state ->
                        val currentGroup = state.selectedGroupName
                        val resolvedGroup = if (overview.groups.any { it.name == currentGroup }) {
                            currentGroup
                        } else {
                            overview.groups.firstOrNull()?.name.orEmpty()
                        }
                        state.copy(
                            proxyOverview = overview,
                            selectedGroupName = resolvedGroup,
                            proxiesLoading = false,
                            proxyError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            proxiesLoading = false,
                            proxyError = err.message ?: controller.baseUrl
                        )
                    }
                }
        }
    }

    fun selectGroup(groupName: String) {
        _uiState.update { it.copy(selectedGroupName = groupName) }
    }

    fun switchOutboundMode(mode: String) {
        viewModelScope.launch {
            val ok = runCatching {
                repo.apiClient.setOutboundMode(_uiState.value.controller, mode)
            }.getOrDefault(false)
            if (ok) {
                _uiState.update {
                    it.copy(proxyOverview = it.proxyOverview.copy(outboundMode = mode))
                }
                val label = when (mode) {
                    "global" -> str(R.string.mode_global)
                    "direct" -> str(R.string.mode_direct)
                    else -> str(R.string.mode_rule)
                }
                showMessage(str(R.string.mode_switched, label))
                refreshProxies()
            } else {
                showMessage(str(R.string.mode_switch_failed))
            }
        }
    }

    fun selectProxyNode(groupName: String, nodeName: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                val updatedGroups = state.proxyOverview.groups.map { g ->
                    if (g.name == groupName) g.copy(now = nodeName) else g
                }
                state.copy(proxyOverview = state.proxyOverview.copy(groups = updatedGroups))
            }

            val ok = runCatching {
                repo.apiClient.selectProxy(_uiState.value.controller, groupName, nodeName)
            }.getOrDefault(false)
            if (ok) {
                showMessage(str(R.string.proxies_switched, groupName, nodeName))
            } else {
                showMessage(str(R.string.proxies_switch_failed))
                refreshProxies()
            }
        }
    }

    fun testGroupDelay(groupName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(testingGroupName = groupName) }
            val delays = runCatching {
                repo.apiClient.testGroupDelay(_uiState.value.controller, groupName)
            }.getOrDefault(emptyMap())

            if (delays.isNotEmpty()) {
                _uiState.update { state ->
                    val updatedNodes = state.proxyOverview.nodes.toMutableMap()
                    delays.forEach { (name, ms) ->
                        val existing = updatedNodes[name]
                        if (existing != null) {
                            updatedNodes[name] = existing.copy(delayMs = if (ms > 0) ms else -1)
                        }
                    }
                    state.copy(
                        proxyOverview = state.proxyOverview.copy(nodes = updatedNodes),
                        testingGroupName = null
                    )
                }
                showMessage(str(R.string.proxies_delay_done, delays.size))
            } else {
                _uiState.update { it.copy(testingGroupName = null) }
                refreshProxies()
                showMessage(str(R.string.proxies_delay_empty))
            }
        }
    }

    fun testSingleNodeDelay(nodeName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(testingNodeName = nodeName) }
            val ms = repo.apiClient.testNodeDelay(_uiState.value.controller, nodeName)
            _uiState.update { state ->
                val updatedNodes = state.proxyOverview.nodes.toMutableMap()
                val existing = updatedNodes[nodeName]
                if (existing != null) {
                    updatedNodes[nodeName] = existing.copy(delayMs = ms)
                }
                state.copy(
                    proxyOverview = state.proxyOverview.copy(nodes = updatedNodes),
                    testingNodeName = null
                )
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
                        running = true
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
                    operation = it.operation.copy(output = finalOutput, running = false)
                )
            }
            showMessage(str(if (result.isSuccess) R.string.op_done else R.string.op_failed, title))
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
                        running = true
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
                    operation = it.operation.copy(output = finalOutput, running = false)
                )
            }
            showMessage(str(if (result.isSuccess) R.string.op_done else R.string.op_failed, title))
            refreshCoreState()
        }
    }

    fun saveSettings(newSettings: ModuleSettings, restartAfter: Boolean) {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true) }
            val saved = repo.saveAllSettings(newSettings)
            if (saved.isFailure) {
                _uiState.update { it.copy(busy = false) }
                showMessage(saved.exceptionOrNull()?.message ?: str(R.string.settings_save_failed))
                return@launch
            }
            _uiState.update { it.copy(settings = newSettings, busy = false) }
            AutoUpdateScheduler.sync(getApplication(), newSettings)
            if (restartAfter) {
                runServiceAction("restart", R.string.op_apply_settings)
            } else {
                showMessage(str(R.string.settings_saved))
            }
        }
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
            showMessage(
                if (res.isSuccess) str(R.string.sub_saved, urls.size)
                else res.combinedOutput.ifBlank { str(R.string.sub_save_failed) }
            )
        }
    }

    fun loadSavedSsids() {
        viewModelScope.launch {
            _uiState.update { it.copy(savedSsidsLoading = true) }
            repo.fetchSavedSsids()
                .onSuccess { ssids ->
                    _uiState.update { it.copy(savedSsids = ssids, savedSsidsLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(savedSsidsLoading = false) }
                    showMessage(err.message ?: str(R.string.settings_save_failed))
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
                    runServiceAction("restart", R.string.op_apply_app_filter)
                } else {
                    showMessage(str(R.string.app_filter_saved, config.selectedPackages.size))
                }
            } else {
                showMessage(res.exceptionOrNull()?.message ?: str(R.string.app_filter_save_failed))
            }
        }
    }

    fun dismissOperationDialog() {
        _uiState.update { it.copy(operation = it.operation.copy(visible = false)) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
