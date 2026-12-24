package com.finalpi.clashformagisk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ModuleSettings
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.BentoCard
import com.finalpi.clashformagisk.ui.components.CardHeader
import com.finalpi.clashformagisk.ui.theme.AppColors

@Composable
fun ProfilesScreen(
    state: MainUiState,
    onSaveSubscriptions: (List<String>) -> Unit,
    onSaveSettings: (ModuleSettings, Boolean) -> Unit,
    onUpdateSubscription: () -> Unit,
    onUpdateGeoX: () -> Unit,
    onUpdateDashboard: () -> Unit,
    onLoadRawConfig: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val editableUrls = remember { mutableStateListOf<String>() }
    var showAddDialog by remember { mutableStateOf(false) }
    var newUrlInput by remember { mutableStateOf("") }
    var showConfigViewer by remember { mutableStateOf(false) }

    val invalidUrlMsg = stringResource(R.string.sub_url_invalid)
    val configCopiedMsg = stringResource(R.string.config_copied)

    LaunchedEffect(state.settings.subscriptionUrls) {
        editableUrls.clear()
        editableUrls.addAll(state.settings.subscriptionUrls)
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.sub_add_title)) },
            text = {
                OutlinedTextField(
                    value = newUrlInput,
                    onValueChange = { newUrlInput = it },
                    label = { Text(stringResource(R.string.sub_url_label)) },
                    placeholder = { Text("https://example.com/sub") },
                    singleLine = false,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty().trim()
                            if (clip.isNotEmpty()) newUrlInput = clip
                        }) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = stringResource(R.string.action_paste))
                        }
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newUrlInput.trim()
                    if (!trimmed.startsWith("http://", ignoreCase = true) &&
                        !trimmed.startsWith("https://", ignoreCase = true)
                    ) {
                        onShowMessage(invalidUrlMsg)
                        return@Button
                    }
                    editableUrls.add(trimmed)
                    newUrlInput = ""
                    showAddDialog = false
                    onSaveSubscriptions(editableUrls.toList())
                }) { Text(stringResource(R.string.sub_add_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showConfigViewer) {
        RawConfigDialog(
            content = if (state.rawConfigLoading) stringResource(R.string.config_loading) else state.rawConfig,
            onRefresh = onLoadRawConfig,
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("config.yaml", state.rawConfig))
                onShowMessage(configCopiedMsg)
            },
            onDismiss = { showConfigViewer = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.title_profiles),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Subscriptions Card
        item {
            BentoCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) {
                CardHeader(
                    title = stringResource(R.string.section_subscriptions),
                    icon = Icons.Rounded.RssFeed,
                    trailing = {
                        FilledTonalButton(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_add))
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                if (editableUrls.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = stringResource(R.string.sub_empty),
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        editableUrls.forEachIndexed { index, url ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Language,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.sub_item_title, index + 1),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = url,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = {
                                        editableUrls.removeAt(index)
                                        onSaveSubscriptions(editableUrls.toList())
                                    }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.sub_safe_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onUpdateSubscription,
                    enabled = !state.busy && state.hasRoot && editableUrls.size == 1,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(
                            if (editableUrls.size == 1) R.string.sub_update_btn else R.string.sub_need_single_url
                        )
                    )
                }
            }
        }

        // Automation Switches
        item {
            val s = state.settings
            BentoCard {
                CardHeader(
                    title = stringResource(R.string.section_automation),
                    icon = Icons.Rounded.AutoMode
                )
                Spacer(Modifier.height(6.dp))
                SettingToggleRow(
                    title = stringResource(R.string.pref_update_sub),
                    subtitle = stringResource(R.string.pref_update_sub_desc),
                    checked = s.updateSubscription,
                    onCheckedChange = { onSaveSettings(s.copy(updateSubscription = it), false) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_renew),
                    subtitle = stringResource(R.string.pref_renew_desc),
                    checked = s.renew,
                    onCheckedChange = { onSaveSettings(s.copy(renew = it), false) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_custom_rules),
                    subtitle = stringResource(R.string.pref_custom_rules_desc),
                    checked = s.customRulesSubs,
                    onCheckedChange = { onSaveSettings(s.copy(customRulesSubs = it), false) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingToggleRow(
                    title = stringResource(R.string.pref_cron),
                    subtitle = stringResource(R.string.pref_cron_desc),
                    checked = s.runCrontab,
                    onCheckedChange = { onSaveSettings(s.copy(runCrontab = it), false) }
                )
            }
        }

        // Assets & Raw YAML
        item {
            BentoCard {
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
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(R.string.action_update_geox), maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onUpdateDashboard,
                        enabled = !state.busy && state.hasRoot,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.Web, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(R.string.action_update_ui), maxLines = 1)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onLoadRawConfig()
                        showConfigViewer = true
                    },
                    enabled = state.hasRoot,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_view_yaml))
                }
            }
        }
    }
}

@Composable
internal fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(1.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RawConfigDialog(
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
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.config_viewer_title), style = MaterialTheme.typography.titleLarge)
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
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = AppColors.DarkBg,
                    border = BorderStroke(1.dp, AppColors.DarkOutline)
                ) {
                    Text(
                        text = content,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        color = Color(0xFFD6E6E0),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}
