package com.svgv.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.data.model.FilterCategory
import com.svgv.app.data.model.SortOption
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.ui.HomeUiState
import com.svgv.app.ui.components.EmptyStateView
import com.svgv.app.ui.components.FilterChipRow
import com.svgv.app.ui.components.FloatingActionMenu
import com.svgv.app.ui.components.FolderCard
import com.svgv.app.ui.components.SvgFileRow
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.LimeAccentMuted
import com.svgv.app.ui.theme.MainBackground
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSearchClick: () -> Unit,
    onOpenSvgPicker: () -> Unit,
    onAddFolderPicker: () -> Unit,
    onSelectFilter: (FilterCategory) -> Unit,
    onSelectFolder: (String?) -> Unit,
    onUnlinkFolder: (String) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onRefreshFolders: () -> Unit,
    onOpenFile: (SvgUiFile) -> Unit,
    onToggleFavorite: (SvgUiFile) -> Unit,
    onShareFile: (SvgUiFile) -> Unit,
    onShowFileInfo: (SvgUiFile) -> Unit,
    onRemoveFile: (SvgUiFile) -> Unit,
    onSetAboutDialogVisible: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var fabExpanded by remember { mutableStateOf(false) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MainBackground,
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Compact Top App Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(
                            start = AppSpacing.Standard,
                            end = AppSpacing.Compact,
                            top = AppSpacing.Compact,
                            bottom = AppSpacing.Tiny
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Component)
                ) {
                    AppBrandMark(modifier = Modifier.size(30.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitleText = when {
                            state.selectedFolderName != null -> state.selectedFolderName
                            state.allFiles.isNotEmpty() -> {
                                val countLabel = if (state.allFiles.size == 1) {
                                    stringResource(R.string.svg_count_singular, state.allFiles.size)
                                } else {
                                    stringResource(R.string.svg_count_plural, state.allFiles.size)
                                }
                                "${stringResource(R.string.all_files)} • $countLabel"
                            }
                            else -> stringResource(R.string.all_files)
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.selectedFolderName != null) LimeAccent else SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SecondarySurface,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.search_title),
                                    tint = PrimaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { topMenuExpanded = true },
                            modifier = Modifier.testTag("home_overflow_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.action_more_options),
                                tint = SecondaryText
                            )
                        }

                        DropdownMenu(
                            expanded = topMenuExpanded,
                            onDismissRequest = { topMenuExpanded = false },
                            containerColor = ElevatedSurface,
                            shape = RoundedCornerShape(AppRadii.Menu)
                        ) {
                            if (state.folders.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.refresh_folders),
                                            color = PrimaryText
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            tint = PrimaryText
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        onRefreshFolders()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.about_app),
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
                                onClick = {
                                    topMenuExpanded = false
                                    onSetAboutDialogVisible(true)
                                }
                            )
                        }
                    }
                }

                // Subtle loading bar when refreshing SAF folders
                AnimatedVisibility(visible = state.isRefreshing) {
                    LinearProgressIndicator(
                        color = LimeAccent,
                        trackColor = SecondarySurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(AppSpacing.Compact))

                // Category filter chips
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    FilterChipRow(
                        selectedFilter = state.selectedFilter,
                        onSelectFilter = onSelectFilter
                    )
                }

                Spacer(modifier = Modifier.height(AppSpacing.Compact))

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    val folderColumns = when {
                        maxWidth >= 680.dp -> 4
                        maxWidth >= 500.dp -> 3
                        else -> 2
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("home_file_list"),
                        contentPadding = PaddingValues(
                            start = AppSpacing.Standard,
                            end = AppSpacing.Standard,
                            top = AppSpacing.Compact,
                            bottom = 104.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
                    ) {
                        // Folders Grid (only shown when user has linked SAF folders)
                        if (state.folders.isNotEmpty() && state.selectedFilter == FilterCategory.ALL) {
                            item(key = "folders_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = AppSpacing.Tiny, bottom = AppSpacing.Tiny),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.folders_section),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText
                                    )
                                    if (state.selectedFolderUri != null) {
                                        Surface(
                                            onClick = { onSelectFolder(null) },
                                            shape = RoundedCornerShape(AppRadii.Pill),
                                            color = LimeAccentMuted,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.clear_folder_filter),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LimeAccent
                                                )
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = stringResource(R.string.clear_folder_filter),
                                                    tint = LimeAccent,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val folderRows = state.folders.chunked(folderColumns)
                            itemsIndexed(
                                items = folderRows,
                                key = { _, row -> "folder_row_${row.first().folderUriString}" }
                            ) { _, rowItems ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem(
                                            fadeInSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
                                            fadeOutSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS),
                                            placementSpec = AppMotion.springSnappy()
                                        ),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Component)
                                ) {
                                    rowItems.forEach { folder ->
                                        FolderCard(
                                            folder = folder,
                                            isSelected = state.selectedFolderUri == folder.folderUriString,
                                            onClick = { onSelectFolder(folder.folderUriString) },
                                            onUnlink = { onUnlinkFolder(folder.folderUriString) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(folderColumns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            item(key = "section_gap") {
                                Spacer(modifier = Modifier.height(AppSpacing.Compact))
                            }
                        }

                        // Files section header + sort dropdown
                        if (state.filteredFiles.isNotEmpty()) {
                            item(key = "files_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = AppSpacing.Tiny, bottom = AppSpacing.Tiny),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val sectionTitle = when {
                                        state.selectedFolderName != null -> state.selectedFolderName
                                        state.selectedFilter == FilterCategory.RECENT -> stringResource(R.string.recent)
                                        state.selectedFilter == FilterCategory.FAVORITES -> stringResource(R.string.favorites)
                                        else -> stringResource(R.string.files_section)
                                    }
                                    Text(
                                        text = sectionTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (state.selectedFilter != FilterCategory.RECENT) {
                                        Box {
                                            Surface(
                                                onClick = { sortMenuExpanded = true },
                                                shape = RoundedCornerShape(AppRadii.Pill),
                                                color = SecondarySurface,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("sort_menu_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                                        contentDescription = stringResource(R.string.sort_label),
                                                        tint = SecondaryText,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = sortLabel(state.sortOption),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SecondaryText
                                                    )
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = sortMenuExpanded,
                                                onDismissRequest = { sortMenuExpanded = false },
                                                containerColor = ElevatedSurface,
                                                shape = RoundedCornerShape(AppRadii.Menu)
                                            ) {
                                                SortOption.entries.forEach { option ->
                                                    val isCurrent = option == state.sortOption
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = sortLabel(option),
                                                                color = if (isCurrent) LimeAccent else PrimaryText,
                                                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                                                            )
                                                        },
                                                        onClick = {
                                                            sortMenuExpanded = false
                                                            onSelectSort(option)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // SVG file rows or empty state
                        if (state.filteredFiles.isEmpty()) {
                            item(key = "empty_state") {
                                AnimatedContent(
                                    targetState = state.selectedFilter,
                                    transitionSpec = {
                                        fadeIn(tween(AppMotion.COMPONENT_TRANSITION_MS)) togetherWith
                                            fadeOut(tween(AppMotion.ICON_TRANSITION_MS))
                                    },
                                    label = "home_empty_state"
                                ) { filter ->
                                    when (filter) {
                                        FilterCategory.ALL -> {
                                            val folderName = state.selectedFolderName
                                            if (folderName != null) {
                                                EmptyStateView(
                                                    title = stringResource(R.string.folder_empty, folderName),
                                                    subtitle = stringResource(R.string.no_files_subtitle),
                                                    primaryActionLabel = stringResource(R.string.clear_folder_filter),
                                                    onPrimaryAction = { onSelectFolder(null) },
                                                    modifier = Modifier.padding(top = AppSpacing.Major)
                                                )
                                            } else {
                                                EmptyStateView(
                                                    title = stringResource(R.string.no_files_title),
                                                    subtitle = stringResource(R.string.no_files_subtitle),
                                                    primaryActionLabel = stringResource(R.string.open_svg),
                                                    onPrimaryAction = onOpenSvgPicker,
                                                    secondaryActionLabel = stringResource(R.string.add_folder),
                                                    onSecondaryAction = onAddFolderPicker,
                                                    modifier = Modifier.padding(top = AppSpacing.Major)
                                                )
                                            }
                                        }

                                        FilterCategory.RECENT -> EmptyStateView(
                                            title = stringResource(R.string.no_recent_title),
                                            subtitle = stringResource(R.string.no_recent_subtitle),
                                            primaryActionLabel = stringResource(R.string.open_svg),
                                            onPrimaryAction = onOpenSvgPicker,
                                            modifier = Modifier.padding(top = AppSpacing.Major)
                                        )

                                        FilterCategory.FAVORITES -> EmptyStateView(
                                            title = stringResource(R.string.no_favorites_title),
                                            subtitle = stringResource(R.string.no_favorites_subtitle),
                                            modifier = Modifier.padding(top = AppSpacing.Major)
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = state.filteredFiles,
                                key = { _, file -> file.uriString }
                            ) { _, file ->
                                SvgFileRow(
                                    file = file,
                                    onOpen = { onOpenFile(file) },
                                    onToggleFavorite = { onToggleFavorite(file) },
                                    onShare = { onShareFile(file) },
                                    onShowInfo = { onShowFileInfo(file) },
                                    onRemove = { onRemoveFile(file) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
                                        fadeOutSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS),
                                        placementSpec = AppMotion.springSnappy()
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Floating radial action menu
            FloatingActionMenu(
                expanded = fabExpanded,
                onToggle = { fabExpanded = !fabExpanded },
                onDismiss = { fabExpanded = false },
                onOpenSvg = onOpenSvgPicker,
                onAddFolder = onAddFolderPicker
            )
        }
    }

    if (state.showAboutDialog) {
        AlertDialog(
            onDismissRequest = { onSetAboutDialogVisible(false) },
            containerColor = ElevatedSurface,
            titleContentColor = PrimaryText,
            textContentColor = SecondaryText,
            shape = RoundedCornerShape(AppRadii.BottomSheet),
            title = {
                Text(
                    text = stringResource(R.string.about_app),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.about_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { onSetAboutDialogVisible(false) }) {
                    Text(
                        text = stringResource(R.string.ok),
                        color = LimeAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

@Composable
private fun sortLabel(option: SortOption): String {
    return when (option) {
        SortOption.RECENT -> stringResource(R.string.sort_recent)
        SortOption.NAME -> stringResource(R.string.sort_name)
        SortOption.SIZE -> stringResource(R.string.sort_size)
        SortOption.MODIFIED -> stringResource(R.string.sort_date)
    }
}

@Composable
private fun AppBrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.4f

        val diamond = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        drawPath(
            path = diamond,
            color = LimeAccent,
            style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round)
        )
        val ribbon = Path().apply {
            moveTo(cx - r * 0.55f, cy + r * 0.35f)
            cubicTo(
                cx - r * 0.15f, cy - r * 0.35f,
                cx + r * 0.25f, cy + r * 0.3f,
                cx + r * 0.55f, cy - r * 0.35f
            )
        }
        drawPath(
            path = ribbon,
            color = PrimaryText,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(color = PrimaryText, radius = 2.2.dp.toPx(), center = Offset(cx - r * 0.55f, cy + r * 0.35f))
        drawCircle(color = PrimaryText, radius = 2.2.dp.toPx(), center = Offset(cx + r * 0.55f, cy - r * 0.35f))
    }
}
