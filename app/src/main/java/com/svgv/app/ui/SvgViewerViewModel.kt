package com.svgv.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.svgv.app.R
import com.caverock.androidsvg.SVG
import com.svgv.app.data.model.CanvasBackground
import com.svgv.app.data.model.FilterCategory
import com.svgv.app.data.model.SortOption
import com.svgv.app.data.model.SvgLoadError
import com.svgv.app.data.model.SvgLoadResult
import com.svgv.app.data.model.SvgMetadata
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.data.model.SvgUiFolder
import com.svgv.app.data.repository.SvgLibraryRepository
import com.svgv.app.svg.SvgEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ViewerLoadState {
    data object Idle : ViewerLoadState
    data object Loading : ViewerLoadState
    data class Ready(
        val svg: SVG,
        val metadata: SvgMetadata,
        val intrinsicWidth: Float,
        val intrinsicHeight: Float,
        val animatedSvgHtml: String? = null
    ) : ViewerLoadState
    data class Failed(val reason: SvgLoadError) : ViewerLoadState
}

data class HomeUiState(
    val allFiles: List<SvgUiFile> = emptyList(),
    val filteredFiles: List<SvgUiFile> = emptyList(),
    val folders: List<SvgUiFolder> = emptyList(),
    val selectedFilter: FilterCategory = FilterCategory.ALL,
    val selectedFolderUri: String? = null,
    val selectedFolderName: String? = null,
    val sortOption: SortOption = SortOption.RECENT,
    val isRefreshing: Boolean = false,
    val showAboutDialog: Boolean = false
)

data class SearchUiState(
    val query: String = "",
    val results: List<SvgUiFile> = emptyList(),
    val totalLibraryCount: Int = 0
)

data class ViewerUiState(
    val activeFile: SvgUiFile? = null,
    val loadState: ViewerLoadState = ViewerLoadState.Idle,
    val canvasBackground: CanvasBackground = CanvasBackground.DARK,
    val showControls: Boolean = true,
    val isAnimationPlaying: Boolean = true
)

data class FileInfoSheetState(
    val file: SvgUiFile,
    val metadata: SvgMetadata? = null,
    val isLoadingMetadata: Boolean = false
)

class SvgViewerViewModel(
    private val app: Application,
    private val repository: SvgLibraryRepository
) : AndroidViewModel(app) {

    private val _selectedFilter = MutableStateFlow(FilterCategory.ALL)
    private val _selectedFolderUri = MutableStateFlow<String?>(null)
    private val _sortOption = MutableStateFlow(SortOption.RECENT)
    private val _isRefreshing = MutableStateFlow(false)
    private val _showAboutDialog = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    private val _viewerState = MutableStateFlow(ViewerUiState())
    val viewerState: StateFlow<ViewerUiState> = _viewerState.asStateFlow()

    private val _infoSheetState = MutableStateFlow<FileInfoSheetState?>(null)
    val infoSheetState: StateFlow<FileInfoSheetState?> = _infoSheetState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _openViewerPending = MutableStateFlow(false)
    val openViewerPending: StateFlow<Boolean> = _openViewerPending.asStateFlow()

    private var activeLoadJob: Job? = null

    val homeState: StateFlow<HomeUiState> = combine(
        repository.filesFlow,
        repository.foldersFlow,
        _selectedFilter,
        _selectedFolderUri,
        _sortOption,
        _isRefreshing,
        _showAboutDialog
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allFiles = values[0] as List<SvgUiFile>
        @Suppress("UNCHECKED_CAST")
        val folders = values[1] as List<SvgUiFolder>
        val filter = values[2] as FilterCategory
        val folderUri = values[3] as String?
        val sort = values[4] as SortOption
        val refreshing = values[5] as Boolean
        val showAbout = values[6] as Boolean

        val selectedFolderName = folders.firstOrNull { it.folderUriString == folderUri }?.displayName

        val baseList = allFiles
            .filter { file ->
                if (folderUri != null) file.folderUriString == folderUri else true
            }
            .filter { file ->
                when (filter) {
                    FilterCategory.ALL -> true
                    FilterCategory.RECENT -> file.lastOpenedAt > 0L
                    FilterCategory.FAVORITES -> file.isFavorite
                }
            }

        val sorted = when (filter) {
            FilterCategory.RECENT -> baseList.sortedByDescending { it.lastOpenedAt }
            else -> sortFiles(baseList, sort)
        }

        // Sync active viewer file favorite status if updated from anywhere
        val currentActive = _viewerState.value.activeFile
        if (currentActive != null) {
            val updated = allFiles.firstOrNull { it.uriString == currentActive.uriString }
            if (updated != null && updated != currentActive) {
                _viewerState.value = _viewerState.value.copy(activeFile = updated)
            }
        }

        HomeUiState(
            allFiles = allFiles,
            filteredFiles = sorted,
            folders = folders,
            selectedFilter = filter,
            selectedFolderUri = folderUri,
            selectedFolderName = selectedFolderName,
            sortOption = sort,
            isRefreshing = refreshing,
            showAboutDialog = showAbout
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    val searchState: StateFlow<SearchUiState> = combine(
        repository.filesFlow,
        _searchQuery
    ) { allFiles, query ->
        val trimmed = query.trim()
        val results = if (trimmed.isEmpty()) {
            allFiles.sortedByDescending { it.lastOpenedAt }.take(12)
        } else {
            allFiles
                .filter { file ->
                    file.displayName.contains(trimmed, ignoreCase = true) ||
                        (file.folderName?.contains(trimmed, ignoreCase = true) == true)
                }
                .sortedWith(
                    compareByDescending<SvgUiFile> {
                        it.displayName.startsWith(trimmed, ignoreCase = true)
                    }.thenBy { it.displayName.lowercase() }
                )
        }
        SearchUiState(
            query = query,
            results = results,
            totalLibraryCount = allFiles.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState()
    )

    fun selectFilter(category: FilterCategory) {
        _selectedFilter.value = category
    }

    fun selectFolder(folderUri: String?) {
        _selectedFolderUri.value = if (_selectedFolderUri.value == folderUri) null else folderUri
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun setAboutDialogVisible(visible: Boolean) {
        _showAboutDialog.value = visible
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearchQuery() {
        _searchQuery.value = ""
    }

    fun consumeOpenViewerPending() {
        _openViewerPending.value = false
    }

    fun openPickedSvg(uri: Uri, persistPermission: Boolean = true) {
        viewModelScope.launch {
            val (file, preloaded) = repository.recordOpenedUri(uri, persistPermission = persistPermission)
            loadViewerFile(file, preloaded = preloaded)
            _openViewerPending.value = true
        }
    }

    fun openExistingFile(file: SvgUiFile) {
        viewModelScope.launch {
            repository.markOpened(file.uriString)
            loadViewerFile(file.copy(lastOpenedAt = System.currentTimeMillis()), preloaded = null)
            _openViewerPending.value = true
        }
    }

    fun retryActiveFile() {
        val current = _viewerState.value.activeFile ?: return
        loadViewerFile(current, preloaded = null)
    }

    private fun loadViewerFile(file: SvgUiFile, preloaded: SvgLoadResult?) {
        activeLoadJob?.cancel()
        _viewerState.value = _viewerState.value.copy(
            activeFile = file,
            loadState = ViewerLoadState.Loading,
            showControls = true,
            isAnimationPlaying = true
        )
        activeLoadJob = viewModelScope.launch {
            val result = preloaded ?: withContext(Dispatchers.IO) {
                SvgEngine.loadFromUri(app.contentResolver, Uri.parse(file.uriString))
            }
            when (result) {
                is SvgLoadResult.Success -> {
                    _viewerState.value = _viewerState.value.copy(
                        loadState = ViewerLoadState.Ready(
                            svg = result.svg,
                            metadata = result.metadata,
                            intrinsicWidth = result.intrinsicWidth,
                            intrinsicHeight = result.intrinsicHeight,
                            animatedSvgHtml = result.animatedSvgHtml
                        )
                    )
                    if (preloaded == null) {
                        repository.updateSvgMetadata(
                            uriString = file.uriString,
                            width = result.metadata.displayWidth,
                            height = result.metadata.displayHeight,
                            viewBox = result.metadata.viewBoxText,
                            elementCount = result.metadata.elementCount,
                            sizeBytes = file.sizeBytes
                        )
                    }
                }

                is SvgLoadResult.Error -> {
                    _viewerState.value = _viewerState.value.copy(
                        loadState = ViewerLoadState.Failed(result.reason)
                    )
                }
            }
        }
    }

    fun linkFolder(treeUri: Uri) {
        viewModelScope.launch {
            _isRefreshing.value = true
            val (folderName, count) = repository.linkAndScanFolder(treeUri)
            _isRefreshing.value = false
            val msg = if (count > 0) {
                app.getString(R.string.folder_linked, folderName, count)
            } else {
                app.getString(R.string.folder_empty, folderName)
            }
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun refreshFolders() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            repository.refreshAllFolders()
            _isRefreshing.value = false
        }
    }

    fun unlinkFolder(folderUriString: String) {
        viewModelScope.launch {
            if (_selectedFolderUri.value == folderUriString) {
                _selectedFolderUri.value = null
            }
            repository.unlinkFolder(folderUriString)
            _snackbarEvents.tryEmit(app.getString(R.string.folder_unlinked))
        }
    }

    fun toggleFavorite(uriString: String) {
        viewModelScope.launch {
            val nowFav = repository.toggleFavorite(uriString)
            val currentViewer = _viewerState.value.activeFile
            if (currentViewer?.uriString == uriString) {
                _viewerState.value = _viewerState.value.copy(
                    activeFile = currentViewer.copy(isFavorite = nowFav)
                )
            }
            val currentInfo = _infoSheetState.value
            if (currentInfo?.file?.uriString == uriString) {
                _infoSheetState.value = currentInfo.copy(
                    file = currentInfo.file.copy(isFavorite = nowFav)
                )
            }
            _snackbarEvents.tryEmit(
                app.getString(
                    if (nowFav) R.string.added_to_favorites else R.string.removed_from_favorites
                )
            )
        }
    }

    fun removeFileFromLibrary(uriString: String) {
        viewModelScope.launch {
            repository.removeFileFromLibrary(uriString)
            _snackbarEvents.tryEmit(app.getString(R.string.removed_from_list))
        }
    }

    fun setCanvasBackground(background: CanvasBackground) {
        _viewerState.value = _viewerState.value.copy(canvasBackground = background)
    }

    fun toggleCanvasBackground() {
        val next = if (_viewerState.value.canvasBackground == CanvasBackground.DARK) {
            CanvasBackground.CHECKERBOARD
        } else {
            CanvasBackground.DARK
        }
        setCanvasBackground(next)
    }

    fun toggleViewerControls() {
        _viewerState.value = _viewerState.value.copy(showControls = !_viewerState.value.showControls)
    }

    fun toggleAnimationPlaying() {
        _viewerState.value = _viewerState.value.copy(
            isAnimationPlaying = !_viewerState.value.isAnimationPlaying
        )
    }

    fun showFileInfo(file: SvgUiFile) {
        val activeReady = _viewerState.value.let { state ->
            if (state.activeFile?.uriString == file.uriString && state.loadState is ViewerLoadState.Ready) {
                state.loadState.metadata
            } else null
        }
        if (activeReady != null) {
            _infoSheetState.value = FileInfoSheetState(file = file, metadata = activeReady, isLoadingMetadata = false)
            return
        }

        _infoSheetState.value = FileInfoSheetState(file = file, metadata = null, isLoadingMetadata = true)
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                SvgEngine.loadFromUri(app.contentResolver, Uri.parse(file.uriString))
            }
            val meta = (loaded as? SvgLoadResult.Success)?.metadata
            if (_infoSheetState.value?.file?.uriString == file.uriString) {
                _infoSheetState.value = FileInfoSheetState(
                    file = file,
                    metadata = meta,
                    isLoadingMetadata = false
                )
                if (meta != null) {
                    repository.updateSvgMetadata(
                        uriString = file.uriString,
                        width = meta.displayWidth,
                        height = meta.displayHeight,
                        viewBox = meta.viewBoxText,
                        elementCount = meta.elementCount,
                        sizeBytes = file.sizeBytes
                    )
                }
            }
        }
    }

    fun dismissFileInfo() {
        _infoSheetState.value = null
    }

    fun shareFile(file: SvgUiFile) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = file.mimeType.ifBlank { "image/svg+xml" }
                putExtra(Intent.EXTRA_STREAM, Uri.parse(file.uriString))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, file.displayName).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(chooser)
        } catch (_: Throwable) {
            _snackbarEvents.tryEmit(app.getString(R.string.error_no_share_app))
        }
    }

    fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val uri: Uri? = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            else -> null
        }
        if (uri != null) {
            openPickedSvg(uri, persistPermission = true)
        }
    }

    private fun sortFiles(files: List<SvgUiFile>, sortOption: SortOption): List<SvgUiFile> {
        return when (sortOption) {
            SortOption.RECENT -> files.sortedWith(
                compareByDescending<SvgUiFile> { it.lastOpenedAt }
                    .thenByDescending { it.lastModified }
            )
            SortOption.NAME -> files.sortedBy { it.displayName.lowercase() }
            SortOption.SIZE -> files.sortedByDescending { it.sizeBytes }
            SortOption.MODIFIED -> files.sortedByDescending { it.lastModified }
        }
    }

    class Factory(
        private val application: Application,
        private val repository: SvgLibraryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SvgViewerViewModel(application, repository) as T
        }
    }
}
