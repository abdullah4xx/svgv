package com.svgv.app.ui.screens

import android.graphics.Bitmap
import android.graphics.RectF
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.data.model.CanvasBackground
import com.svgv.app.svg.SvgEngine
import com.svgv.app.ui.ViewerLoadState
import com.svgv.app.ui.ViewerUiState
import com.svgv.app.ui.components.AnimatedSvgCanvas
import com.svgv.app.ui.components.CheckerboardCanvas
import com.svgv.app.ui.components.ViewerBottomControls
import com.svgv.app.ui.components.ViewerErrorView
import com.svgv.app.ui.components.ViewerTopBar
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.CheckerTileDark
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainBackground
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText
import com.svgv.app.ui.theme.WarningColor
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val MIN_ZOOM = 0.5f
private const val MAX_ZOOM = 16f
private const val DOUBLE_TAP_ZOOM = 2.5f

@Composable
fun SvgViewerScreen(
    state: ViewerUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onShowInfo: () -> Unit,
    onSetBackground: (CanvasBackground) -> Unit,
    onToggleBackground: () -> Unit,
    onToggleControls: () -> Unit,
    onToggleAnimationPlaying: () -> Unit = {},
    onRetry: () -> Unit,
    onReopenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(1f) }
    val offsetXAnim = remember { Animatable(0f) }
    val offsetYAnim = remember { Animatable(0f) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var menuExpanded by remember { mutableStateOf(false) }
    var fallbackBitmap by remember(state.activeFile?.uriString) { mutableStateOf<Bitmap?>(null) }
    var useBitmapFallback by remember(state.activeFile?.uriString) { mutableStateOf(false) }

    // Reset zoom & pan cleanly whenever a different SVG becomes ready
    LaunchedEffect(state.activeFile?.uriString, state.loadState is ViewerLoadState.Ready) {
        if (state.loadState is ViewerLoadState.Ready) {
            scaleAnim.snapTo(1f)
            offsetXAnim.snapTo(0f)
            offsetYAnim.snapTo(0f)
            useBitmapFallback = false
            fallbackBitmap = null
        }
    }

    val activeBgColor by animateColorAsState(
        targetValue = if (state.canvasBackground == CanvasBackground.DARK) MainBackground else CheckerTileDark,
        animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
        label = "viewer_bg_color"
    )

    fun animateZoomAndPan(targetScale: Float, targetX: Float, targetY: Float) {
        val clampedScale = targetScale.coerceIn(MIN_ZOOM, MAX_ZOOM)
        val (cx, cy) = clampOffset(targetX, targetY, clampedScale, viewportSize)
        scope.launch {
            launch { scaleAnim.animateTo(clampedScale, AppMotion.springZoom()) }
            launch { offsetXAnim.animateTo(cx, AppMotion.springZoom()) }
            launch { offsetYAnim.animateTo(cy, AppMotion.springZoom()) }
        }
    }

    fun resetToFit() = animateZoomAndPan(1f, 0f, 0f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(activeBgColor)
    ) {
        // Optional checkerboard transparency background
        AnimatedVisibility(
            visible = state.canvasBackground == CanvasBackground.CHECKERBOARD,
            enter = fadeIn(tween(AppMotion.COMPONENT_TRANSITION_MS)),
            exit = fadeOut(tween(AppMotion.COMPONENT_TRANSITION_MS)),
            modifier = Modifier.fillMaxSize()
        ) {
            CheckerboardCanvas(modifier = Modifier.fillMaxSize())
        }

        // Main SVG viewing area
        AnimatedContent(
            targetState = state.loadState,
            transitionSpec = {
                fadeIn(tween(AppMotion.COMPONENT_TRANSITION_MS)) togetherWith
                    fadeOut(tween(AppMotion.ICON_TRANSITION_MS))
            },
            label = "viewer_load_state",
            modifier = Modifier.fillMaxSize()
        ) { loadState ->
            when (loadState) {
                ViewerLoadState.Idle,
                ViewerLoadState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Component)
                        ) {
                            CircularProgressIndicator(
                                color = LimeAccent,
                                trackColor = SecondarySurface,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(R.string.rendering_svg),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                    }
                }

                is ViewerLoadState.Failed -> {
                    ViewerErrorView(
                        error = loadState.reason,
                        onRetry = onRetry,
                        onReopen = onReopenPicker,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                is ViewerLoadState.Ready -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .onSizeChanged { viewportSize = it }
                            .pointerInput(state.activeFile?.uriString) {
                                detectTapGestures(
                                    onTap = { onToggleControls() },
                                    onDoubleTap = { tapOffset ->
                                        val currentScale = scaleAnim.value
                                        if (currentScale > 1.15f) {
                                            resetToFit()
                                        } else {
                                            val centerX = size.width / 2f
                                            val centerY = size.height / 2f
                                            val factor = DOUBLE_TAP_ZOOM / currentScale
                                            val targetX = (centerX - tapOffset.x) * (factor - 1f) + offsetXAnim.value * factor
                                            val targetY = (centerY - tapOffset.y) * (factor - 1f) + offsetYAnim.value * factor
                                            animateZoomAndPan(DOUBLE_TAP_ZOOM, targetX, targetY)
                                        }
                                    }
                                )
                            }
                            .pointerInput(state.activeFile?.uriString) {
                                detectTransformGestures { centroid, pan, zoom, _ ->
                                    val oldScale = scaleAnim.value
                                    val newScale = (oldScale * zoom).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                    val effectiveZoom = newScale / oldScale

                                    val centerX = size.width / 2f
                                    val centerY = size.height / 2f

                                    val rawX = (offsetXAnim.value - (centroid.x - centerX)) * effectiveZoom +
                                        (centroid.x - centerX) + pan.x
                                    val rawY = (offsetYAnim.value - (centroid.y - centerY)) * effectiveZoom +
                                        (centroid.y - centerY) + pan.y

                                    val (cx, cy) = clampOffset(rawX, rawY, newScale, IntSize(size.width, size.height))
                                    scope.launch {
                                        scaleAnim.snapTo(newScale)
                                        offsetXAnim.snapTo(cx)
                                        offsetYAnim.snapTo(cy)
                                    }
                                }
                            }
                            .testTag("svg_viewer_canvas")
                    ) {
                        val safeHtml = loadState.animatedSvgHtml
                        if (loadState.metadata.isAnimated &&
                            state.isAnimationPlaying &&
                            !safeHtml.isNullOrBlank()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = scaleAnim.value
                                        scaleY = scaleAnim.value
                                        translationX = offsetXAnim.value
                                        translationY = offsetYAnim.value
                                    }
                                    .padding(
                                        start = 24.dp,
                                        end = 24.dp,
                                        top = 88.dp,
                                        bottom = 96.dp
                                    )
                                    .testTag("animated_svg_canvas")
                            ) {
                                AnimatedSvgCanvas(
                                    safeHtml = safeHtml,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // Transparent gesture-capturing shield above WebView so pinch/pan/tap always work smoothly
                            Box(modifier = Modifier.fillMaxSize())
                        } else {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val padH = 24.dp.toPx()
                                val padTop = 88.dp.toPx()
                                val padBottom = 96.dp.toPx()
                                val bounds = RectF(
                                    padH,
                                    padTop,
                                    (size.width - padH).coerceAtLeast(padH + 1f),
                                    (size.height - padBottom).coerceAtLeast(padTop + 1f)
                                )

                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val s = scaleAnim.value
                                val ox = offsetXAnim.value
                                val oy = offsetYAnim.value

                                drawIntoCanvas { composeCanvas ->
                                    val native = composeCanvas.nativeCanvas
                                    native.save()
                                    native.translate(cx + ox, cy + oy)
                                    native.scale(s, s)
                                    native.translate(-cx, -cy)

                                    if (!useBitmapFallback) {
                                        try {
                                            SvgEngine.renderToCanvasFitted(
                                                svg = loadState.svg,
                                                intrinsicWidth = loadState.intrinsicWidth,
                                                intrinsicHeight = loadState.intrinsicHeight,
                                                canvas = native,
                                                bounds = bounds
                                            )
                                        } catch (_: Throwable) {
                                            useBitmapFallback = true
                                        }
                                    }

                                    if (useBitmapFallback) {
                                        val bmp = fallbackBitmap ?: SvgEngine.renderToBitmap(
                                            svg = loadState.svg,
                                            intrinsicWidth = loadState.intrinsicWidth,
                                            intrinsicHeight = loadState.intrinsicHeight,
                                            targetSizePx = 1024,
                                            paddingRatio = 0.04f
                                        )?.also { fallbackBitmap = it }
                                        if (bmp != null) {
                                            val drawSize = minOf(bounds.width(), bounds.height())
                                            val dstRect = RectF(
                                                bounds.centerX() - drawSize / 2f,
                                                bounds.centerY() - drawSize / 2f,
                                                bounds.centerX() + drawSize / 2f,
                                                bounds.centerY() + drawSize / 2f
                                            )
                                            native.drawBitmap(bmp, null, dstRect, null)
                                        }
                                    }

                                    native.restore()
                                }
                            }
                        }

                        // Subtle warning pill for SVGs containing scripts/animations/filters
                        if (loadState.metadata.hasWarnings && state.showControls) {
                            Surface(
                                shape = RoundedCornerShape(AppRadii.Pill),
                                color = ElevatedSurface.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(top = 72.dp, start = AppSpacing.Standard, end = AppSpacing.Standard)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WarningAmber,
                                        contentDescription = null,
                                        tint = WarningColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = loadState.metadata.warningMessage
                                            ?: stringResource(R.string.error_unsupported),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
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

        // Translucent Top Bar
        AnimatedVisibility(
            visible = state.showControls,
            enter = fadeIn(tween(AppMotion.COMPONENT_TRANSITION_MS)) +
                slideInVertically(initialOffsetY = { -it / 2 }, animationSpec = tween(AppMotion.COMPONENT_TRANSITION_MS)),
            exit = fadeOut(tween(AppMotion.ICON_TRANSITION_MS)) +
                slideOutVertically(targetOffsetY = { -it / 2 }, animationSpec = tween(AppMotion.ICON_TRANSITION_MS)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            ViewerTopBar(
                activeFile = state.activeFile,
                loadState = state.loadState,
                canvasBackground = state.canvasBackground,
                isAnimationPlaying = state.isAnimationPlaying,
                menuExpanded = menuExpanded,
                onMenuExpandedChange = { menuExpanded = it },
                onBack = onBack,
                onToggleFavorite = onToggleFavorite,
                onSetBackground = onSetBackground,
                onShare = onShare,
                onShowInfo = onShowInfo
            )
        }

        // Compact floating bottom control bar
        AnimatedVisibility(
            visible = state.showControls && state.loadState is ViewerLoadState.Ready,
            enter = fadeIn(tween(AppMotion.COMPONENT_TRANSITION_MS)) +
                slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(AppMotion.COMPONENT_TRANSITION_MS)),
            exit = fadeOut(tween(AppMotion.ICON_TRANSITION_MS)) +
                slideOutVertically(targetOffsetY = { it / 2 }, animationSpec = tween(AppMotion.ICON_TRANSITION_MS)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val readyForControls = state.loadState as? ViewerLoadState.Ready
            ViewerBottomControls(
                zoomPercent = (scaleAnim.value * 100f).roundToInt(),
                isAnimated = readyForControls?.metadata?.isAnimated == true,
                isAnimationPlaying = state.isAnimationPlaying,
                canvasBackground = state.canvasBackground,
                onZoomOut = {
                    animateZoomAndPan(
                        (scaleAnim.value / 1.4f).coerceAtLeast(MIN_ZOOM),
                        offsetXAnim.value / 1.4f,
                        offsetYAnim.value / 1.4f
                    )
                },
                onZoomIn = {
                    animateZoomAndPan(
                        (scaleAnim.value * 1.4f).coerceAtMost(MAX_ZOOM),
                        offsetXAnim.value * 1.4f,
                        offsetYAnim.value * 1.4f
                    )
                },
                onResetZoom = { resetToFit() },
                onToggleAnimationPlaying = onToggleAnimationPlaying,
                onToggleBackground = onToggleBackground
            )
        }
    }
}

private fun clampOffset(
    offsetX: Float,
    offsetY: Float,
    scale: Float,
    viewportSize: IntSize
): Pair<Float, Float> {
    if (viewportSize.width <= 0 || viewportSize.height <= 0) return 0f to 0f
    if (scale <= 1f) return 0f to 0f
    val maxX = viewportSize.width * (scale - 1f) * 0.65f
    val maxY = viewportSize.height * (scale - 1f) * 0.65f
    return offsetX.coerceIn(-maxX, maxX) to offsetY.coerceIn(-maxY, maxY)
}
