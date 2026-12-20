package com.svgv.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.svgv.app.ui.SvgViewerViewModel
import com.svgv.app.ui.components.FileInfoBottomSheet
import com.svgv.app.ui.screens.HomeScreen
import com.svgv.app.ui.screens.SearchScreen
import com.svgv.app.ui.screens.SvgViewerScreen
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.MainBackground
import com.svgv.app.ui.theme.PrimaryText

object SvgRoutes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val VIEWER = "viewer"
}

@Composable
fun SvgViewerApp(
    viewModel: SvgViewerViewModel,
    onLaunchSvgPicker: () -> Unit,
    onLaunchFolderPicker: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val viewerState by viewModel.viewerState.collectAsStateWithLifecycle()
    val infoSheetState by viewModel.infoSheetState.collectAsStateWithLifecycle()
    val openViewerPending by viewModel.openViewerPending.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(openViewerPending) {
        if (openViewerPending) {
            viewModel.consumeOpenViewerPending()
            if (navController.currentDestination?.route != SvgRoutes.VIEWER) {
                navController.navigate(SvgRoutes.VIEWER) {
                    launchSingleTop = true
                }
            }
        }
    }

    val currentBackStack by navController.currentBackStackEntryAsState()
    val isHome = currentBackStack?.destination?.route == SvgRoutes.HOME

    Scaffold(
        containerColor = MainBackground,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ElevatedSurface,
                    contentColor = PrimaryText,
                    actionColor = LimeAccent,
                    shape = RoundedCornerShape(AppRadii.FileRow),
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (isHome) 88.dp else 16.dp
                    )
                )
            }
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = SvgRoutes.HOME,
                enterTransition = {
                    fadeIn(AppMotion.screenTween()) +
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = AppMotion.screenTween(),
                            initialOffset = { it / 8 }
                        )
                },
                exitTransition = {
                    fadeOut(AppMotion.screenTween()) +
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = AppMotion.screenTween(),
                            targetOffset = { it / 12 }
                        )
                },
                popEnterTransition = {
                    fadeIn(AppMotion.screenTween()) +
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = AppMotion.screenTween(),
                            initialOffset = { it / 12 }
                        )
                },
                popExitTransition = {
                    fadeOut(AppMotion.screenTween()) +
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = AppMotion.screenTween(),
                            targetOffset = { it / 8 }
                        )
                }
            ) {
                composable(SvgRoutes.HOME) {
                    HomeScreen(
                        state = homeState,
                        onSearchClick = {
                            navController.navigate(SvgRoutes.SEARCH) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSvgPicker = onLaunchSvgPicker,
                        onAddFolderPicker = onLaunchFolderPicker,
                        onSelectFilter = viewModel::selectFilter,
                        onSelectFolder = viewModel::selectFolder,
                        onUnlinkFolder = viewModel::unlinkFolder,
                        onSelectSort = viewModel::setSortOption,
                        onRefreshFolders = viewModel::refreshFolders,
                        onOpenFile = viewModel::openExistingFile,
                        onToggleFavorite = { viewModel.toggleFavorite(it.uriString) },
                        onShareFile = viewModel::shareFile,
                        onShowFileInfo = viewModel::showFileInfo,
                        onRemoveFile = { viewModel.removeFileFromLibrary(it.uriString) },
                        onSetAboutDialogVisible = viewModel::setAboutDialogVisible
                    )
                }

                composable(SvgRoutes.SEARCH) {
                    SearchScreen(
                        state = searchState,
                        onQueryChange = viewModel::updateSearchQuery,
                        onClearQuery = viewModel::clearSearchQuery,
                        onBack = { navController.popBackStack() },
                        onOpenSvgPicker = onLaunchSvgPicker,
                        onOpenFile = viewModel::openExistingFile,
                        onToggleFavorite = { viewModel.toggleFavorite(it.uriString) },
                        onShareFile = viewModel::shareFile,
                        onShowFileInfo = viewModel::showFileInfo,
                        onRemoveFile = { viewModel.removeFileFromLibrary(it.uriString) }
                    )
                }

                composable(SvgRoutes.VIEWER) {
                    SvgViewerScreen(
                        state = viewerState,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = {
                            viewerState.activeFile?.let { viewModel.toggleFavorite(it.uriString) }
                        },
                        onShare = {
                            viewerState.activeFile?.let { viewModel.shareFile(it) }
                        },
                        onShowInfo = {
                            viewerState.activeFile?.let { viewModel.showFileInfo(it) }
                        },
                        onSetBackground = viewModel::setCanvasBackground,
                        onToggleBackground = viewModel::toggleCanvasBackground,
                        onToggleControls = viewModel::toggleViewerControls,
                        onToggleAnimationPlaying = viewModel::toggleAnimationPlaying,
                        onRetry = viewModel::retryActiveFile,
                        onReopenPicker = onLaunchSvgPicker
                    )
                }
            }
        }

        val sheetState = infoSheetState
        if (sheetState != null) {
            FileInfoBottomSheet(
                state = sheetState,
                onDismiss = viewModel::dismissFileInfo
            )
        }
    }
}
