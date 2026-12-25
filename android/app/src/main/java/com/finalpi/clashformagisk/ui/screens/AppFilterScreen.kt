package com.finalpi.clashformagisk.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.AppFilterConfig
import com.finalpi.clashformagisk.data.InstalledAppItem
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.PredictiveBackContainer
import com.finalpi.clashformagisk.ui.components.ScrollAwareTopBarDivider
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.tactileClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFilterScreen(
    state: MainUiState,
    onLoad: () -> Unit,
    onSave: (AppFilterConfig, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var mode by remember(state.appFilter) { mutableStateOf(state.appFilter.mode) }
    var selected by remember(state.appFilter) { mutableStateOf(state.appFilter.selectedPackages) }
    var query by remember { mutableStateOf("") }
    var showSystem by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onLoad()
    }

    val filteredApps = remember(state.installedApps, query, showSystem, selected) {
        val q = query.trim()
        state.installedApps
            .filter { showSystem || !it.isSystem || it.packageName in selected }
            .filter {
                q.isEmpty() ||
                    it.label.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true)
            }
            .sortedWith(
                compareByDescending<InstalledAppItem> { it.packageName in selected }
                    .thenBy { it.isSystem }
                    .thenBy { it.label.lowercase() }
            )
    }

    val modeShort = stringResource(
        if (mode == "blacklist") R.string.app_filter_blacklist_short else R.string.app_filter_whitelist_short
    )

    val listState = rememberLazyListState()

    PredictiveBackContainer(onBack = onBack) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(R.string.tool_app_filter), style = MaterialTheme.typography.titleLarge)
                            Text(
                                stringResource(R.string.app_filter_subtitle, selected.size, modeShort),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
                ScrollAwareTopBarDivider(visible = listState.canScrollBackward)
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        val willRestart = state.status.running
                        Button(
                            onClick = {
                                onSave(state.appFilter.copy(mode = mode, selectedPackages = selected), willRestart)
                                onBack()
                            },
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                stringResource(
                                    if (willRestart) R.string.action_apply_changes else R.string.action_save_list
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            SlidingPillTabs(
                options = listOf(
                    ConnectedOption("blacklist", stringResource(R.string.app_filter_blacklist)),
                    ConnectedOption("whitelist", stringResource(R.string.app_filter_whitelist))
                ),
                selected = mode,
                onSelect = { mode = it },
                height = 41.dp,
                cornerRadius = 15.dp
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(15.dp),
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
                                    text = stringResource(R.string.app_filter_search),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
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

                val sysBg by animateColorAsState(
                    if (showSystem) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                    AppMotion.effects(180),
                    label = "sysBg"
                )
                val sysFg by animateColorAsState(
                    if (showSystem) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    AppMotion.effects(180),
                    label = "sysFg"
                )
                Surface(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .tactileClickable(pressedScale = 0.96f) { showSystem = !showSystem },
                    shape = RoundedCornerShape(15.dp),
                    color = sysBg
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.app_filter_system),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (showSystem) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = sysFg
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (state.appsLoading && state.installedApps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val checked = app.packageName in selected
                        AppRowItem(
                            app = app,
                            checked = checked,
                            onToggle = {
                                selected = if (checked) selected - app.packageName else selected + app.packageName
                            },
                            modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun AppRowItem(
    app: InstalledAppItem,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconBitmap = remember(app.packageName) {
        runCatching { app.icon?.toBitmap(80, 80)?.asImageBitmap() }.getOrNull()
    }
    val bg by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = AppMotion.effects(180),
        label = "appRowBg"
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .tactileClickable(pressedScale = 0.985f, onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
        }
    }
}
