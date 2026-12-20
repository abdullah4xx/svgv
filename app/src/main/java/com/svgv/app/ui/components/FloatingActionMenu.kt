package com.svgv.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.OnLimeAccent
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.ScrimOverlay

/**
 * Floating circular action button expanding into a compact radial/arc quick action menu
 * with spring-based physics, icon morph (+ -> x), and subtle background scrim dimming.
 */
@Composable
fun FloatingActionMenu(
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    onOpenSvg: () -> Unit,
    onAddFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = expanded) {
        onDismiss()
    }

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = AppMotion.springMenu(),
        label = "fab_rotation"
    )
    val fabBg by animateColorAsState(
        targetValue = if (expanded) ElevatedSurface else LimeAccent,
        animationSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS),
        label = "fab_bg"
    )
    val fabFg by animateColorAsState(
        targetValue = if (expanded) PrimaryText else OnLimeAccent,
        animationSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS),
        label = "fab_fg"
    )

    // Spring-driven radial coordinates relative to the main FAB anchor
    val openOffsetY by animateDpAsState(
        targetValue = if (expanded) (-72).dp else 0.dp,
        animationSpec = AppMotion.springMenu(),
        label = "open_action_offset_y"
    )
    val folderOffsetX by animateDpAsState(
        targetValue = if (expanded) (-24).dp else 0.dp,
        animationSpec = AppMotion.springMenu(),
        label = "folder_action_offset_x"
    )
    val folderOffsetY by animateDpAsState(
        targetValue = if (expanded) (-134).dp else 0.dp,
        animationSpec = AppMotion.springMenu(),
        label = "folder_action_offset_y"
    )
    val itemScale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.4f,
        animationSpec = AppMotion.springMenu(),
        label = "action_item_scale"
    )
    val itemAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = if (expanded) 180 else 120),
        label = "action_item_alpha"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle dimming scrim that dismisses on tap
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS)),
            exit = fadeOut(animationSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ScrimOverlay)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .testTag("fab_scrim")
            )
        }

        // Bottom-end radial anchor
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = AppSpacing.Standard, bottom = AppSpacing.Standard + 4.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            if (expanded || itemAlpha > 0.01f) {
                RadialActionItem(
                    label = stringResource(R.string.add_folder),
                    icon = Icons.Outlined.CreateNewFolder,
                    offsetX = folderOffsetX,
                    offsetY = folderOffsetY,
                    scale = itemScale,
                    alpha = itemAlpha,
                    containerColor = ElevatedSurface,
                    contentColor = PrimaryText,
                    testTag = "fab_action_add_folder",
                    onClick = {
                        onDismiss()
                        onAddFolder()
                    }
                )
                RadialActionItem(
                    label = stringResource(R.string.open_svg),
                    icon = Icons.Rounded.FileOpen,
                    offsetX = 0.dp,
                    offsetY = openOffsetY,
                    scale = itemScale,
                    alpha = itemAlpha,
                    containerColor = LimeAccent,
                    contentColor = OnLimeAccent,
                    testTag = "fab_action_open_svg",
                    onClick = {
                        onDismiss()
                        onOpenSvg()
                    }
                )
            }

            // Primary circular FAB
            Surface(
                onClick = onToggle,
                shape = CircleShape,
                color = fabBg,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("main_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(
                            if (expanded) R.string.action_close else R.string.fab_menu_desc
                        ),
                        tint = fabFg,
                        modifier = Modifier
                            .size(26.dp)
                            .graphicsLayer { rotationZ = rotation }
                    )
                }
            }
        }
    }
}

@Composable
private fun RadialActionItem(
    label: String,
    icon: ImageVector,
    offsetX: Dp,
    offsetY: Dp,
    scale: Float,
    alpha: Float,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(AppRadii.Pill),
            color = ElevatedSurface,
            shadowElevation = 4.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = PrimaryText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            shadowElevation = 4.dp,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
