package com.svgv.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.svgv.app.data.model.FilterCategory
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.data.model.SvgUiFolder
import com.svgv.app.ui.HomeUiState
import com.svgv.app.ui.SearchUiState
import com.svgv.app.ui.screens.HomeScreen
import com.svgv.app.ui.screens.SearchScreen
import com.svgv.app.ui.theme.SvgViewerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SvgViewerUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `home empty state shows actions and expands floating menu`() {
        var openClicked = false
        var selectedFilter = FilterCategory.ALL

        composeRule.setContent {
            SvgViewerTheme {
                HomeScreen(
                    state = HomeUiState(),
                    onSearchClick = {},
                    onOpenSvgPicker = { openClicked = true },
                    onAddFolderPicker = {},
                    onSelectFilter = { selectedFilter = it },
                    onSelectFolder = {},
                    onUnlinkFolder = {},
                    onSelectSort = {},
                    onRefreshFolders = {},
                    onOpenFile = {},
                    onToggleFavorite = {},
                    onShareFile = {},
                    onShowFileInfo = {},
                    onRemoveFile = {},
                    onSetAboutDialogVisible = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("No SVG files yet").assertIsDisplayed()
        composeRule.onNodeWithTag("empty_state_primary_action").performClick()
        assertTrue(openClicked)

        composeRule.onNodeWithTag("filter_chip_favorites").performClick()
        assertEquals(FilterCategory.FAVORITES, selectedFilter)

        composeRule.onNodeWithTag("main_fab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fab_action_open_svg").assertIsDisplayed()
        composeRule.onNodeWithTag("fab_action_add_folder").assertIsDisplayed()
    }

    @Test
    fun `home displays folder cards and svg file rows`() {
        val folders = listOf(
            SvgUiFolder("content://folder/icons", "Icons", 12, 1000L),
            SvgUiFolder("content://folder/logos", "Logos", 4, 2000L)
        )
        val files = listOf(
            SvgUiFile(
                uriString = "content://file/brand.svg",
                displayName = "brand.svg",
                folderName = "Logos",
                folderUriString = "content://folder/logos",
                sizeBytes = 3420L,
                lastModified = 1700000000000L,
                lastOpenedAt = 1700000005000L,
                isFavorite = true,
                svgWidth = 128f,
                svgHeight = 128f,
                viewBox = "0 0 128 128",
                mimeType = "image/svg+xml",
                elementCount = 6
            )
        )

        composeRule.setContent {
            SvgViewerTheme {
                HomeScreen(
                    state = HomeUiState(
                        allFiles = files,
                        filteredFiles = files,
                        folders = folders
                    ),
                    onSearchClick = {},
                    onOpenSvgPicker = {},
                    onAddFolderPicker = {},
                    onSelectFilter = {},
                    onSelectFolder = {},
                    onUnlinkFolder = {},
                    onSelectSort = {},
                    onRefreshFolders = {},
                    onOpenFile = {},
                    onToggleFavorite = {},
                    onShareFile = {},
                    onShowFileInfo = {},
                    onRemoveFile = {},
                    onSetAboutDialogVisible = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("folder_card_Icons").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_card_Logos").assertIsDisplayed()
        composeRule.onNodeWithTag("svg_file_row_brand.svg").assertIsDisplayed()
    }

    @Test
    fun `search displays matching count and clear button`() {
        var cleared = false
        val file = SvgUiFile(
            uriString = "content://file/arrow.svg",
            displayName = "arrow.svg",
            folderName = "Icons",
            folderUriString = null,
            sizeBytes = 512L,
            lastModified = 1700000000000L,
            lastOpenedAt = 1700000000000L,
            isFavorite = false,
            svgWidth = 24f,
            svgHeight = 24f,
            viewBox = "0 0 24 24",
            mimeType = "image/svg+xml",
            elementCount = 1
        )

        composeRule.setContent {
            SvgViewerTheme {
                SearchScreen(
                    state = SearchUiState(query = "arrow", results = listOf(file), totalLibraryCount = 1),
                    onQueryChange = {},
                    onClearQuery = { cleared = true },
                    onBack = {},
                    onOpenSvgPicker = {},
                    onOpenFile = {},
                    onToggleFavorite = {},
                    onShareFile = {},
                    onShowFileInfo = {},
                    onRemoveFile = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("1 result").assertIsDisplayed()
        composeRule.onNodeWithTag("svg_file_row_arrow.svg").assertIsDisplayed()
        composeRule.onNodeWithTag("search_clear_button").performClick()
        assertTrue(cleared)
    }
}
