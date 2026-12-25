package com.finalpi.clashformagisk.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.PathEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalpi.clashformagisk.R
import com.finalpi.clashformagisk.data.ProxyGroup
import com.finalpi.clashformagisk.data.ProxyOverview
import com.finalpi.clashformagisk.data.ToastEvent
import com.finalpi.clashformagisk.data.ToastTone
import com.finalpi.clashformagisk.ui.theme.AppColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.BreakIterator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Material 3 Expressive + Seal Motion System:
 * - Emphasized two-segment cubic easing curve (official M3 standard).
 * - Spatial springs for geometry/bounds/position; critically damped effects for color/alpha.
 * - Staggered 35% Out / 65% In Shared-Axis X / Y / Z screen transitions (zero muddy crossfades).
 */
object AppMotion {
    private val emphasizedPath = Path().apply {
        moveTo(0f, 0f)
        cubicTo(0.05f, 0f, 0.133333f, 0.06f, 0.166666f, 0.4f)
        cubicTo(0.208333f, 0.82f, 0.25f, 1f, 1f, 1f)
    }

    val emphasized: Easing = PathEasing(emphasizedPath)
    val emphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val bloomCurve: Easing = CubicBezierEasing(0.3f, 1.25f, 0.5f, 1f)

    fun <T> fastSpatial(): SpringSpec<T> = spring(dampingRatio = 0.78f, stiffness = 720f)
    fun <T> defaultSpatial(): SpringSpec<T> = spring(dampingRatio = 0.84f, stiffness = 420f)
    fun <T> expressiveBloom(): SpringSpec<T> = spring(dampingRatio = 0.68f, stiffness = 320f)
    fun <T> effects(durationMs: Int = 200): TweenSpec<T> = tween(durationMs, easing = emphasizedDecelerate)

    /**
     * Material 3 Shared Axis X (inspired by JunkFood02/Seal MaterialSharedAxis.kt).
     * Outgoing fades in first 35%, incoming fades in remaining 65% for crisp spatial continuity.
     */
    fun sharedAxisX(
        forward: Boolean,
        slideFraction: Float = 0.08f,
        durationMillis: Int = 280
    ): ContentTransform {
        val outDur = (durationMillis * 0.35f).toInt()
        val inDur = durationMillis - outDur
        val sign = if (forward) 1 else -1
        return (
            slideInHorizontally(
                animationSpec = tween(durationMillis, easing = emphasized),
                initialOffsetX = { (it * slideFraction * sign).toInt() }
            ) + fadeIn(
                animationSpec = tween(inDur, delayMillis = outDur, easing = LinearOutSlowInEasing)
            )
            ) togetherWith (
            slideOutHorizontally(
                animationSpec = tween(durationMillis, easing = emphasized),
                targetOffsetX = { -(it * slideFraction * sign).toInt() }
            ) + fadeOut(
                animationSpec = tween(outDur, easing = FastOutLinearInEasing)
            )
            )
    }

    /**
     * Material 3 Shared Axis Y (ideal for state transitions like Stopped -> Starting -> Live).
     */
    fun sharedAxisY(
        forward: Boolean = true,
        durationMillis: Int = 280
    ): ContentTransform {
        val outDur = (durationMillis * 0.35f).toInt()
        val inDur = durationMillis - outDur
        val sign = if (forward) 1 else -1
        return (
            slideInVertically(
                animationSpec = tween(durationMillis, easing = emphasized),
                initialOffsetY = { (it * 0.06f * sign).toInt() }
            ) + fadeIn(
                animationSpec = tween(inDur, delayMillis = outDur, easing = LinearOutSlowInEasing)
            )
            ) togetherWith (
            slideOutVertically(
                animationSpec = tween(durationMillis, easing = emphasized),
                targetOffsetY = { -(it * 0.06f * sign).toInt() }
            ) + fadeOut(
                animationSpec = tween(outDur, easing = FastOutLinearInEasing)
            )
            )
    }

    /**
     * Material 3 Shared Axis Z (depth zoom + staggered fade).
     */
    fun sharedAxisZ(
        forward: Boolean = true,
        durationMillis: Int = 300
    ): ContentTransform {
        val outDur = (durationMillis * 0.35f).toInt()
        val inDur = durationMillis - outDur
        return (
            scaleIn(
                animationSpec = tween(durationMillis, easing = emphasized),
                initialScale = if (forward) 0.93f else 1.05f
            ) + fadeIn(
                animationSpec = tween(inDur, delayMillis = outDur, easing = LinearOutSlowInEasing)
            )
            ) togetherWith (
            scaleOut(
                animationSpec = tween(durationMillis, easing = emphasized),
                targetScale = if (forward) 1.04f else 0.94f
            ) + fadeOut(
                animationSpec = tween(outDur, easing = FastOutLinearInEasing)
            )
            )
    }
}

/**
 * Builds a Material 3 Expressive scalloped cookie / star polygon smoothly morphed from a circle.
 * morphProgress = 0 -> perfect circle; morphProgress = 1 -> plush scalloped cookie with [lobes] lobes.
 */
fun buildScallopedCookiePath(
    center: Offset,
    baseRadius: Float,
    lobes: Int,
    amplitude: Float,
    morphProgress: Float,
    segments: Int = 120
): Path {
    val path = Path()
    val amp = amplitude * morphProgress.coerceIn(0f, 1.3f)
    for (i in 0..segments) {
        val theta = (2.0 * PI * i / segments)
        val r = baseRadius * (1.0 + amp * cos(lobes * theta))
        val x = center.x + (r * cos(theta)).toFloat()
        val y = center.y + (r * sin(theta)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Android 13–16 Native 1:1 Predictive Back Container:
 * Physically scales, rounds corners, and gently shifts the sub-screen along the swipe edge in
 * lockstep with the user's thumb, springing back smoothly if cancelled or exiting cleanly on commit.
 */
@Composable
fun PredictiveBackContainer(
    enabled: Boolean = true,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val backProgress = remember { Animatable(0f) }
    var swipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    PredictiveBackHandler(enabled = enabled) { progressFlow ->
        try {
            progressFlow.collect { event ->
                swipeEdge = event.swipeEdge
                backProgress.snapTo(event.progress.coerceIn(0f, 1f))
            }
            onBack()
        } catch (_: CancellationException) {
            backProgress.animateTo(0f, animationSpec = AppMotion.expressiveBloom())
        }
    }

    val p = backProgress.value
    val maxShiftPx = with(LocalDensity.current) { 26.dp.toPx() }
    val cornerDp = (28f * p).dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.24f * p))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 1f - 0.10f * p
                    scaleX = s
                    scaleY = s
                    translationX = (if (swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f) * maxShiftPx * p
                    shape = RoundedCornerShape(cornerDp)
                    clip = p > 0.004f
                }
        ) {
            content()
        }
    }
}

private val NumericRollEasing: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Apple iOS `numericText()`-grade Rolling Odometer Text:
 * - Uses `PlatformTextStyle(includeFontPadding = false)` + `LineHeightStyle.Trim.Both` + phantom
 *   `FirstBaseline` anchor boxes so digits and suffixes (`MB/s`, `KB/s`, `连接`) lock onto the
 *   EXACT same optical baseline pixel-for-pixel across mixed Latin/CJK fonts and sizes.
 * - Evaluates whole numeric delta (so `9.8 -> 10.2` rolls coherently upward instead of backwards).
 * - Smooth critically-damped exponential deceleration (zero spring bounce jitter) with gentle
 *   optical scale (`0.84f <-> 1.0f`) and soft top/bottom feathered edge fade (`Offscreen` `DstIn`).
 */
/**
 * Returns true only while the host Activity is actively RESUMED on screen so infinite animations
 * never keep ticking during Android "Top Sleeping" / AOD / backgrounded states.
 */
@Composable
private fun rememberIsResumed(): Boolean {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    return lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
}

/**
 * Custom layout that measures a static [anchor] (e.g. transparent "8" or unit text) alongside
 * animated [content], sizes to their union, and EXPLICITLY publishes ONLY [anchor]'s immutable
 * [FirstBaseline] to the parent Row.
 *
 * Unlike `Box`, which does not propagate `FirstBaseline` (causing bare separator characters such as
 * `'h'`, `':'`, or `'.'` to float an entire line above digit boxes when mixed with `alignByBaseline`),
 * this guarantees exact pixel-locked baseline alignment across digits, separators, and suffixes.
 */
@Composable
private fun BaselineAnchoredSlot(
    anchor: @Composable () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center
) {
    Layout(
        content = {
            anchor()
            content()
        },
        modifier = modifier
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val anchorPlaceable = measurables[0].measure(loose)
        val contentPlaceable = measurables[1].measure(loose)
        val width = maxOf(anchorPlaceable.width, contentPlaceable.width)
        val height = maxOf(anchorPlaceable.height, contentPlaceable.height)
        val anchorOffset = contentAlignment.align(
            IntSize(anchorPlaceable.width, anchorPlaceable.height),
            IntSize(width, height),
            layoutDirection
        )
        val contentOffset = contentAlignment.align(
            IntSize(contentPlaceable.width, contentPlaceable.height),
            IntSize(width, height),
            layoutDirection
        )
        val anchorBaseline = anchorPlaceable[FirstBaseline]
        val lines: Map<AlignmentLine, Int> = if (anchorBaseline != AlignmentLine.Unspecified) {
            mapOf(FirstBaseline to anchorOffset.y + anchorBaseline)
        } else {
            emptyMap()
        }
        layout(width, height, alignmentLines = lines) {
            contentPlaceable.placeRelative(contentOffset.x, contentOffset.y)
        }
    }
}

@Composable
fun RollingNumberText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    suffix: String = "",
    suffixStyle: TextStyle = style,
    suffixColor: Color = color,
    numericValueHint: Double? = null
) {
    val cleanNumStyle = remember(style) {
        style.copy(
            fontFeatureSettings = "tnum",
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            )
        )
    }
    val cleanSufStyle = remember(suffixStyle) {
        suffixStyle.copy(
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            )
        )
    }

    val currentNumeric = remember(text, numericValueHint) {
        numericValueHint ?: text.filter { it.isDigit() || it == '.' }.toDoubleOrNull()
    }
    var prevNumeric by remember { mutableStateOf(currentNumeric) }
    val rollingUp = remember(currentNumeric, text) {
        val cur = currentNumeric
        val prev = prevNumeric
        if (cur != null && prev != null) cur >= prev else true
    }
    LaunchedEffect(currentNumeric) {
        prevNumeric = currentNumeric
    }

    val featherMask = remember {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.14f to Color.Black,
            0.86f to Color.Black,
            1.00f to Color.Transparent
        )
    }

    Row(
        modifier = modifier.animateContentSize(
            animationSpec = tween(durationMillis = 260, easing = NumericRollEasing)
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val len = text.length
        for (i in 0 until len) {
            val ch = text[i]
            val slotFromEnd = len - 1 - i
            if (ch.isDigit()) {
                androidx.compose.runtime.key("digit_$slotFromEnd") {
                    BaselineAnchoredSlot(
                        modifier = Modifier.alignByBaseline(),
                        contentAlignment = Alignment.Center,
                        anchor = {
                            Text(
                                text = "8",
                                style = cleanNumStyle,
                                color = Color.Transparent,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        content = {
                            Box(
                                modifier = Modifier
                                    .clipToBounds()
                                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(brush = featherMask, blendMode = BlendMode.DstIn)
                                    }
                                    .padding(vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = ch,
                                    transitionSpec = {
                                        val dir = if (rollingUp) 1 else -1
                                        (slideInVertically(
                                            animationSpec = tween(360, easing = NumericRollEasing)
                                        ) { (it * 0.64f * dir).roundToInt() } +
                                            fadeIn(tween(260, easing = NumericRollEasing)) +
                                            scaleIn(tween(360, easing = NumericRollEasing), initialScale = 0.84f)) togetherWith
                                            (slideOutVertically(
                                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                                            ) { (-it * 0.64f * dir).roundToInt() } +
                                                fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                                                scaleOut(tween(280, easing = FastOutSlowInEasing), targetScale = 0.84f)) using
                                            SizeTransform(clip = false)
                                    },
                                    label = "appleNumericDigit"
                                ) { digit ->
                                    Text(
                                        text = digit.toString(),
                                        style = cleanNumStyle,
                                        color = color,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    )
                }
            } else {
                androidx.compose.runtime.key("sep_$slotFromEnd") {
                    Text(
                        text = ch.toString(),
                        style = cleanNumStyle,
                        color = color,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
        }
        if (suffix.isNotEmpty()) {
            BaselineAnchoredSlot(
                modifier = Modifier.alignByBaseline(),
                contentAlignment = Alignment.CenterStart,
                anchor = {
                    Text(
                        text = suffix,
                        style = cleanSufStyle,
                        color = Color.Transparent,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                content = {
                    AnimatedContent(
                        targetState = suffix,
                        transitionSpec = {
                            fadeIn(tween(220, easing = NumericRollEasing)) togetherWith
                                fadeOut(tween(140, easing = FastOutLinearInEasing))
                        },
                        label = "appleNumericSuffix"
                    ) { unit ->
                        Text(
                            text = unit,
                            style = cleanSufStyle,
                            color = suffixColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            )
        }
    }
}

/**
 * Scroll-reactive top app bar separator: invisible while at scroll=0, fades in gracefully
 * as soon as list content scrolls beneath the header.
 */
@Composable
fun ScrollAwareTopBarDivider(visible: Boolean) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 0.72f else 0f,
        animationSpec = AppMotion.effects(200),
        label = "topBarDividerAlpha"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(0.75.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha))
    )
}

val AppSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

@Composable
fun AppSheetDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .width(38.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f))
    )
}

/**
 * Precision top-lit specular rim border:
 * - Obsidian Dark: ultra-subtle vertical highlight (white 9.5% -> 2%) for frosted OLED depth.
 * - Porcelain Light: crisp architectural hairline outline.
 * - Optional [accent]: softly tinted specular rim for active / hero cards.
 */
@Composable
fun specularCardBorder(
    accent: Color? = null,
    width: Dp = 0.75.dp
): BorderStroke {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val brush = when {
        accent != null -> Brush.verticalGradient(
            colors = listOf(
                accent.copy(alpha = if (isDark) 0.44f else 0.34f),
                accent.copy(alpha = if (isDark) 0.14f else 0.12f)
            )
        )
        isDark -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.095f),
                Color.White.copy(alpha = 0.02f)
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f)
            )
        )
    }
    return BorderStroke(width, brush)
}

/**
 * FlClash-inspired Dual-Orb Bloom Glow Backdrop:
 * A luminous 6-lobed scalloped primary aurora paired with a softly counter-orbiting secondary orb.
 * Pauses infinite rotation completely when idle so stopped state consumes zero GPU frames.
 */
@Composable
fun BloomCardBackdrop(
    running: Boolean,
    transitioning: Boolean,
    anchorEndFraction: Float = 0.84f,
    modifier: Modifier = Modifier
) {
    val active = running || transitioning
    val isResumed = rememberIsResumed()
    val openProgress by animateFloatAsState(
        targetValue = if (running) 1f else if (transitioning) 0.68f else 0f,
        animationSpec = tween(durationMillis = 680, easing = AppMotion.emphasizedDecelerate),
        label = "bloomBackdropOpen"
    )
    // Draw-phase-only spin gated on RESUMED: keeps lush aurora drift with zero recomposition & zero screen-off drain
    val ambientSpinState = if (active && isResumed) {
        val infiniteTransition = rememberInfiniteTransition(label = "bloomBackdropSpin")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (transitioning) 6000 else 28000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bloomSpinDeg"
        )
    } else null
    val tintColor by animateColorAsState(
        targetValue = when {
            transitioning -> MaterialTheme.colorScheme.tertiary
            running -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = AppMotion.effects(360),
        label = "bloomBackdropTint"
    )
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val anchorX = size.width * anchorEndFraction
                val anchorY = size.height * 0.44f
                val minDim = minOf(size.width, size.height)
                val restRadius = minDim * 0.28f
                val openRadius = max(size.width * 0.56f, minDim * 0.85f)
                val radius = restRadius + (openRadius - restRadius) * openProgress
                val centerAlpha = if (active) 0.22f else 0.08f
                val edgeAlpha = if (active) 0.03f else 0.01f
                val center = Offset(anchorX - size.width * 0.04f * openProgress, anchorY)
                val shapePath = buildScallopedCookiePath(
                    center = center,
                    baseRadius = radius,
                    lobes = 6,
                    amplitude = 0.11f,
                    morphProgress = openProgress
                )
                val primaryBrush = Brush.radialGradient(
                    colors = listOf(
                        tintColor.copy(alpha = centerAlpha),
                        secondaryColor.copy(alpha = centerAlpha * 0.46f),
                        tintColor.copy(alpha = edgeAlpha)
                    ),
                    center = center,
                    radius = radius * 1.18f
                )
                val secRadius = minDim * 0.56f * openProgress
                val secColors = listOf(
                    secondaryColor.copy(alpha = 0.13f * openProgress),
                    Color.Transparent
                )

                onDrawBehind {
                    val ambientSpin = ambientSpinState?.value ?: if (running) 18f else -28f
                    rotate(degrees = ambientSpin, pivot = center) {
                        drawPath(path = shapePath, brush = primaryBrush)
                    }
                    if (openProgress > 0.04f) {
                        val orbitRad = (-ambientSpin * 0.65f) * (PI / 180.0)
                        val secCenter = Offset(
                            x = size.width * 0.22f + (minDim * 0.12f * cos(orbitRad)).toFloat(),
                            y = size.height * 0.28f + (minDim * 0.08f * sin(orbitRad)).toFloat()
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = secColors,
                                center = secCenter,
                                radius = secRadius
                            ),
                            radius = secRadius,
                            center = secCenter
                        )
                    }
                }
            }
    )
}

/**
 * FlClash-inspired Material 3 Expressive Bloom Power Button:
 * - Stopped: Crisp circular primary button with a subtle ambient breathing halo inviting tap.
 * - Start Activation: Emits an elastic expanding Shockwave Ripple Ring beyond the button boundary.
 * - Transitioning: Continuously rotates a 9-lobed scalloped cookie with an orbiting progress arc.
 * - Running: Elastic-blooms into a rotating 9-lobed scalloped cookie with luminous outer glow halo
 *   and raised inner card disc.
 */
@Composable
fun BloomPowerButton(
    running: Boolean,
    transitioning: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 78.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = AppMotion.fastSpatial(),
        label = "bloomPressScale"
    )
    val cookieProgress by animateFloatAsState(
        targetValue = if (running || transitioning) 1f else 0f,
        animationSpec = AppMotion.expressiveBloom(),
        label = "bloomCookieMorph"
    )
    val discProgress by animateFloatAsState(
        targetValue = if (running) 1f else if (transitioning) 0.86f else 0f,
        animationSpec = AppMotion.expressiveBloom(),
        label = "bloomDiscMorph"
    )

    // Shockwave burst when transitioning into running state
    val shockwave = remember { Animatable(1f) }
    var prevRunning by remember { mutableStateOf(running) }
    LaunchedEffect(running) {
        if (running && !prevRunning) {
            shockwave.snapTo(0f)
            shockwave.animateTo(1f, animationSpec = tween(720, easing = AppMotion.emphasizedDecelerate))
        }
        prevRunning = running
    }

    val isResumed = rememberIsResumed()

    // Draw-phase-only spin gated on RESUMED: rotates smoothly via cached path with 0 recomposition & 0 screen-off drain
    val spinDegState = if ((running || transitioning) && isResumed) {
        val spinTransition = rememberInfiniteTransition(label = "bloomButtonSpin")
        spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (transitioning) 2600 else 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bloomBtnSpinDeg"
        )
    } else null

    val arcSweepStartState = if (transitioning && isResumed) {
        val arcTransition = rememberInfiniteTransition(label = "bloomArcSpin")
        arcTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bloomArcStart"
        )
    } else null

    val standbyBreathState = if (!running && !transitioning && enabled && isResumed) {
        val breathTransition = rememberInfiniteTransition(label = "bloomStandbyBreath")
        breathTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "standbyBreathVal"
        )
    } else null

    val outerColor by animateColorAsState(
        targetValue = when {
            transitioning -> MaterialTheme.colorScheme.tertiary
            running -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = AppMotion.effects(280),
        label = "bloomOuterColor"
    )
    val auroraSecondary = MaterialTheme.colorScheme.secondary
    val discColor = MaterialTheme.colorScheme.surfaceContainerLow
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val iconTint = lerp(
        onPrimary,
        outerColor,
        (discProgress / 0.65f).coerceIn(0f, 1f)
    )
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled || transitioning) 1f else 0.55f
                clip = false
            },
        contentAlignment = Alignment.Center
    ) {
        // Unclipped ambient glow halo + shockwave + cached scalloped cookie layer (zero per-frame Path allocation)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { clip = false }
                .drawWithCache {
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val maxR = this.size.minDimension / 2f
                    val glowR = maxR * (1.28f + 0.08f * cookieProgress.coerceAtLeast(0f))
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(
                            outerColor.copy(alpha = 0.28f * cookieProgress.coerceIn(0f, 1f)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowR
                    )
                    val baseR = maxR * (0.82f + 0.11f * cookieProgress.coerceAtLeast(0f))
                    val cookiePath = buildScallopedCookiePath(
                        center = center,
                        baseRadius = baseR,
                        lobes = 9,
                        amplitude = 0.085f,
                        morphProgress = cookieProgress
                    )
                    val cookieBrush = Brush.linearGradient(
                        colors = listOf(
                            outerColor,
                            lerp(outerColor, auroraSecondary, if (transitioning) 0.15f else 0.44f)
                        ),
                        start = Offset(center.x - baseR, center.y - baseR),
                        end = Offset(center.x + baseR, center.y + baseR)
                    )
                    val discR = maxR * 0.58f * discProgress.coerceIn(0f, 1.08f)
                    val discRimBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f * discProgress.coerceIn(0f, 1f)),
                            Color.Transparent
                        ),
                        startY = center.y - discR,
                        endY = center.y + discR
                    )
                    val arcR = maxR * 0.44f
                    val arcStroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    val rimStroke = Stroke(width = 1.dp.toPx())
                    val breathStroke = Stroke(width = 2.dp.toPx())

                    onDrawBehind {
                        // 1. Subtle ambient breathing ring while stopped (gentle tap affordance)
                        if (!running && !transitioning && enabled && standbyBreathState != null) {
                            val standbyBreath = standbyBreathState.value
                            val breathR = maxR * (0.86f + 0.22f * standbyBreath)
                            drawCircle(
                                color = outerColor.copy(alpha = 0.24f * (1f - standbyBreath)),
                                radius = breathR,
                                center = center,
                                style = breathStroke
                            )
                        }

                        // 2. Soft luminous outer aura when active
                        if (cookieProgress > 0.05f) {
                            drawCircle(
                                brush = glowBrush,
                                radius = glowR,
                                center = center
                            )
                        }

                        // 3. Expanding Shockwave Ripple Ring on Start!
                        val sw = shockwave.value
                        if (sw in 0.001f..0.995f) {
                            val swR = maxR * (0.85f + 0.72f * sw)
                            drawCircle(
                                color = outerColor.copy(alpha = 0.42f * (1f - sw)),
                                radius = swR,
                                center = center,
                                style = Stroke(width = (3.4f * (1f - sw * 0.65f)).dp.toPx())
                            )
                        }

                        // 4. Cached 9-lobed Scalloped Cookie Body with dual-tone Aurora gradient
                        val rotationAngle = spinDegState?.value ?: (cookieProgress * 20f)
                        rotate(degrees = rotationAngle, pivot = center) {
                            drawPath(path = cookiePath, brush = cookieBrush)
                        }

                        // 5. Raised Inner Card Disc with subtle top specular highlight rim
                        if (discProgress > 0.01f) {
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.16f * discProgress.coerceIn(0f, 1f)),
                                radius = discR + 2f,
                                center = center + Offset(0f, 3f)
                            )
                            drawCircle(
                                color = discColor,
                                radius = discR,
                                center = center
                            )
                            drawCircle(
                                brush = discRimBrush,
                                radius = discR - 0.5f,
                                center = center,
                                style = rimStroke
                            )
                        }

                        // 6. Crisp Orbiting Progress Arc while starting / stopping / restarting
                        if (transitioning) {
                            drawArc(
                                color = outerColor,
                                startAngle = arcSweepStartState?.value ?: 0f,
                                sweepAngle = 115f,
                                useCenter = false,
                                topLeft = Offset(center.x - arcR, center.y - arcR),
                                size = Size(arcR * 2f, arcR * 2f),
                                style = arcStroke
                            )
                        }
                    }
                }
        )

        // Bounded circular touch target & Material ripple overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = false, radius = size / 2),
                    enabled = enabled && !transitioning
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = transitioning,
                transitionSpec = {
                    (fadeIn(AppMotion.effects(160)) + scaleIn(AppMotion.fastSpatial(), 0.78f)) togetherWith
                        (fadeOut(AppMotion.effects(120)) + scaleOut(AppMotion.fastSpatial(), 0.78f))
                },
                label = "bloomPowerGlyph"
            ) { busy ->
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = stringResource(if (running) R.string.action_stop else R.string.action_start),
                    tint = if (busy) outerColor.copy(alpha = 0.65f) else iconTint,
                    modifier = Modifier.size(size * 0.34f)
                )
            }
        }
    }
}

/**
 * GPU-friendly diagonal shimmer brush for alive loading skeletons.
 */
@Composable
fun rememberShimmerBrush(): Brush {
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlight = MaterialTheme.colorScheme.surfaceContainerHighest
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 180f)
    )
}

/**
 * Zashboard-inspired Latency Health Distribution Bar (from ProxyPreview.vue):
 * Shows fast / medium / slow-timeout / untested ratio of nodes in a proxy group at a glance.
 */
@Composable
fun LatencyHealthBar(
    group: ProxyGroup,
    overview: ProxyOverview,
    modifier: Modifier = Modifier,
    height: Dp = 4.5.dp
) {
    val counts = remember(group.all, overview.nodes) {
        var fast = 0
        var medium = 0
        var slow = 0
        var untested = 0
        group.all.forEach { name ->
            val d = overview.nodes[name]?.delayMs
            when {
                d == null -> untested++
                d < 0 -> slow++
                d < 220 -> fast++
                d < 600 -> medium++
                else -> slow++
            }
        }
        intArrayOf(fast, medium, slow, untested)
    }
    val total = group.all.size.coerceAtLeast(1).toFloat()
    val fastFrac by animateFloatAsState(counts[0] / total, AppMotion.effects(320), label = "hbFast")
    val medFrac by animateFloatAsState(counts[1] / total, AppMotion.effects(320), label = "hbMed")
    val slowFrac by animateFloatAsState(counts[2] / total, AppMotion.effects(320), label = "hbSlow")
    val untestedFrac by animateFloatAsState(counts[3] / total, AppMotion.effects(320), label = "hbUntested")

    val fastColor = MaterialTheme.colorScheme.primary
    val medColor = MaterialTheme.colorScheme.tertiary
    val slowColor = MaterialTheme.colorScheme.error
    val idleColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(idleColor)
    ) {
        if (fastFrac > 0.002f) {
            Box(
                modifier = Modifier
                    .weight(fastFrac)
                    .fillMaxHeight()
                    .background(fastColor)
            )
        }
        if (medFrac > 0.002f) {
            Box(
                modifier = Modifier
                    .weight(medFrac)
                    .fillMaxHeight()
                    .background(medColor)
            )
        }
        if (slowFrac > 0.002f) {
            Box(
                modifier = Modifier
                    .weight(slowFrac)
                    .fillMaxHeight()
                    .background(slowColor)
            )
        }
        if (untestedFrac > 0.002f) {
            Box(
                modifier = Modifier
                    .weight(untestedFrac)
                    .fillMaxHeight()
            )
        }
    }
}

/**
 * Crisp tactile press: retains native Material ripple feedback AND applies a fast, subtle
 * physical press compression.
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.975f,
    haptic: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = AppMotion.fastSpatial(),
        label = "tactileScale"
    )
    val haptics = LocalHapticFeedback.current
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled
        ) {
            if (haptic) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/**
 * Precision Material 3 tonal surface card with plush concentric geometry and top-lit specular edge.
 */
@Composable
fun TonalCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentPadding: Dp = 18.dp,
    border: BorderStroke? = specularCardBorder(),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = border,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun CardHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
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
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

data class ConnectedOption<T>(
    val key: T,
    val label: String,
    val icon: ImageVector? = null
)

/**
 * Material 3 Expressive / FlClash Connected Button Group:
 * Outer ends have generous concentric radii; inner touching edges have crisp small radii;
 * the active button morphs smoothly into a full pill with spring physics.
 */
@Composable
fun <T> ConnectedButtonGroup(
    options: List<ConnectedOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outerRadius: Dp = 20.dp,
    innerRadius: Dp = 6.dp,
    itemHeight: Dp = 46.dp,
    unselectedContainer: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    stackedIcon: Boolean = false
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option.key == selected
            val isFirst = index == 0
            val isLast = index == options.lastIndex

            val startRadius by animateDpAsState(
                targetValue = if (isSelected || isFirst) outerRadius else innerRadius,
                animationSpec = AppMotion.defaultSpatial(),
                label = "connStartR"
            )
            val endRadius by animateDpAsState(
                targetValue = if (isSelected || isLast) outerRadius else innerRadius,
                animationSpec = AppMotion.defaultSpatial(),
                label = "connEndR"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                else unselectedContainer,
                animationSpec = AppMotion.effects(200),
                label = "connBg"
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = AppMotion.effects(200),
                label = "connFg"
            )
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.10f else 1f,
                animationSpec = AppMotion.fastSpatial(),
                label = "connIconScale"
            )

            val shape = RoundedCornerShape(
                topStart = startRadius,
                bottomStart = startRadius,
                topEnd = endRadius,
                bottomEnd = endRadius
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(itemHeight)
                    .clip(shape)
                    .tactileClickable(enabled = enabled, pressedScale = 0.965f, haptic = false) {
                        if (!isSelected) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(option.key)
                        }
                    }
                    .graphicsLayer { alpha = if (enabled) 1f else 0.48f },
                shape = shape,
                color = bgColor
            ) {
                if (stackedIcon && option.icon != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = fgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        if (option.icon != null) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = fgColor,
                                modifier = Modifier
                                    .size(16.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = fgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Physics-Driven Sliding Capsule Segmented Control (inspired by iOS 26 / Mihomo Party / FlClash):
 * The active pill glides smoothly across slots with spring physics rather than popping in place.
 * Set [frostedIndicator] = true on Hero cards so the active pill uses an elevated tinted glass
 * capsule instead of competing visually with a solid primary Hero CTA button.
 */
@Composable
fun <T> SlidingPillTabs(
    options: List<ConnectedOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 40.dp,
    cornerRadius: Dp = 15.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    frostedIndicator: Boolean = false,
    stackedIcon: Boolean = false
) {
    if (options.isEmpty()) return
    val haptics = LocalHapticFeedback.current
    val rawSelectedIndex = options.indexOfFirst { it.key == selected }
    val hasSelection = rawSelectedIndex >= 0
    val selectedIndex = rawSelectedIndex.coerceAtLeast(0)
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (hasSelection) 1f else 0f,
        animationSpec = AppMotion.effects(180),
        label = "slidingTabAlpha"
    )
    val pad = 3.5.dp
    val pillRadius = (cornerRadius - pad).coerceAtLeast(8.dp)

    val indicatorColor = if (frostedIndicator) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.primary
    }
    val activeContentColor = if (frostedIndicator) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimary
    }
    val indicatorBorder = if (frostedIndicator) {
        BorderStroke(0.85.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f))
    } else {
        null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { alpha = if (enabled) 1f else 0.50f },
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = specularCardBorder()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
        ) {
            val slotWidth = maxWidth / options.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = AppMotion.expressiveBloom(),
                label = "slidingTabOffset"
            )

            // Gliding active pill capsule
            Surface(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .graphicsLayer { alpha = indicatorAlpha },
                shape = RoundedCornerShape(pillRadius),
                color = indicatorColor,
                border = indicatorBorder,
                shadowElevation = if (frostedIndicator) 1.dp else 2.dp
            ) {}

            // Foreground interactive labels
            Row(modifier = Modifier.fillMaxSize()) {
                options.forEach { option ->
                    val isSelected = option.key == selected
                    val fg by animateColorAsState(
                        targetValue = if (isSelected) activeContentColor
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = AppMotion.effects(180),
                        label = "slidingTabFg"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.10f else 1f,
                        animationSpec = AppMotion.fastSpatial(),
                        label = "slidingTabIcon"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(pillRadius))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = enabled
                            ) {
                                if (!isSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option.key)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (stackedIcon && option.icon != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = fg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                if (option.icon != null) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        tint = fg,
                                        modifier = Modifier
                                            .size(15.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = fg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Extracts a leading emoji grapheme cluster (including flag pairs like 🇭🇰 and variation selectors like ⚙️)
 * from a Mihomo group name so it can be displayed inside a concentric icon badge cleanly.
 */
fun splitLeadingEmoji(name: String): Pair<String?, String> {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return null to name
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(trimmed)
    val end = iterator.next()
    if (end == BreakIterator.DONE || end <= 0) return null to trimmed
    val firstCluster = trimmed.substring(0, end)
    val hasEmojiCodepoint = firstCluster.codePoints().anyMatch { cp ->
        val type = Character.getType(cp)
        cp >= 0x2190 && (
            type == Character.OTHER_SYMBOL.toInt() ||
                type == Character.MODIFIER_SYMBOL.toInt() ||
                type == Character.ENCLOSING_MARK.toInt() ||
                cp in 0x1F000..0x1FAFF ||
                cp in 0x2600..0x27BF
            )
    }
    return if (hasEmojiCodepoint) {
        val rest = trimmed.substring(end).trimStart()
        firstCluster to rest.ifEmpty { trimmed }
    } else {
        null to trimmed
    }
}

/**
 * Clean Zashboard-style short protocol label (e.g. Shadowsocks -> SS, Hysteria2 -> HY2).
 */
fun formatProtocolShort(type: String): String {
    return when (type.lowercase(Locale.US)) {
        "shadowsocks" -> "SS"
        "shadowsocksr" -> "SSR"
        "hysteria" -> "HY"
        "hysteria2" -> "HY2"
        "wireguard" -> "WG"
        "direct" -> "DIRECT"
        "reject" -> "REJECT"
        else -> type.uppercase(Locale.US)
    }
}

@Composable
fun GroupBadgeIcon(
    groupName: String,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    cornerRadius: Dp = 12.dp,
    highlighted: Boolean = false
) {
    val (emoji, cleanName) = remember(groupName) { splitLeadingEmoji(groupName) }
    val bgColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (emoji != null) {
            Text(
                text = emoji,
                fontSize = (size.value * 0.48f).sp
            )
        } else {
            val monogram = remember(cleanName) {
                cleanName.trim().take(2).uppercase(Locale.getDefault()).ifEmpty { "?" }
            }
            Text(
                text = monogram,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPulseDot(
    running: Boolean,
    transitioning: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeColor by animateColorAsState(
        targetValue = when {
            transitioning -> MaterialTheme.colorScheme.tertiary
            running -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = AppMotion.effects(280),
        label = "pulseColor"
    )
    val isResumed = rememberIsResumed()
    val animatePulse = (running || transitioning) && isResumed
    val pulseTransition = if (animatePulse) rememberInfiniteTransition(label = "statusPulse") else null
    val pulseScaleState = pulseTransition?.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (transitioning) 650 else 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlphaState = pulseTransition?.animateFloat(
        initialValue = 0.36f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (transitioning) 650 else 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center
    ) {
        if (running || transitioning) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .graphicsLayer {
                        val s = pulseScaleState?.value ?: 1.15f
                        scaleX = s
                        scaleY = s
                        alpha = pulseAlphaState?.value ?: 0.22f
                    }
                    .clip(CircleShape)
                    .background(activeColor)
            )
        }
        Box(
            modifier = Modifier
                .size(8.5.dp)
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
    val (text, targetTint) = when {
        loading -> "" to MaterialTheme.colorScheme.primary
        timedOut -> stringResource(R.string.latency_timeout) to MaterialTheme.colorScheme.error
        delayMs == null || delayMs <= 0 -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
        delayMs < 220 -> "${delayMs} ms" to MaterialTheme.colorScheme.primary
        delayMs < 600 -> "${delayMs} ms" to MaterialTheme.colorScheme.tertiary
        else -> "${delayMs} ms" to MaterialTheme.colorScheme.error
    }
    val tint by animateColorAsState(targetTint, AppMotion.effects(200), label = "latencyTint")

    Surface(
        modifier = modifier.animateContentSize(AppMotion.fastSpatial()),
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.14f)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = if (loading) "__loading__" else text,
                transitionSpec = {
                    (fadeIn(AppMotion.effects(160)) + scaleIn(AppMotion.fastSpatial(), 0.86f)) togetherWith
                        (fadeOut(AppMotion.effects(110)) + scaleOut(AppMotion.fastSpatial(), 0.86f))
                },
                label = "latencyPillContent"
            ) { stateText ->
                if (stateText == "__loading__") {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.8.dp,
                        color = tint
                    )
                } else {
                    Text(
                        text = stateText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Single-series monotone cubic-Bezier area chart (FlClash NetworkSpeedCard signature visual)
 * enhanced with subtle hairline gridlines, soft glow under-stroke, and a pulsing live-head dot.
 */
@Composable
fun MiniAreaSparkline(
    history: List<Long>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val rawPeak = max(8192L, history.maxOrNull() ?: 0L).toFloat() * 1.25f
    val animatedMax by animateFloatAsState(
        targetValue = rawPeak,
        animationSpec = AppMotion.effects(380),
        label = "miniChartScale"
    )
    val latestValue = history.lastOrNull() ?: 0L
    val hasActiveFlow = latestValue > 0L
    val isResumed = rememberIsResumed()
    val headPulseState = if (hasActiveFlow && isResumed) {
        val pulseTransition = rememberInfiniteTransition(label = "sparkHeadPulse")
        pulseTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sparkHeadPulseVal"
        )
    } else null
    val guideColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        if (width <= 1f || height <= 1f) return@Canvas
        val padRight = 8.dp.toPx()
        val chartWidth = (width - padRight).coerceAtLeast(1f)
        val padTop = height * 0.22f
        val usableHeight = (height - padTop - 4f).coerceAtLeast(1f)
        val maxVal = animatedMax.coerceAtLeast(4096f)

        // Subtle telemetry reference hairlines
        val midY = padTop + usableHeight * 0.45f
        val lowY = padTop + usableHeight * 0.85f
        drawLine(guideColor, Offset(0f, midY), Offset(width, midY), strokeWidth = 1f)
        drawLine(guideColor, Offset(0f, lowY), Offset(width, lowY), strokeWidth = 1f)

        val values = if (history.isEmpty()) listOf(0L, 0L) else history
        val linePath = Path()
        val endPoint: Offset
        if (values.size == 1) {
            val y = padTop + usableHeight - (values[0] / maxVal).coerceIn(0f, 1f) * usableHeight
            linePath.moveTo(0f, y)
            linePath.lineTo(chartWidth, y)
            endPoint = Offset(chartWidth, y)
        } else {
            val stepX = chartWidth / (values.size - 1).coerceAtLeast(1)
            val points = values.mapIndexed { idx, v ->
                Offset(
                    x = idx * stepX,
                    y = padTop + usableHeight - (v / maxVal).coerceIn(0f, 1f) * usableHeight
                )
            }
            linePath.moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val cx = (p0.x + p1.x) / 2f
                linePath.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
            endPoint = points.last()
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(endPoint.x, height)
            lineTo(0f, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = if (hasActiveFlow) 0.28f else 0.18f),
                    lineColor.copy(alpha = 0.015f)
                ),
                startY = padTop,
                endY = height
            )
        )
        // Soft ambient glow under-stroke
        drawPath(
            path = linePath,
            color = lineColor.copy(alpha = if (hasActiveFlow) 0.20f else 0.10f),
            style = Stroke(width = 7.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Crisp primary curve
        drawPath(
            path = linePath,
            color = lineColor.copy(alpha = 0.84f),
            style = Stroke(width = 3.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Luminous pulsing live-head point at the latest sample
        if (hasActiveFlow) {
            val headPulse = headPulseState?.value ?: 0.35f
            val haloR = (5.5f + 4.5f * headPulse).dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.38f * (1f - headPulse * 0.45f)),
                        Color.Transparent
                    ),
                    center = endPoint,
                    radius = haloR
                ),
                radius = haloR,
                center = endPoint
            )
        }
        drawCircle(
            color = lineColor,
            radius = 3.1.dp.toPx(),
            center = endPoint
        )
        drawCircle(
            color = Color.White.copy(alpha = if (hasActiveFlow) 0.88f else 0.45f),
            radius = 1.4.dp.toPx(),
            center = endPoint
        )
    }
}

/**
 * Clean progress bottom sheet with visual status header and collapsible raw terminal output.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveOperationBottomSheet(
    title: String,
    output: String,
    running: Boolean,
    success: Boolean?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    var showRawLog by remember(success) { mutableStateOf(success == false) }

    LaunchedEffect(output, showRawLog) {
        if (showRawLog) scrollState.animateScrollTo(scrollState.maxValue)
    }

    val latestLine = remember(output) {
        output.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.lastOrNull().orEmpty()
    }

    ModalBottomSheet(
        onDismissRequest = { if (!running) onDismiss() },
        sheetState = sheetState,
        shape = AppSheetShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { AppSheetDragHandle() }
    ) {
        SheetToastPortal()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                when {
                    running -> CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    success == true -> Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    else -> Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (latestLine.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = latestLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (running) {
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showRawLog = !showRawLog }) {
                    Text(stringResource(if (showRawLog) R.string.op_hide_log else R.string.op_show_log))
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (showRawLog) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = showRawLog,
                enter = expandVertically(AppMotion.defaultSpatial()) + fadeIn(AppMotion.effects()),
                exit = shrinkVertically(AppMotion.defaultSpatial()) + fadeOut(AppMotion.effects(140))
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .heightIn(min = 120.dp, max = 300.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = AppColors.TerminalBg
                ) {
                    Text(
                        text = output.ifBlank { stringResource(R.string.op_connecting) },
                        modifier = Modifier
                            .verticalScroll(scrollState)
                            .padding(14.dp),
                        color = AppColors.TerminalText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onDismiss,
                enabled = !running,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(if (running) R.string.action_running else R.string.action_done_close))
            }
        }
    }
}

@Stable
class AppToastController(
    val toastFlow: StateFlow<ToastEvent?>,
    val onDismiss: (Long) -> Unit,
    val activeModalCount: MutableIntState
)

val LocalAppToastController = compositionLocalOf<AppToastController?> { null }

/**
 * Root-level isolated toast overlay: collects [AppToastController.toastFlow] in its own leaf scope
 * so firing/dismissing a toast NEVER recomposes Scaffold or active tabs. Automatically yields
 * while a ModalBottomSheet is open so [SheetToastPortal] displays the pill above the scrim.
 */
@Composable
fun RootFloatingToastOverlay(modifier: Modifier = Modifier) {
    val controller = LocalAppToastController.current ?: return
    if (controller.activeModalCount.intValue > 0) return
    val toast by controller.toastFlow.collectAsStateWithLifecycle()
    FloatingPillToastHost(
        toast = toast,
        onDismiss = controller.onDismiss,
        modifier = modifier
    )
}

/**
 * Place inside any ModalBottomSheet content lambda so the Dynamic Floating Pill Toast
 * floats crisply right below the status bar ABOVE the sheet and its dimmed scrim.
 */
@Composable
fun SheetToastPortal() {
    val controller = LocalAppToastController.current ?: return
    DisposableEffect(controller) {
        controller.activeModalCount.intValue += 1
        onDispose {
            controller.activeModalCount.intValue = (controller.activeModalCount.intValue - 1).coerceAtLeast(0)
        }
    }
    val toast by controller.toastFlow.collectAsStateWithLifecycle()
    var keepPopup by remember { mutableStateOf(false) }
    LaunchedEffect(toast) {
        if (toast != null) {
            keepPopup = true
        } else if (keepPopup) {
            delay(280L)
            keepPopup = false
        }
    }
    if (!keepPopup) return

    val positionProvider = remember {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset = IntOffset(
                x = ((windowSize.width - popupContentSize.width) / 2).coerceAtLeast(0),
                y = 0
            )
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(
            focusable = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            clippingEnabled = false
        )
    ) {
        FloatingPillToastHost(
            toast = toast,
            onDismiss = controller.onDismiss
        )
    }
}

/**
 * Flagship Dynamic Floating Top Pill Toast (inspired by iOS Dynamic Island + Mihomo Party + Sonner):
 * - Floats below the status bar so it NEVER covers bottom navigation, FABs, or save bars.
 * - Semantic animated icon badge synced cleanly during rapid morphs.
 * - Real elastic finger-tracking upward swipe dismiss + subtle 2dp countdown progress hairline.
 */
@Composable
fun FloatingPillToastHost(
    toast: ToastEvent?,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep last non-null toast briefly so exit transition displays its content smoothly
    var displayToast by remember { mutableStateOf(toast) }
    if (toast != null) {
        displayToast = toast
    }

    val dragOffsetY = remember { Animatable(0f) }
    val countdownProgress = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val dismissThresholdPx = with(LocalDensity.current) { -36.dp.toPx() }

    LaunchedEffect(toast?.id) {
        val active = toast ?: return@LaunchedEffect
        dragOffsetY.snapTo(0f)
        val durationMs = if (active.tone == ToastTone.ERROR || active.tone == ToastTone.WARNING) 3400L else 2300L
        countdownProgress.snapTo(1f)
        countdownProgress.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = durationMs.toInt(), easing = LinearEasing)
        )
        onDismiss(active.id)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 10.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically(AppMotion.expressiveBloom()) { -it * 2 } +
                scaleIn(AppMotion.expressiveBloom(), initialScale = 0.86f) +
                fadeIn(AppMotion.effects(160)),
            exit = slideOutVertically(AppMotion.defaultSpatial()) { -it * 2 } +
                scaleOut(AppMotion.fastSpatial(), targetScale = 0.92f) +
                fadeOut(AppMotion.effects(140))
        ) {
            val current = displayToast ?: return@AnimatedVisibility
            val borderAccent by animateColorAsState(
                targetValue = when (current.tone) {
                    ToastTone.SUCCESS -> MaterialTheme.colorScheme.primary
                    ToastTone.INFO -> MaterialTheme.colorScheme.secondary
                    ToastTone.WARNING -> MaterialTheme.colorScheme.tertiary
                    ToastTone.ERROR -> MaterialTheme.colorScheme.error
                },
                animationSpec = AppMotion.effects(220),
                label = "toastBorderAccent"
            )

            Surface(
                modifier = Modifier
                    .widthIn(min = 136.dp, max = 356.dp)
                    .graphicsLayer {
                        translationY = dragOffsetY.value
                        val liftAlpha = (1f + dragOffsetY.value / 140f).coerceIn(0.45f, 1f)
                        alpha = liftAlpha
                    }
                    .animateContentSize(animationSpec = AppMotion.defaultSpatial())
                    .pointerInput(current.id) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragOffsetY.value <= dismissThresholdPx) {
                                    onDismiss(current.id)
                                } else {
                                    scope.launch {
                                        dragOffsetY.animateTo(0f, animationSpec = AppMotion.expressiveBloom())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetY.animateTo(0f, animationSpec = AppMotion.expressiveBloom())
                                }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = dragOffsetY.value + dragAmount
                                    // Free upward tracking, gentle rubber-band resistance downward
                                    val clamped = if (next > 0f) next * 0.25f else next.coerceAtLeast(-110f)
                                    dragOffsetY.snapTo(clamped)
                                }
                            }
                        )
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onDismiss(current.id) },
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shadowElevation = 14.dp,
                border = BorderStroke(0.9.dp, borderAccent.copy(alpha = 0.36f))
            ) {
                Box {
                    AnimatedContent(
                        targetState = current,
                        transitionSpec = {
                            (fadeIn(AppMotion.effects(180)) +
                                slideInVertically(AppMotion.fastSpatial()) { it / 3 } +
                                scaleIn(AppMotion.fastSpatial(), initialScale = 0.94f)) togetherWith
                                (fadeOut(AppMotion.effects(110)) +
                                    slideOutVertically(AppMotion.effects(110)) { -it / 3 })
                        },
                        label = "toastPillMorph"
                    ) { item ->
                        val itemAccent = when (item.tone) {
                            ToastTone.SUCCESS -> MaterialTheme.colorScheme.primary
                            ToastTone.INFO -> MaterialTheme.colorScheme.secondary
                            ToastTone.WARNING -> MaterialTheme.colorScheme.tertiary
                            ToastTone.ERROR -> MaterialTheme.colorScheme.error
                        }
                        val itemIcon = when (item.tone) {
                            ToastTone.SUCCESS -> Icons.Rounded.CheckCircle
                            ToastTone.INFO -> Icons.Rounded.Bolt
                            ToastTone.WARNING -> Icons.Rounded.WarningAmber
                            ToastTone.ERROR -> Icons.Rounded.ErrorOutline
                        }
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 16.dp, top = 9.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(itemAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = itemIcon,
                                    contentDescription = null,
                                    tint = itemAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Sleek 2dp bottom countdown hairline drawn in draw-phase (zero width inflation, zero recomposition!)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val frac = countdownProgress.value.coerceIn(0f, 1f)
                        val inset = 22.dp.toPx()
                        val fullSpan = (size.width - inset * 2f).coerceAtLeast(0f)
                        val span = fullSpan * frac
                        if (span > 1f) {
                            val startX = (size.width - span) / 2f
                            val y = size.height - 1.5.dp.toPx()
                            drawLine(
                                color = borderAccent.copy(alpha = 0.62f),
                                start = Offset(startX, y),
                                end = Offset(startX + span, y),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatSpeedParts(bytes: Long): Pair<String, String> {
    val v = bytes.coerceAtLeast(0L).toDouble()
    return when {
        v < 1024 -> String.format(Locale.US, "%.0f", v) to "B/s"
        v < 1024 * 1024 -> String.format(Locale.US, "%.1f", v / 1024) to "KB/s"
        v < 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f", v / (1024 * 1024)) to "MB/s"
        else -> String.format(Locale.US, "%.2f", v / (1024 * 1024 * 1024)) to "GB/s"
    }
}

fun formatBytesPerSecCompact(bytes: Long): String {
    val (v, u) = formatSpeedParts(bytes)
    return "$v $u"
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

fun formatClockTime(epochMs: Long): String {
    if (epochMs <= 0L) return "—"
    return runCatching {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(epochMs))
    }.getOrDefault("—")
}

fun formatElapsedCompact(startEpochMs: Long): String {
    if (startEpochMs <= 0L) return "—"
    val sec = ((System.currentTimeMillis() - startEpochMs) / 1000L).coerceAtLeast(0L)
    return when {
        sec < 60L -> "${sec}s"
        sec < 3600L -> "${sec / 60}m ${sec % 60}s"
        else -> "${sec / 3600}h ${(sec % 3600) / 60}m"
    }
}
