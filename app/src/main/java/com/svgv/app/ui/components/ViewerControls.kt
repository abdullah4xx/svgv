package com.svgv.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.data.model.CanvasBackground
import com.svgv.app.data.model.SvgLoadError
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.ui.ViewerLoadState
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.CheckerTileDark
import com.svgv.app.ui.theme.CheckerTileLight
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.ErrorColor
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainSurface
import com.svgv.app.ui.theme.OnLimeAccent
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText
import com.svgv.app.util.SvgFormatters

@Composable
fun ViewerTopBar(
    activeFile: SvgUiFile?,
    loadState: ViewerLoadState,
    canvasBackground: CanvasBackground,
    isAnimationPlaying: Boolean,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSetBackground: (CanvasBackground) -> Unit,
    onShare: () -> Unit,
    onShowInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MainSurface.copy(alpha = 0.9f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = AppSpacing.Compact, vertical = AppSpacing.Tiny),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("viewer_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = PrimaryText
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = activeFile?.displayName ?: "SVG",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("viewer_filename")
                )
                val readyState = loadState as? ViewerLoadState.Ready
                if (readyState != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = SvgFormatters.formatDimensions(
                                readyState.metadata.displayWidth,
                                readyState.metadata.displayHeight
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                            maxLines = 1
                        )
                        if (readyState.metadata.isAnimated) {
                            Text(
                                text = "• ${stringResource(R.string.animated_badge)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (isAnimationPlaying) LimeAccent else SecondaryText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            val isFav = activeFile?.isFavorite == true
            if (activeFile != null) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("viewer_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFav) R.string.action_remove_favorite else R.string.action_add_favorite
                        ),
                        tint = if (isFav) LimeAccent else PrimaryText
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { onMenuExpandedChange(true) },
                    modifier = Modifier.testTag("viewer_more_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.action_more_options),
                        tint = PrimaryText
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { onMenuExpandedChange(false) },
                    containerColor = ElevatedSurface,
                    shape = RoundedCornerShape(AppRadii.Menu)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.canvas_bg_dark),
                                color = if (canvasBackground == CanvasBackground.DARK) LimeAccent else PrimaryText
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = if (canvasBackground == CanvasBackground.DARK) LimeAccent else PrimaryText
                            )
                        },
                        onClick = {
                            onMenuExpandedChange(false)
                            onSetBackground(CanvasBackground.DARK)
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.canvas_bg_checker),
                                color = if (canvasBackground == CanvasBackground.CHECKERBOARD) LimeAccent else PrimaryText
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.GridOn,
                                contentDescription = null,
                                tint = if (canvasBackground == CanvasBackground.CHECKERBOARD) LimeAccent else PrimaryText
                            )
                        },
                        onClick = {
                            onMenuExpandedChange(false)
                            onSetBackground(CanvasBackground.CHECKERBOARD)
                        }
                    )
                    if (activeFile != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_share), color = PrimaryText) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Share, contentDescription = null, tint = PrimaryText)
                            },
                            onClick = {
                                onMenuExpandedChange(false)
                                onShare()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_file_info), color = PrimaryText) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Info, contentDescription = null, tint = PrimaryText)
                            },
                            onClick = {
                                onMenuExpandedChange(false)
                                onShowInfo()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ViewerBottomControls(
    zoomPercent: Int,
    isAnimated: Boolean,
    isAnimationPlaying: Boolean,
    canvasBackground: CanvasBackground,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit,
    onResetZoom: () -> Unit,
    onToggleAnimationPlaying: () -> Unit,
    onToggleBackground: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(AppRadii.ControlPill),
        color = ElevatedSurface.copy(alpha = 0.94f),
        shadowElevation = 8.dp,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = AppSpacing.Standard, start = AppSpacing.Standard, end = AppSpacing.Standard)
    ) {
        Row(
            modifier = Modifier
                .animateContentSize(tween(AppMotion.COMPONENT_TRANSITION_MS))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onZoomOut,
                modifier = Modifier.testTag("viewer_zoom_out")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.action_zoom_out),
                    tint = PrimaryText,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Zoom percent readout doubles as Reset button
            Surface(
                onClick = onResetZoom,
                shape = RoundedCornerShape(AppRadii.Pill),
                color = SecondarySurface,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("viewer_reset_zoom")
            ) {
                Text(
                    text = stringResource(R.string.zoom_percent, zoomPercent),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (zoomPercent != 100) LimeAccent else PrimaryText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            IconButton(
                onClick = onZoomIn,
                modifier = Modifier.testTag("viewer_zoom_in")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_zoom_in),
                    tint = PrimaryText,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onResetZoom,
                modifier = Modifier.testTag("viewer_fit_screen")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitScreen,
                    contentDescription = stringResource(R.string.action_fit_screen),
                    tint = PrimaryText,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isAnimated) {
                IconButton(
                    onClick = onToggleAnimationPlaying,
                    modifier = Modifier.testTag("viewer_animation_toggle")
                ) {
                    Icon(
                        imageVector = if (isAnimationPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (isAnimationPlaying) R.string.action_pause_animation
                            else R.string.action_play_animation
                        ),
                        tint = if (isAnimationPlaying) LimeAccent else PrimaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            val isChecker = canvasBackground == CanvasBackground.CHECKERBOARD
            IconButton(
                onClick = onToggleBackground,
                modifier = Modifier.testTag("viewer_bg_toggle")
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isChecker) LimeAccent else SecondarySurface,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isChecker) Icons.Outlined.GridOn else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(
                                if (isChecker) R.string.canvas_bg_dark else R.string.canvas_bg_checker
                            ),
                            tint = if (isChecker) OnLimeAccent else PrimaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckerboardCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val tileSize = 18.dp.toPx()
        val cols = (size.width / tileSize).toInt() + 1
        val rows = (size.height / tileSize).toInt() + 1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                drawRect(
                    color = if ((r + c) % 2 == 0) CheckerTileDark else CheckerTileLight,
                    topLeft = Offset(c * tileSize, r * tileSize),
                    size = Size(tileSize, tileSize)
                )
            }
        }
    }
}

@Composable
fun ViewerErrorView(
    error: SvgLoadError,
    onRetry: () -> Unit,
    onReopen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val message = when (error) {
        SvgLoadError.FileTooLarge -> stringResource(R.string.error_file_too_large)
        SvgLoadError.EmptyFile -> stringResource(R.string.error_empty_file)
        SvgLoadError.PermissionLost -> stringResource(R.string.error_permission_lost)
        is SvgLoadError.Malformed -> error.details?.takeIf { it.isNotBlank() }
            ?.let { "${stringResource(R.string.error_malformed_svg)}\n($it)" }
            ?: stringResource(R.string.error_malformed_svg)
        is SvgLoadError.Unknown -> error.details ?: stringResource(R.string.error_malformed_svg)
    }

    Column(
        modifier = modifier.padding(AppSpacing.Section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.BrokenImage,
            contentDescription = null,
            tint = ErrorColor,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.height(AppSpacing.Standard))
        Text(
            text = stringResource(R.string.error_load_title),
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(AppSpacing.Compact))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(AppSpacing.Section))
        Button(
            onClick = if (error is SvgLoadError.PermissionLost) onReopen else onRetry,
            shape = RoundedCornerShape(AppRadii.Pill),
            colors = ButtonDefaults.buttonColors(
                containerColor = LimeAccent,
                contentColor = OnLimeAccent
            ),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                text = stringResource(
                    if (error is SvgLoadError.PermissionLost) R.string.reopen_file else R.string.retry
                ),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
