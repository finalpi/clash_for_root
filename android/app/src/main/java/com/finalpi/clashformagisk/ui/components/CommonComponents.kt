package com.finalpi.clashformagisk.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.ui.theme.AppColors
import java.util.Locale
import kotlin.math.max

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun CardHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Box(
                        modifier = Modifier.size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun StatusPulseDot(
    running: Boolean,
    modifier: Modifier = Modifier
) {
    val activeColor = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val infiniteTransition = rememberInfiniteTransition(label = "statusPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center
    ) {
        if (running) {
            Box(
                modifier = Modifier
                    .size((13f * pulseScale).dp)
                    .clip(CircleShape)
                    .background(activeColor.copy(alpha = 0.24f))
            )
        }
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(activeColor)
        )
    }
}

@Composable
fun LatencyPill(
    delayMs: Int?,
    timedOut: Boolean = false,
    loading: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (text, tint) = when {
        loading -> stringResource(R.string.latency_testing) to MaterialTheme.colorScheme.onSurfaceVariant
        timedOut -> stringResource(R.string.latency_timeout) to MaterialTheme.colorScheme.error
        delayMs == null || delayMs <= 0 -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
        delayMs < 250 -> "$delayMs ms" to MaterialTheme.colorScheme.primary
        delayMs < 650 -> "$delayMs ms" to MaterialTheme.colorScheme.tertiary
        else -> "$delayMs ms" to MaterialTheme.colorScheme.error
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = tint
        )
    }
}

@Composable
fun SpeedSparklineChart(
    downHistory: List<Long>,
    upHistory: List<Long>,
    modifier: Modifier = Modifier
) {
    val downColor = MaterialTheme.colorScheme.primary
    val upColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
    ) {
        val width = size.width
        val height = size.height
        val padTop = 8f
        val padBottom = 6f
        val usableHeight = (height - padTop - padBottom).coerceAtLeast(1f)

        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        listOf(0.25f, 0.55f, 0.85f).forEach { fraction ->
            val y = padTop + usableHeight * fraction
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f,
                pathEffect = dash
            )
        }

        val maxVal = max(
            1024L,
            max(downHistory.maxOrNull() ?: 0L, upHistory.maxOrNull() ?: 0L)
        ).toFloat() * 1.15f

        fun buildSmoothPath(values: List<Long>): Path {
            val path = Path()
            if (values.isEmpty()) return path
            if (values.size == 1) {
                val y = padTop + usableHeight - (values[0] / maxVal) * usableHeight
                path.moveTo(0f, y)
                path.lineTo(width, y)
                return path
            }
            val stepX = width / (values.size - 1).coerceAtLeast(1)
            val points = values.mapIndexed { idx, value ->
                Offset(
                    x = idx * stepX,
                    y = padTop + usableHeight - (value / maxVal) * usableHeight
                )
            }
            path.moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val cx = (p0.x + p1.x) / 2f
                path.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
            return path
        }

        if (downHistory.isNotEmpty()) {
            val linePath = buildSmoothPath(downHistory)
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(downColor.copy(alpha = 0.26f), Color.Transparent),
                    startY = 0f,
                    endY = height
                )
            )
            drawPath(
                path = linePath,
                color = downColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        if (upHistory.isNotEmpty()) {
            val upPath = buildSmoothPath(upHistory)
            drawPath(
                path = upPath,
                color = upColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveOperationBottomSheet(
    title: String,
    output: String,
    running: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    LaunchedEffect(output) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    ModalBottomSheet(
        onDismissRequest = { if (!running) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (running) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 380.dp),
                shape = RoundedCornerShape(16.dp),
                color = AppColors.DarkBg,
                border = BorderStroke(1.dp, AppColors.DarkOutline)
            ) {
                Text(
                    text = output.ifBlank { stringResource(R.string.op_connecting) },
                    modifier = Modifier
                        .verticalScroll(scrollState)
                        .padding(14.dp),
                    color = Color(0xFFD0E3DC),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                enabled = !running,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(if (running) R.string.action_running else R.string.action_done_close))
            }
        }
    }
}

fun formatBytesPerSec(bytes: Long): String {
    val v = bytes.coerceAtLeast(0L).toDouble()
    return when {
        v < 1024 -> String.format(Locale.US, "%.0f B/s", v)
        v < 1024 * 1024 -> String.format(Locale.US, "%.1f KB/s", v / 1024)
        v < 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f MB/s", v / (1024 * 1024))
        else -> String.format(Locale.US, "%.2f GB/s", v / (1024 * 1024 * 1024))
    }
}

fun formatBytes(bytes: Long): String {
    val v = bytes.coerceAtLeast(0L).toDouble()
    return when {
        v < 1024 -> String.format(Locale.US, "%.0f B", v)
        v < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", v / 1024)
        v < 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f MB", v / (1024 * 1024))
        else -> String.format(Locale.US, "%.2f GB", v / (1024 * 1024 * 1024))
    }
}
