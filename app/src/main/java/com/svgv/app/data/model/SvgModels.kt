package com.svgv.app.data.model

import com.caverock.androidsvg.SVG

enum class FilterCategory {
    ALL,
    RECENT,
    FAVORITES
}

enum class SortOption {
    RECENT,
    NAME,
    SIZE,
    MODIFIED
}

enum class CanvasBackground {
    DARK,
    CHECKERBOARD
}

data class SvgMetadata(
    val displayWidth: Float? = null,
    val displayHeight: Float? = null,
    val viewBoxText: String? = null,
    val aspectRatioText: String? = null,
    val mimeType: String = "image/svg+xml",
    val elementCount: Int = 0,
    val hasWarnings: Boolean = false,
    val warningMessage: String? = null,
    val hasComplexMasksOrClips: Boolean = false,
    val isAnimated: Boolean = false
)

sealed interface SvgLoadError {
    data object FileTooLarge : SvgLoadError
    data object EmptyFile : SvgLoadError
    data object PermissionLost : SvgLoadError
    data class Malformed(val details: String? = null) : SvgLoadError
    data class Unknown(val details: String? = null) : SvgLoadError
}

sealed interface SvgLoadResult {
    data class Success(
        val svg: SVG,
        val metadata: SvgMetadata,
        val intrinsicWidth: Float,
        val intrinsicHeight: Float,
        val animatedSvgHtml: String? = null
    ) : SvgLoadResult

    data class Error(val reason: SvgLoadError) : SvgLoadResult
}

data class SvgUiFile(
    val uriString: String,
    val displayName: String,
    val folderName: String?,
    val folderUriString: String?,
    val sizeBytes: Long,
    val lastModified: Long,
    val lastOpenedAt: Long,
    val isFavorite: Boolean,
    val svgWidth: Float?,
    val svgHeight: Float?,
    val viewBox: String?,
    val mimeType: String,
    val elementCount: Int
)

data class SvgUiFolder(
    val folderUriString: String,
    val displayName: String,
    val svgCount: Int,
    val addedAt: Long
)
