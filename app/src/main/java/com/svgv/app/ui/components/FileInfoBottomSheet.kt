package com.svgv.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.ui.FileInfoSheetState
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.DividerColor
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainSurface
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText
import com.svgv.app.util.SvgFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileInfoBottomSheet(
    state: FileInfoSheetState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val file = state.file
    val meta = state.metadata

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MainSurface,
        contentColor = PrimaryText,
        shape = RoundedCornerShape(topStart = AppRadii.BottomSheet, topEnd = AppRadii.BottomSheet),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(AppRadii.Pill))
                    .background(DividerColor)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.Standard)
                .padding(bottom = AppSpacing.Section)
                .testTag("file_info_sheet"),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Component)
        ) {
            Text(
                text = stringResource(R.string.file_info_title),
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText
            )

            // Header preview card
            Surface(
                shape = RoundedCornerShape(AppRadii.FileRow),
                color = SecondarySurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.Component),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Component)
                ) {
                    SvgThumbnail(uriString = file.uriString, size = 52.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = file.displayName,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = SvgFormatters.formatFileSize(file.sizeBytes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }
                    if (state.isLoadingMetadata) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = LimeAccent
                        )
                    }
                }
            }

            // Metadata rows
            val resolvedWidth = meta?.displayWidth ?: file.svgWidth
            val resolvedHeight = meta?.displayHeight ?: file.svgHeight
            val resolvedViewBox = meta?.viewBoxText ?: file.viewBox
            val resolvedElements = meta?.elementCount ?: file.elementCount

            Surface(
                shape = RoundedCornerShape(AppRadii.FileRow),
                color = SecondarySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    InfoRow(
                        label = stringResource(R.string.info_file_type),
                        value = file.mimeType.ifBlank { "image/svg+xml" }
                    )
                    InfoDivider()
                    InfoRow(
                        label = stringResource(R.string.info_dimensions),
                        value = SvgFormatters.formatDimensions(resolvedWidth, resolvedHeight)
                    )
                    InfoDivider()
                    InfoRow(
                        label = stringResource(R.string.info_viewbox),
                        value = resolvedViewBox ?: stringResource(R.string.info_not_specified)
                    )
                    if (meta != null) {
                        InfoDivider()
                        InfoRow(
                            label = stringResource(R.string.info_animation),
                            value = stringResource(
                                if (meta.isAnimated) R.string.animated_badge else R.string.static_label
                            )
                        )
                    }
                    val aspectRatio = meta?.aspectRatioText
                    if (!aspectRatio.isNullOrBlank()) {
                        InfoDivider()
                        InfoRow(
                            label = stringResource(R.string.info_aspect_ratio),
                            value = aspectRatio
                        )
                    }
                    if (resolvedElements > 0) {
                        InfoDivider()
                        InfoRow(
                            label = stringResource(R.string.info_elements),
                            value = resolvedElements.toString()
                        )
                    }
                    if (!file.folderName.isNullOrBlank()) {
                        InfoDivider()
                        InfoRow(
                            label = stringResource(R.string.info_folder),
                            value = file.folderName
                        )
                    }
                    if (file.lastModified > 0L) {
                        InfoDivider()
                        InfoRow(
                            label = stringResource(R.string.info_modified),
                            value = SvgFormatters.formatDate(file.lastModified)
                        )
                    }
                }
            }

            // Privacy badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.info_security_value),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.Standard, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Standard),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = PrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(
        color = DividerColor.copy(alpha = 0.55f),
        modifier = Modifier.padding(horizontal = AppSpacing.Standard)
    )
}
