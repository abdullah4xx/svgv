package com.svgv.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.svgv.app.R
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainSurface
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText
import com.svgv.app.util.SvgFormatters

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SvgFileRow(
    file: SvgUiFile,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onShowInfo: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = AppMotion.BUTTON_FEEDBACK_MS),
        label = "file_row_scale"
    )
    val rowBg by animateColorAsState(
        targetValue = if (isPressed) SecondarySurface else MainSurface,
        animationSpec = tween(durationMillis = AppMotion.BUTTON_FEEDBACK_MS),
        label = "file_row_bg"
    )

    val metadataText = remember(file.sizeBytes, file.lastModified, file.folderName) {
        val parts = mutableListOf<String>()
        if (file.sizeBytes > 0L) parts.add(SvgFormatters.formatFileSize(file.sizeBytes))
        if (file.lastModified > 0L) parts.add(SvgFormatters.formatDate(file.lastModified))
        if (!file.folderName.isNullOrBlank() && parts.size < 2) parts.add(file.folderName)
        if (parts.isEmpty()) "SVG vector" else parts.joinToString(" • ")
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(AppRadii.FileRow),
            color = rowBg,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = LimeAccent.copy(alpha = 0.16f)),
                    onClick = onOpen,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        menuExpanded = true
                    }
                )
                .testTag("svg_file_row_${file.displayName}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppSpacing.Component,
                        top = AppSpacing.Compact + 2.dp,
                        bottom = AppSpacing.Compact + 2.dp,
                        end = AppSpacing.Tiny
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Component)
            ) {
                SvgThumbnail(
                    uriString = file.uriString,
                    size = 48.dp,
                    cornerRadius = AppRadii.Thumbnail
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = file.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        AnimatedVisibility(
                            visible = file.isFavorite,
                            enter = fadeIn(tween(AppMotion.ICON_TRANSITION_MS)) + scaleIn(initialScale = 0.6f),
                            exit = fadeOut(tween(AppMotion.ICON_TRANSITION_MS)) + scaleOut(targetScale = 0.6f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = stringResource(R.string.favorite_badge_desc),
                                tint = LimeAccent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Text(
                        text = metadataText,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Overflow icon button preserves full 48x48dp touch target
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("file_menu_btn_${file.displayName}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.action_more_options),
                            tint = SecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    FileContextMenu(
                        expanded = menuExpanded,
                        isFavorite = file.isFavorite,
                        onDismiss = { menuExpanded = false },
                        onOpen = {
                            menuExpanded = false
                            onOpen()
                        },
                        onToggleFavorite = {
                            menuExpanded = false
                            onToggleFavorite()
                        },
                        onShare = {
                            menuExpanded = false
                            onShare()
                        },
                        onShowInfo = {
                            menuExpanded = false
                            onShowInfo()
                        },
                        onRemove = {
                            menuExpanded = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}
