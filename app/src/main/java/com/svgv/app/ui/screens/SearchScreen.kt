package com.svgv.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.ui.SearchUiState
import com.svgv.app.ui.components.EmptyStateView
import com.svgv.app.ui.components.SvgFileRow
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainBackground
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onBack: () -> Unit,
    onOpenSvgPicker: () -> Unit,
    onOpenFile: (SvgUiFile) -> Unit,
    onToggleFavorite: (SvgUiFile) -> Unit,
    onShareFile: (SvgUiFile) -> Unit,
    onShowFileInfo: (SvgUiFile) -> Unit,
    onRemoveFile: (SvgUiFile) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember { mutableStateOf(false) }

    val searchBorderColor by animateColorAsState(
        targetValue = if (isFocused || state.query.isNotEmpty()) {
            LimeAccent.copy(alpha = 0.55f)
        } else {
            SecondarySurface
        },
        animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
        label = "search_focus_border"
    )

    // Auto-focus search bar only when entering with an empty query
    LaunchedEffect(Unit) {
        if (state.query.isEmpty()) {
            focusRequester.requestFocus()
        }
    }

    Surface(
        color = MainBackground,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            // Rounded matte search header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(
                        start = AppSpacing.Compact,
                        end = AppSpacing.Standard,
                        top = AppSpacing.Compact,
                        bottom = AppSpacing.Compact
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        onBack()
                    },
                    modifier = Modifier.testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = PrimaryText
                    )
                }

                Surface(
                    shape = RoundedCornerShape(AppRadii.SearchBar),
                    color = SecondarySurface,
                    border = BorderStroke(1.dp, searchBorderColor),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = AppSpacing.Standard, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (isFocused || state.query.isNotEmpty()) LimeAccent else SecondaryText,
                            modifier = Modifier.size(19.dp)
                        )

                        BasicTextField(
                            value = state.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = PrimaryText),
                            cursorBrush = SolidColor(LimeAccent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { keyboardController?.hide() }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester)
                                .onFocusChanged { isFocused = it.isFocused }
                                .testTag("search_input"),
                            decorationBox = { innerTextField ->
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.search_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = SecondaryText
                                    )
                                }
                                innerTextField()
                            }
                        )

                        AnimatedVisibility(
                            visible = state.query.isNotEmpty(),
                            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.8f),
                            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.8f)
                        ) {
                            IconButton(
                                onClick = onClearQuery,
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_search),
                                    tint = SecondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Results count indicator
            val isSearching = state.query.isNotBlank()
            if (isSearching || state.results.isNotEmpty()) {
                Text(
                    text = if (isSearching) {
                        if (state.results.size == 1) {
                            stringResource(R.string.results_count_singular, state.results.size)
                        } else {
                            stringResource(R.string.results_count_plural, state.results.size)
                        }
                    } else {
                        stringResource(R.string.recent)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(
                            horizontal = AppSpacing.Standard + 4.dp,
                            vertical = AppSpacing.Tiny
                        )
                        .testTag("search_results_count")
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.Tiny))

            AnimatedContent(
                targetState = Triple(isSearching, state.results.isEmpty(), state.totalLibraryCount == 0),
                transitionSpec = {
                    fadeIn(tween(AppMotion.COMPONENT_TRANSITION_MS)) togetherWith
                        fadeOut(tween(AppMotion.ICON_TRANSITION_MS))
                },
                label = "search_content_state",
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
            ) { (queryActive, isEmpty, libraryEmpty) ->
                if (isEmpty) {
                    if (libraryEmpty && !queryActive) {
                        EmptyStateView(
                            title = stringResource(R.string.search_prompt_title),
                            subtitle = stringResource(R.string.search_prompt_subtitle),
                            primaryActionLabel = stringResource(R.string.open_svg),
                            onPrimaryAction = onOpenSvgPicker,
                            modifier = Modifier.padding(top = AppSpacing.Major)
                        )
                    } else {
                        EmptyStateView(
                            title = stringResource(R.string.no_search_results_title),
                            subtitle = stringResource(R.string.no_search_results_subtitle),
                            primaryActionLabel = stringResource(R.string.open_svg),
                            onPrimaryAction = onOpenSvgPicker,
                            modifier = Modifier.padding(top = AppSpacing.Major)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("search_results_list"),
                        contentPadding = PaddingValues(
                            horizontal = AppSpacing.Standard,
                            vertical = AppSpacing.Compact
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
                    ) {
                        items(
                            items = state.results,
                            key = { it.uriString }
                        ) { file ->
                            SvgFileRow(
                                file = file,
                                onOpen = {
                                    keyboardController?.hide()
                                    onOpenFile(file)
                                },
                                onToggleFavorite = { onToggleFavorite(file) },
                                onShare = { onShareFile(file) },
                                onShowInfo = { onShowFileInfo(file) },
                                onRemove = { onRemoveFile(file) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(AppMotion.COMPONENT_TRANSITION_MS),
                                    fadeOutSpec = tween(AppMotion.ICON_TRANSITION_MS),
                                    placementSpec = AppMotion.springSnappy()
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
