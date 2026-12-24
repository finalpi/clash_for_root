package com.finalpi.clashformagisk.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.rememberShimmerBrush
import com.finalpi.clashformagisk.ui.components.tactileClickable

/**
 * Dedicated, clutter-free Wi-Fi SSID Rules Manager:
 * - Surfaces the currently connected Wi-Fi with 1-tap toggle.
 * - Visual Blacklist vs Whitelist mode cards with plain-language explanations.
 * - Instant search over all saved Android Wi-Fi networks + clean manual add for hidden SSIDs.
 * - Grouped list (Selected pinned at top, Saved networks cleanly below) with zero chip-wall soup.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiRulesScreen(
    state: MainUiState,
    onRefreshWifi: () -> Unit,
    onSaveWifiRules: (useSsidMatching: Boolean, listMode: String, ssids: List<String>, restartAfter: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var useSsidMatching by remember(state.settings) { mutableStateOf(state.settings.useSsidMatching) }
    var listMode by remember(state.settings) { mutableStateOf(state.settings.useWifiListMode) }
    var selectedSsids by remember(state.settings) { mutableStateOf(state.settings.wifiSsids) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var manualSsidInput by remember { mutableStateOf("") }

    val isDirty = useSsidMatching != state.settings.useSsidMatching ||
        listMode != state.settings.useWifiListMode ||
        selectedSsids != state.settings.wifiSsids

    LaunchedEffect(Unit) {
        if (state.hasRoot && !state.wifiInfoLoading) {
            onRefreshWifi()
        }
    }

    val currentSsid = state.wifiInfo.currentSsid
    val queryTrimmed = searchQuery.trim()

    val filteredSelected = remember(selectedSsids, queryTrimmed) {
        selectedSsids.filter { queryTrimmed.isEmpty() || it.contains(queryTrimmed, ignoreCase = true) }
    }
    val filteredAvailable = remember(state.wifiInfo.savedSsids, selectedSsids, currentSsid, queryTrimmed) {
        val selectedSet = selectedSsids.toSet()
        val combined = LinkedHashSet<String>()
        if (currentSsid.isNotBlank() && currentSsid !in selectedSet) {
            combined.add(currentSsid)
        }
        state.wifiInfo.savedSsids.forEach { ssid ->
            if (ssid !in selectedSet) combined.add(ssid)
        }
        combined
            .filter { queryTrimmed.isEmpty() || it.contains(queryTrimmed, ignoreCase = true) }
            .sortedWith(
                compareByDescending<String> { it == currentSsid }
                    .thenBy { it.lowercase() }
            )
    }

    fun toggleSsid(ssid: String) {
        selectedSsids = if (ssid in selectedSsids) selectedSsids - ssid else selectedSsids + ssid
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.wifi_manual_add_title)) },
            text = {
                OutlinedTextField(
                    value = manualSsidInput,
                    onValueChange = { manualSsidInput = it },
                    label = { Text(stringResource(R.string.wifi_input_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = manualSsidInput.trim()
                    if (trimmed.isNotEmpty() && trimmed !in selectedSsids) {
                        selectedSsids = selectedSsids + trimmed
                    }
                    manualSsidInput = ""
                    showAddDialog = false
                }) { Text(stringResource(R.string.action_add)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    val modeShort = stringResource(
        if (listMode == "blacklist") R.string.app_filter_blacklist_short else R.string.app_filter_whitelist_short
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.wifi_rules_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (useSsidMatching) {
                                stringResource(R.string.app_filter_subtitle, selectedSsids.size, modeShort)
                            } else {
                                stringResource(R.string.wifi_rules_disabled_short)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefreshWifi,
                        enabled = !state.wifiInfoLoading
                    ) {
                        if (state.wifiInfoLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh)
                            )
                        }
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.wifi_manual_add_title)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = if (isDirty) 96.dp else 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Master SSID Matching Toggle
                item(key = "__master") {
                    TonalCard(contentPadding = 14.dp) {
                        SettingToggleRow(
                            title = stringResource(R.string.pref_ssid_match),
                            subtitle = stringResource(R.string.pref_ssid_match_desc),
                            checked = useSsidMatching,
                            onCheckedChange = { useSsidMatching = it }
                        )
                    }
                }

                // Visual Mode Cards (Blacklist vs Whitelist)
                item(key = "__mode_cards") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WifiModeCard(
                            icon = Icons.Rounded.WifiOff,
                            title = stringResource(R.string.app_filter_blacklist_short),
                            subtitle = stringResource(R.string.wifi_mode_blacklist_desc),
                            selected = listMode == "blacklist",
                            onClick = { listMode = "blacklist" },
                            modifier = Modifier.weight(1f)
                        )
                        WifiModeCard(
                            icon = Icons.Rounded.Shield,
                            title = stringResource(R.string.app_filter_whitelist_short),
                            subtitle = stringResource(R.string.wifi_mode_whitelist_desc),
                            selected = listMode == "whitelist",
                            onClick = { listMode = "whitelist" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Currently Connected Wi-Fi Hero Banner (1-Tap Add / Remove!)
                if (currentSsid.isNotBlank()) {
                    item(key = "__current_wifi") {
                        val inList = currentSsid in selectedSsids
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Wifi,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.wifi_current_connected),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        text = currentSsid,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = { toggleSsid(currentSsid) },
                                    shape = RoundedCornerShape(999.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (inList) Icons.Rounded.Check else Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(if (inList) R.string.wifi_in_list else R.string.wifi_add_to_list),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean Tonal Search Pill
                item(key = "__search") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(
                                            R.string.wifi_search_hint,
                                            state.wifiInfo.savedSsids.size
                                        ),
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
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_clear),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick-add custom SSID right from search bar when not yet in list
                if (queryTrimmed.isNotEmpty() &&
                    queryTrimmed !in selectedSsids &&
                    queryTrimmed !in state.wifiInfo.savedSsids
                ) {
                    item(key = "__quick_add") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .tactileClickable {
                                    selectedSsids = selectedSsids + queryTrimmed
                                    searchQuery = ""
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.wifi_quick_add_query, queryTrimmed),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Section 1: Selected SSIDs
                item(key = "__hdr_selected") {
                    SectionCountHeader(
                        title = stringResource(R.string.wifi_section_selected),
                        count = filteredSelected.size
                    )
                }

                if (filteredSelected.isEmpty()) {
                    item(key = "__empty_selected") {
                        TonalCard(contentPadding = 16.dp) {
                            Text(
                                text = stringResource(R.string.wifi_empty_selected_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredSelected, key = { "sel::$it" }) { ssid ->
                        WifiSsidRow(
                            ssid = ssid,
                            selected = true,
                            isCurrent = ssid == currentSsid,
                            onClick = { toggleSsid(ssid) },
                            modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                        )
                    }
                }

                // Section 2: Saved Wi-Fi Networks on Device
                item(key = "__hdr_saved") {
                    Spacer(Modifier.height(4.dp))
                    SectionCountHeader(
                        title = stringResource(R.string.wifi_saved_label),
                        count = filteredAvailable.size
                    )
                }

                if (state.wifiInfoLoading && filteredAvailable.isEmpty()) {
                    items(4, key = { "__shimmer_wifi_$it" }) {
                        val shimmer = rememberShimmerBrush()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(shimmer)
                        )
                    }
                } else if (filteredAvailable.isEmpty()) {
                    item(key = "__empty_saved") {
                        TonalCard(contentPadding = 16.dp) {
                            Text(
                                text = stringResource(
                                    if (queryTrimmed.isNotEmpty()) R.string.wifi_no_match else R.string.wifi_all_selected_or_empty
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredAvailable, key = { "avail::$it" }) { ssid ->
                        WifiSsidRow(
                            ssid = ssid,
                            selected = false,
                            isCurrent = ssid == currentSsid,
                            onClick = { toggleSsid(ssid) },
                            modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                        )
                    }
                }
            }

            // Floating Save Bar (slides up ONLY when changes are made!)
            AnimatedVisibility(
                visible = isDirty,
                enter = slideInVertically(AppMotion.defaultSpatial()) { it } + fadeIn(AppMotion.effects()),
                exit = slideOutVertically(AppMotion.defaultSpatial()) { it } + fadeOut(AppMotion.effects(140)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSaveWifiRules(useSsidMatching, listMode, selectedSsids, false)
                            },
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .weight(0.9f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_save))
                        }
                        Button(
                            onClick = {
                                onSaveWifiRules(useSsidMatching, listMode, selectedSsids, true)
                                onBack()
                            },
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_save_restart))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WifiModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = AppMotion.effects(180),
        label = "wifiModeBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface,
        animationSpec = AppMotion.effects(180),
        label = "wifiModeFg"
    )
    val subFg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effects(180),
        label = "wifiModeSubFg"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .tactileClickable(pressedScale = 0.97f, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (selected) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subFg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionCountHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun WifiSsidRow(
    ssid: String,
    selected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = AppMotion.effects(180),
        label = "ssidRowBg"
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .tactileClickable(pressedScale = 0.98f, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ssid,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isCurrent) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.wifi_current_connected),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
