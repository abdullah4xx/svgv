package com.svgv.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.svgv.app.R
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.DividerColor
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondaryText

@Composable
fun FileContextMenu(
    expanded: Boolean,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onShowInfo: () -> Unit,
    onRemove: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        shape = RoundedCornerShape(AppRadii.Menu)
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(R.string.action_open),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryText
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = null,
                    tint = PrimaryText
                )
            },
            onClick = onOpen,
            modifier = Modifier.testTag("context_menu_open")
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(
                        if (isFavorite) R.string.action_remove_favorite else R.string.action_add_favorite
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryText
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) LimeAccent else PrimaryText
                )
            },
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("context_menu_favorite")
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(R.string.action_share),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryText
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = PrimaryText
                )
            },
            onClick = onShare,
            modifier = Modifier.testTag("context_menu_share")
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(R.string.action_file_info),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryText
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = PrimaryText
                )
            },
            onClick = onShowInfo,
            modifier = Modifier.testTag("context_menu_info")
        )
        HorizontalDivider(color = DividerColor.copy(alpha = 0.6f))
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(R.string.action_remove_from_library),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SecondaryText
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = SecondaryText
                )
            },
            onClick = onRemove,
            modifier = Modifier.testTag("context_menu_remove")
        )
    }
}
