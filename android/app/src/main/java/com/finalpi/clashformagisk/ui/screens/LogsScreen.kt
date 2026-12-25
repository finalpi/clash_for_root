package com.finalpi.clashformagisk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.LogSource
import com.finalpi.clashformagisk.ui.MainUiState
import com.finalpi.clashformagisk.ui.components.ConnectedOption
import com.finalpi.clashformagisk.ui.components.PredictiveBackContainer
import com.finalpi.clashformagisk.ui.components.ScrollAwareTopBarDivider
import com.finalpi.clashformagisk.ui.components.SlidingPillTabs
import com.finalpi.clashformagisk.ui.components.specularCardBorder
import com.finalpi.clashformagisk.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    state: MainUiState,
    onSelectSource: (LogSource) -> Unit,
    onRefresh: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val copiedMsg = stringResource(R.string.logs_copied)
    val currentLabel = stringResource(state.logSource.labelRes)

    LaunchedEffect(Unit) {
        onRefresh()
    }

    LaunchedEffect(state.logsText) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    PredictiveBackContainer(onBack = onBack) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.title_logs), style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText(currentLabel, state.logsText))
                            onShowMessage(copiedMsg)
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.action_copy))
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
                ScrollAwareTopBarDivider(visible = scrollState.value > 0)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            SlidingPillTabs(
                options = LogSource.entries.map { ConnectedOption(it, stringResource(it.labelRes)) },
                selected = state.logSource,
                onSelect = onSelectSource,
                height = 41.dp,
                cornerRadius = 15.dp
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                color = AppColors.TerminalBg,
                border = specularCardBorder()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(14.dp)
                ) {
                    Text(
                        text = if (state.logsLoading) stringResource(R.string.logs_loading)
                        else state.logsText.ifBlank { stringResource(R.string.logs_empty) },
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
}
