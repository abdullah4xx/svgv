package com.svgv.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.data.model.SvgUiFolder
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainSurface
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderCard(
    folder: SvgUiFolder,
    isSelected: Boolean,
    onClick: () -> Unit,
    onUnlink: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = AppMotion.BUTTON_FEEDBACK_MS),
        label = "folder_card_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) SecondarySurface else MainSurface,
        animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
        label = "folder_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) LimeAccent.copy(alpha = 0.7f) else ElevatedSurface.copy(alpha = 0.4f),
        animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
        label = "folder_card_border"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) LimeAccent else SecondaryText,
        animationSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS),
        label = "folder_icon_tint"
    )

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(AppRadii.FolderCard),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = LimeAccent.copy(alpha = 0.18f)),
                    onClick = onClick,
                    onLongClick = { menuExpanded = true }
                )
                .testTag("folder_card_${folder.displayName}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Component, vertical = AppSpacing.Component),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.Folder else Icons.Outlined.Folder,
                        contentDescription = stringResource(R.string.folder_icon_desc),
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (folder.svgCount == 1) {
                            stringResource(R.string.svg_count_singular, folder.svgCount)
                        } else {
                            stringResource(R.string.svg_count_plural, folder.svgCount)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) LimeAccent else SecondaryText
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = folder.displayName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = ElevatedSurface,
            shape = RoundedCornerShape(AppRadii.Menu)
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.action_remove_folder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = PrimaryText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.LinkOff,
                        contentDescription = null,
                        tint = SecondaryText
                    )
                },
                onClick = {
                    menuExpanded = false
                    onUnlink()
                }
            )
        }
    }
}
