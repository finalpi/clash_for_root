package com.finalpi.clashformagisk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Web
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.data.SubscriptionProfile
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.ProfilesUiState
import com.finalpi.clashformagisk.ui.components.AppMotion
import com.finalpi.clashformagisk.ui.components.BloomCardBackdrop
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.components.GroupBadgeIcon
import com.finalpi.clashformagisk.ui.components.SheetToastPortal
import com.finalpi.clashformagisk.ui.components.TonalCard
import com.finalpi.clashformagisk.ui.components.formatBytes
import com.finalpi.clashformagisk.ui.components.rememberShimmerBrush
import com.finalpi.clashformagisk.ui.components.splitLeadingEmoji
import com.finalpi.clashformagisk.ui.components.tactileClickable
import com.finalpi.clashformagisk.ui.theme.AppColors
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Flagship Multi-Subscription Manager Screen
 * (inspired by FlClash ProfilesView, Mihomo Party ProfileItem & Clash Verge Rev).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesScreen(
    state: MainUiState,
    profilesStateFlow: StateFlow<ProfilesUiState>,
    autoOpenAddSheet: Boolean = false,
    onAutoOpenAddSheetConsumed: () -> Unit = {},
    onAddProfile: (name: String, url: String, activateNow: Boolean, onCompleted: () -> Unit) -> Unit,
    onEditProfile: (id: String, name: String, url: String, onCompleted: () -> Unit) -> Unit,
    onActivateProfile: (String) -> Unit,
    onRefreshProfile: (String) -> Unit,
    onRefreshAllProfiles: () -> Unit,
    onDeleteProfile: (String) -> Unit,
    onMoveProfile: (String, Boolean) -> Unit,
    onSaveSettings: (ModuleSettings, Boolean) -> Unit,
    onUpdateGeoX: () -> Unit,
    onUpdateDashboard: () -> Unit,
    onLoadRawConfig: () -> Unit,
    onLoadProfileConfig: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val profilesState by profilesStateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var showAddSheet by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<SubscriptionProfile?>(null) }
    var actionSheetProfile by remember { mutableStateOf<SubscriptionProfile?>(null) }
    var deletingProfile by remember { mutableStateOf<SubscriptionProfile?>(null) }
    var showConfigViewer by remember { mutableStateOf(false) }
    var viewingConfigTitle by remember { mutableStateOf("") }
    var viewingProfileId by remember { mutableStateOf<String?>(null) }
    var showUpdatedInsteadOfExpire by remember { mutableStateOf(false) }
    var automationExpanded by remember { mutableStateOf(false) }

    val configCopiedMsg = stringResource(R.string.config_copied)
    val subCopiedMsg = stringResource(R.string.sub_url_copied)
    val defaultConfigTitle = stringResource(R.string.config_viewer_title)

    LaunchedEffect(autoOpenAddSheet) {
        if (autoOpenAddSheet) {
            showAddSheet = true
            onAutoOpenAddSheetConsumed()
        }
    }

    if (showAddSheet || editingProfile != null) {
        val editing = editingProfile
        AddEditProfileSheet(
            editingProfile = editing,
            busy = profilesState.addingBusy,
            onDismiss = {
                if (!profilesState.addingBusy) {
                    showAddSheet = false
                    editingProfile = null
                }
            },
            onConfirmAdd = { name, url, activateNow ->
                onAddProfile(name, url, activateNow) {
                    showAddSheet = false
                }
            },
            onConfirmEdit = { id, name, url ->
                onEditProfile(id, name, url) {
                    editingProfile = null
                }
            }
        )
    }

    actionSheetProfile?.let { selected ->
        val live = profilesState.profiles.find { it.id == selected.id } ?: selected
        val idx = profilesState.profiles.indexOfFirst { it.id == live.id }
        val isActive = profilesState.activeProfileId == live.id
        ProfileActionsSheet(
            profile = live,
            isActive = isActive,
            canMoveUp = idx > 0,
            canMoveDown = idx >= 0 && idx < profilesState.profiles.lastIndex,
            onActivate = {
                actionSheetProfile = null
                onActivateProfile(live.id)
            },
            onRefresh = {
                actionSheetProfile = null
                onRefreshProfile(live.id)
            },
            onEdit = {
                actionSheetProfile = null
                editingProfile = live
            },
            onViewYaml = {
                actionSheetProfile = null
                viewingConfigTitle = live.name.ifBlank { defaultConfigTitle }
                viewingProfileId = live.id
                onLoadProfileConfig(live.id)
                showConfigViewer = true
            },
            onCopyUrl = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("subscription", live.url))
                onShowMessage(subCopiedMsg)
                actionSheetProfile = null
            },
            onOpenWebPage = {
                actionSheetProfile = null
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(live.webPageUrl)))
                }
            },
            onMoveUp = {
                onMoveProfile(live.id, true)
                actionSheetProfile = null
            },
            onMoveDown = {
                onMoveProfile(live.id, false)
                actionSheetProfile = null
            },
            onDelete = {
                actionSheetProfile = null
                deletingProfile = live
            },
            onDismiss = { actionSheetProfile = null }
        )
    }

    deletingProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProfile = null },
            title = { Text(stringResource(R.string.profile_delete_title)) },
            text = { Text(stringResource(R.string.profile_delete_confirm, target.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        deletingProfile = null
                        onDeleteProfile(target.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deletingProfile = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showConfigViewer) {
        RawConfigDialog(
            title = viewingConfigTitle.ifBlank { defaultConfigTitle },
            content = if (state.rawConfigLoading) stringResource(R.string.config_loading) else state.rawConfig,
            onRefresh = {
                val pid = viewingProfileId
                if (pid != null) onLoadProfileConfig(pid) else onLoadRawConfig()
            },
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("config.yaml", state.rawConfig))
                onShowMessage(configCopiedMsg)
            },
            onDismiss = { showConfigViewer = false }
        )
    }

    val refreshSpin = rememberInfiniteTransition(label = "refreshAllSpin")
    val refreshAngle by refreshSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refreshAllAngle"
    )

    PullToRefreshBox(
        isRefreshing = profilesState.refreshingAll,
        onRefresh = onRefreshAllProfiles,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Flagship Header: Title + Profile Count Pill + Sync All + Prominent Add Pill
            item(key = "__header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.title_profiles),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (profilesState.profiles.isNotEmpty()) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = "${profilesState.profiles.size}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (profilesState.profiles.any { !it.isLocal && it.url.isNotBlank() }) {
                            Surface(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .tactileClickable(
                                        enabled = !profilesState.refreshingAll && state.hasRoot,
                                        pressedScale = 0.92f
                                    ) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRefreshAllProfiles()
                                    },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = stringResource(R.string.profile_refresh_all),
                                        tint = if (profilesState.refreshingAll) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer {
                                                rotationZ = if (profilesState.refreshingAll) refreshAngle else 0f
                                            }
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .tactileClickable(
                                    enabled = state.hasRoot,
                                    pressedScale = 0.95f
                                ) { showAddSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.action_add),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Shimmer Loading Skeleton or Empty Hero or Multi-Subscription Cards
            if (profilesState.loading && profilesState.profiles.isEmpty()) {
                item(key = "__skeleton") {
                    ProfileLoadingSkeleton()
                }
            } else if (profilesState.profiles.isEmpty()) {
                item(key = "__empty") {
                    ProfilesEmptyHero(
                        enabled = state.hasRoot,
                        onAdd = { showAddSheet = true }
                    )
                }
            } else {
                itemsIndexed(
                    items = profilesState.profiles,
                    key = { _, profile -> profile.id }
                ) { _, profile ->
                    val isActive = profilesState.activeProfileId == profile.id
                    val isUpdating = profile.id in profilesState.updatingIds
                    val isActivating = profilesState.activatingId == profile.id

                    SubscriptionProfileCard(
                        profile = profile,
                        isActive = isActive,
                        isUpdating = isUpdating,
                        isActivating = isActivating,
                        showUpdatedTime = showUpdatedInsteadOfExpire,
                        onToggleDateDisplay = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showUpdatedInsteadOfExpire = !showUpdatedInsteadOfExpire
                        },
                        onSelect = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onActivateProfile(profile.id)
                        },
                        onRefresh = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRefreshProfile(profile.id)
                        },
                        onMore = { actionSheetProfile = profile },
                        modifier = Modifier.animateItem(placementSpec = AppMotion.defaultSpatial())
                    )
                }
            }

            // Streamlined Collapsible Automation Card (keeps subscription cards the hero!)
            item(key = "__automation") {
                val s = state.settings
                val chevronAngle by animateFloatAsState(
                    targetValue = if (automationExpanded) 180f else 0f,
                    animationSpec = AppMotion.fastSpatial(),
                    label = "autoChevron"
                )
                TonalCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .tactileClickable(pressedScale = 0.99f) {
                                automationExpanded = !automationExpanded
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.section_automation),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(
                                        if (s.runCrontab || s.updateSubscription) R.string.profile_auto_on_summary
                                        else R.string.profile_auto_off_summary
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { rotationZ = chevronAngle }
                        )
                    }

                    AnimatedVisibility(
                        visible = automationExpanded,
                        enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                        exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
                    ) {
                        Column {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_update_sub),
                                subtitle = stringResource(R.string.pref_update_sub_desc),
                                checked = s.updateSubscription,
                                onCheckedChange = { onSaveSettings(s.copy(updateSubscription = it), false) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_renew),
                                subtitle = stringResource(R.string.pref_renew_desc),
                                checked = s.renew,
                                onCheckedChange = { onSaveSettings(s.copy(renew = it), false) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_custom_rules),
                                subtitle = stringResource(R.string.pref_custom_rules_desc),
                                checked = s.customRulesSubs,
                                onCheckedChange = { onSaveSettings(s.copy(customRulesSubs = it), false) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            SettingToggleRow(
                                title = stringResource(R.string.pref_cron),
                                subtitle = stringResource(R.string.pref_cron_desc),
                                checked = s.runCrontab,
                                onCheckedChange = { onSaveSettings(s.copy(runCrontab = it), false) }
                            )
                        }
                    }
                }
            }

            // Assets & Active YAML Card
            item(key = "__assets") {
                TonalCard(cornerRadius = 26.dp) {
                    CardHeader(
                        title = stringResource(R.string.section_assets),
                        icon = Icons.Rounded.FolderOpen
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onUpdateGeoX,
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(stringResource(R.string.action_update_geox), maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onUpdateDashboard,
                            enabled = !state.busy && state.hasRoot,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Web, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(stringResource(R.string.action_update_ui), maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            viewingConfigTitle = defaultConfigTitle
                            viewingProfileId = null
                            onLoadRawConfig()
                            showConfigViewer = true
                        },
                        enabled = state.hasRoot,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_view_yaml))
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionProfileCard(
    profile: SubscriptionProfile,
    isActive: Boolean,
    isUpdating: Boolean,
    isActivating: Boolean,
    showUpdatedTime: Boolean,
    onToggleDateDisplay: () -> Unit,
    onSelect: () -> Unit,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = AppMotion.effects(240),
        label = "profileCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)
        } else {
            Color.Transparent
        },
        animationSpec = AppMotion.effects(240),
        label = "profileCardBorder"
    )
    val spinTransition = rememberInfiniteTransition(label = "profileRefreshSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "profileSpinDeg"
    )

    val (_, cleanName) = remember(profile.name) { splitLeadingEmoji(profile.name) }
    val usage = profile.usage
    val metaSubtitle = buildString {
        if (profile.isLocal) {
            append(stringResource(R.string.profile_type_local))
        } else {
            append(profile.hostLabel.ifBlank { stringResource(R.string.profile_type_remote) })
        }
        if (profile.nodeCount > 0) {
            append(" · ")
            append(stringResource(R.string.profile_node_count, profile.nodeCount))
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .tactileClickable(
                enabled = !isActivating,
                pressedScale = 0.98f,
                onClick = onSelect
            ),
        shape = RoundedCornerShape(26.dp),
        color = containerColor,
        border = if (borderColor.alpha > 0.01f) BorderStroke(1.2.dp, borderColor) else null
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Row: Badge + Name + Active Pill + Per-Card Spin Refresh + More Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GroupBadgeIcon(
                        groupName = profile.name.ifBlank { "S" },
                        size = 42.dp,
                        cornerRadius = 13.dp,
                        highlighted = isActive
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = cleanName.ifBlank { profile.name },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            AnimatedVisibility(
                                visible = isActive,
                                enter = scaleIn(AppMotion.expressiveBloom(), initialScale = 0.7f) + fadeIn(AppMotion.effects(160)),
                                exit = scaleOut(AppMotion.fastSpatial(), targetScale = 0.8f) + fadeOut(AppMotion.effects(120))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = stringResource(R.string.profile_active_badge),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = metaSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!profile.isLocal && profile.url.isNotBlank()) {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isUpdating && !isActivating,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = if (isUpdating) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        rotationZ = if (isUpdating) spinAngle else 0f
                                    }
                            )
                        }
                    }

                    IconButton(
                        onClick = onMore,
                        enabled = !isActivating,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.profile_more_actions),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Traffic Quota Bar (FlClash + Mihomo Party signature!) or Clean Remote/Local Footer
                if (usage != null && usage.hasTraffic) {
                    val animatedProgress by animateFloatAsState(
                        targetValue = usage.progress,
                        animationSpec = AppMotion.effects(520),
                        label = "profileQuotaBar"
                    )
                    val barTint = when {
                        usage.progress >= 0.90f -> MaterialTheme.colorScheme.error
                        usage.progress >= 0.75f -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val pctText = "${(usage.progress * 100f).toInt()}%"

                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${formatBytes(usage.used)} / ${formatBytes(usage.total)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = pctText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = barTint
                                )
                            }

                            // Mihomo Party signature interactive toggle: tap to flip Expiry <-> Last Updated!
                            val (expiryLabel, expiryTone) = resolveExpireDisplay(usage.expireEpochSec)
                            val updatedLabel = formatRelativeUpdated(profile.updatedAtMs)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .tactileClickable(pressedScale = 0.94f, onClick = onToggleDateDisplay),
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                            ) {
                                AnimatedContent(
                                    targetState = showUpdatedTime,
                                    transitionSpec = { AppMotion.sharedAxisY(forward = targetState, durationMillis = 190) },
                                    label = "profileDateFlip"
                                ) { showUpd ->
                                    Text(
                                        text = if (showUpd) updatedLabel else expiryLabel,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (showUpd) MaterialTheme.colorScheme.onSurfaceVariant else expiryTone,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Smooth Animated Rounded Quota Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(barTint)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = stringResource(
                                        if (profile.isLocal) R.string.profile_type_local else R.string.profile_type_remote
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (usage != null && usage.expireEpochSec > 0L) {
                                val (expText, expColor) = resolveExpireDisplay(usage.expireEpochSec)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = expColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = expText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = expColor
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (profile.updatedAtMs > 0L) formatRelativeUpdated(profile.updatedAtMs)
                            else stringResource(R.string.profile_not_synced),
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Clash Verge Rev-inspired Switching Overlay when activating this profile
            androidx.compose.animation.AnimatedVisibility(
                visible = isActivating,
                enter = fadeIn(AppMotion.effects(160)),
                exit = fadeOut(AppMotion.effects(160)),
                modifier = Modifier.matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.profile_switching),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilesEmptyHero(
    enabled: Boolean,
    onAdd: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            BloomCardBackdrop(
                running = false,
                transitioning = false,
                anchorEndFraction = 0.5f,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RssFeed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.profile_empty_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.profile_empty_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onAdd,
                    enabled = enabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.sub_add_title))
                }
            }
        }
    }
}

@Composable
private fun ProfileLoadingSkeleton() {
    val brush = rememberShimmerBrush()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(brush)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(136.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(brush)
                            )
                            Box(
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(brush)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(brush)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditProfileSheet(
    editingProfile: SubscriptionProfile?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirmAdd: (name: String, url: String, activateNow: Boolean) -> Unit,
    onConfirmEdit: (id: String, name: String, url: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val isEditing = editingProfile != null

    var nameInput by remember(editingProfile?.id) { mutableStateOf(editingProfile?.name.orEmpty()) }
    var urlInput by remember(editingProfile?.id) { mutableStateOf(editingProfile?.url.orEmpty()) }
    var activateNow by remember { mutableStateOf(true) }
    var clipboardUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isEditing) {
        if (!isEditing) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty().trim()
            if (clip.startsWith("http://", ignoreCase = true) || clip.startsWith("https://", ignoreCase = true)) {
                clipboardUrl = clip
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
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
                title = stringResource(if (isEditing) R.string.profile_edit_title else R.string.sub_add_title),
                icon = if (isEditing) Icons.Rounded.Edit else Icons.Rounded.CloudDownload
            )

            // Smart Clipboard Auto-Detect Pill when adding
            AnimatedVisibility(
                visible = !isEditing && !clipboardUrl.isNullOrBlank() && urlInput.isBlank(),
                enter = expandVertically(AppMotion.fastSpatial()) + fadeIn(AppMotion.effects()),
                exit = shrinkVertically(AppMotion.fastSpatial()) + fadeOut(AppMotion.effects(120))
            ) {
                val clip = clipboardUrl.orEmpty()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .tactileClickable(pressedScale = 0.98f) {
                            urlInput = clip
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.profile_clip_detected),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = clip,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text(stringResource(R.string.profile_name_label)) },
                placeholder = { Text(stringResource(R.string.profile_name_hint)) },
                singleLine = true,
                enabled = !busy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (editingProfile?.isLocal != true) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(stringResource(R.string.sub_url_label)) },
                    placeholder = { Text("https://example.com/sub") },
                    singleLine = false,
                    maxLines = 4,
                    enabled = !busy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty().trim()
                                if (clip.isNotEmpty()) urlInput = clip
                            },
                            enabled = !busy
                        ) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = stringResource(R.string.action_paste))
                        }
                    }
                )
            }

            if (!isEditing) {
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
                                text = stringResource(R.string.profile_activate_now),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.profile_activate_now_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = activateNow,
                            onCheckedChange = { activateNow = it },
                            enabled = !busy
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (editingProfile != null) {
                        onConfirmEdit(editingProfile.id, nameInput, urlInput)
                    } else {
                        onConfirmAdd(nameInput, urlInput, activateNow)
                    }
                },
                enabled = !busy && (editingProfile?.isLocal == true || urlInput.isNotBlank()),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.profile_fetching))
                } else {
                    Icon(
                        imageVector = if (isEditing) Icons.Rounded.CheckCircle else Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(
                            if (isEditing) R.string.action_save else R.string.profile_add_fetch_btn
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileActionsSheet(
    profile: SubscriptionProfile,
    isActive: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onActivate: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onViewYaml: () -> Unit,
    onCopyUrl: () -> Unit,
    onOpenWebPage: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val (_, cleanName) = remember(profile.name) { splitLeadingEmoji(profile.name) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        SheetToastPortal()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GroupBadgeIcon(
                    groupName = profile.name.ifBlank { "S" },
                    size = 40.dp,
                    cornerRadius = 12.dp,
                    highlighted = isActive
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cleanName.ifBlank { profile.name },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (profile.isLocal) stringResource(R.string.profile_type_local)
                        else profile.hostLabel.ifBlank { profile.url },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!isActive) {
                ProfileSheetActionItem(
                    icon = Icons.Rounded.SwapHoriz,
                    label = stringResource(R.string.profile_action_use),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onActivate
                )
            }
            if (!profile.isLocal && profile.url.isNotBlank()) {
                ProfileSheetActionItem(
                    icon = Icons.Rounded.Refresh,
                    label = stringResource(R.string.profile_action_refresh),
                    onClick = onRefresh
                )
            }
            ProfileSheetActionItem(
                icon = Icons.Rounded.Edit,
                label = stringResource(R.string.profile_action_edit),
                onClick = onEdit
            )
            ProfileSheetActionItem(
                icon = Icons.Rounded.Code,
                label = stringResource(R.string.profile_action_view_yaml),
                onClick = onViewYaml
            )
            if (!profile.isLocal && profile.url.isNotBlank()) {
                ProfileSheetActionItem(
                    icon = Icons.Rounded.ContentCopy,
                    label = stringResource(R.string.profile_action_copy_url),
                    onClick = onCopyUrl
                )
            }
            if (profile.webPageUrl.startsWith("http://", ignoreCase = true) ||
                profile.webPageUrl.startsWith("https://", ignoreCase = true)
            ) {
                ProfileSheetActionItem(
                    icon = Icons.Rounded.OpenInBrowser,
                    label = stringResource(R.string.profile_action_home),
                    onClick = onOpenWebPage
                )
            }
            if (canMoveUp) {
                ProfileSheetActionItem(
                    icon = Icons.Rounded.ArrowUpward,
                    label = stringResource(R.string.profile_action_move_up),
                    onClick = onMoveUp
                )
            }
            if (canMoveDown) {
                ProfileSheetActionItem(
                    icon = Icons.Rounded.ArrowDownward,
                    label = stringResource(R.string.profile_action_move_down),
                    onClick = onMoveDown
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )
            ProfileSheetActionItem(
                icon = Icons.Rounded.DeleteOutline,
                label = stringResource(R.string.profile_action_delete),
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun ProfileSheetActionItem(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .tactileClickable(pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = tint
        )
    }
}

@Composable
private fun resolveExpireDisplay(expireEpochSec: Long): Pair<String, Color> {
    if (expireEpochSec <= 0L) {
        return stringResource(R.string.profile_never_expire) to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val nowSec = System.currentTimeMillis() / 1000L
    val remainSec = expireEpochSec - nowSec
    if (remainSec <= 0L) {
        return stringResource(R.string.profile_expired) to MaterialTheme.colorScheme.error
    }
    val days = (remainSec / 86400L).toInt()
    val dateStr = remember(expireEpochSec) {
        runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(expireEpochSec * 1000L))
        }.getOrDefault("")
    }
    return when {
        days <= 7 -> stringResource(R.string.profile_expire_days, days.coerceAtLeast(1)) to MaterialTheme.colorScheme.tertiary
        days <= 30 -> stringResource(R.string.profile_expire_days, days) to MaterialTheme.colorScheme.primary
        else -> dateStr.ifBlank { stringResource(R.string.profile_expire_days, days) } to MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
private fun formatRelativeUpdated(updatedAtMs: Long): String {
    if (updatedAtMs <= 0L) return stringResource(R.string.profile_not_synced)
    val diffSec = ((System.currentTimeMillis() - updatedAtMs) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> stringResource(R.string.profile_updated_just_now)
        diffSec < 3600L -> stringResource(R.string.profile_updated_mins, (diffSec / 60L).toInt())
        diffSec < 86400L -> stringResource(R.string.profile_updated_hours, (diffSec / 3600L).toInt())
        else -> stringResource(R.string.profile_updated_days, (diffSec / 86400L).toInt())
    }
}

@Composable
internal fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .tactileClickable(pressedScale = 0.99f) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(1.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            }
        )
    }
}

@Composable
private fun RawConfigDialog(
    title: String,
    content: String,
    onRefresh: () -> Unit,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row {
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.action_copy))
                        }
                        TextButton(onClick = onRefresh) { Text(stringResource(R.string.action_refresh)) }
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AppColors.TerminalBg
                ) {
                    Text(
                        text = content,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        color = AppColors.TerminalText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}
