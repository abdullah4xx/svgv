package com.svgv.app.data.repository

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.svgv.app.data.db.SvgDao
import com.svgv.app.data.db.SvgFileEntity
import com.svgv.app.data.db.SvgFolderEntity
import com.svgv.app.data.model.SvgLoadResult
import com.svgv.app.data.model.SvgUiFile
import com.svgv.app.data.model.SvgUiFolder
import com.svgv.app.svg.SvgEngine
import com.svgv.app.svg.SvgThumbnailCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Coordinates local Room storage and Android Storage Access Framework (SAF).
 * Never requests broad storage permissions and never scans the entire device.
 */
class SvgLibraryRepository(
    private val context: Context,
    private val svgDao: SvgDao
) {
    private val contentResolver: ContentResolver = context.contentResolver

    val filesFlow: Flow<List<SvgUiFile>> = svgDao.observeAllFiles().map { list ->
        list.map { it.toUiModel() }
    }

    val foldersFlow: Flow<List<SvgUiFolder>> = svgDao.observeAllFolders().map { list ->
        list.map { it.toUiModel() }
    }

    suspend fun recordOpenedUri(uri: Uri, persistPermission: Boolean = true): Pair<SvgUiFile, SvgLoadResult?> =
        withContext(Dispatchers.IO) {
            if (persistPermission) {
                tryPersistReadPermission(uri)
            }
            val uriString = uri.toString()
            val existing = svgDao.getFileByUri(uriString)
            val meta = queryBasicFileMeta(uri)
            val now = System.currentTimeMillis()

            val parsed = try {
                SvgEngine.loadFromUri(contentResolver, uri)
            } catch (_: Throwable) {
                null
            }
            val svgMeta = (parsed as? SvgLoadResult.Success)?.metadata

            val entity = SvgFileEntity(
                uriString = uriString,
                displayName = meta.displayName.ifBlank { existing?.displayName ?: fallbackFileName(uri) },
                folderName = existing?.folderName ?: extractFolderHint(uri),
                folderUriString = existing?.folderUriString,
                sizeBytes = if (meta.sizeBytes > 0L) meta.sizeBytes else existing?.sizeBytes ?: 0L,
                lastModified = if (meta.lastModified > 0L) meta.lastModified else existing?.lastModified ?: now,
                lastOpenedAt = now,
                isFavorite = existing?.isFavorite ?: false,
                svgWidth = svgMeta?.displayWidth ?: existing?.svgWidth,
                svgHeight = svgMeta?.displayHeight ?: existing?.svgHeight,
                viewBox = svgMeta?.viewBoxText ?: existing?.viewBox,
                mimeType = meta.mimeType.ifBlank { existing?.mimeType ?: "image/svg+xml" },
                elementCount = svgMeta?.elementCount ?: existing?.elementCount ?: 0,
                addedAt = existing?.addedAt ?: now
            )
            svgDao.upsertFile(entity)
            entity.toUiModel() to parsed
        }

    suspend fun linkAndScanFolder(treeUri: Uri): Pair<String, Int> = withContext(Dispatchers.IO) {
        tryPersistReadPermission(treeUri)
        val folderName = resolveFolderDisplayName(treeUri)
        val folderUriString = treeUri.toString()

        val found = scanTreeForSvgs(treeUri, maxDepth = 3, maxFiles = 300)
        val now = System.currentTimeMillis()
        upsertScannedFiles(found, folderName, folderUriString, now)

        svgDao.upsertFolder(
            SvgFolderEntity(
                folderUriString = folderUriString,
                displayName = folderName,
                svgCount = found.size,
                addedAt = svgDao.getFolderByUri(folderUriString)?.addedAt ?: now
            )
        )
        folderName to found.size
    }

    suspend fun refreshAllFolders(): Unit = withContext(Dispatchers.IO) {
        val folders = svgDao.getAllFoldersOnce()
        for (folder in folders) {
            try {
                val treeUri = Uri.parse(folder.folderUriString)
                val found = scanTreeForSvgs(treeUri, maxDepth = 3, maxFiles = 300)
                val foundUris = found.map { it.uriString }.toSet()
                val existingInFolder = svgDao.getFilesInFolderOnce(folder.folderUriString)

                // Remove stale unpinned files that no longer exist in the folder
                for (old in existingInFolder) {
                    if (old.uriString !in foundUris && !old.isFavorite && old.lastOpenedAt == 0L) {
                        svgDao.deleteFile(old.uriString)
                        SvgThumbnailCache.invalidate(old.uriString)
                    }
                }

                upsertScannedFiles(found, folder.displayName, folder.folderUriString, System.currentTimeMillis())
                svgDao.updateFolderCount(folder.folderUriString, found.size)
            } catch (_: Throwable) {
                // Ignore individual revoked folders without crashing refresh
            }
        }
    }

    private suspend fun upsertScannedFiles(
        found: List<ScannedSvg>,
        folderName: String,
        folderUriString: String,
        now: Long
    ) {
        if (found.isEmpty()) return
        val toUpsert = found.map { item ->
            val existing = svgDao.getFileByUri(item.uriString)
            SvgFileEntity(
                uriString = item.uriString,
                displayName = item.displayName,
                folderName = folderName,
                folderUriString = folderUriString,
                sizeBytes = if (item.sizeBytes > 0L) item.sizeBytes else existing?.sizeBytes ?: 0L,
                lastModified = if (item.lastModified > 0L) item.lastModified else existing?.lastModified ?: 0L,
                lastOpenedAt = existing?.lastOpenedAt ?: 0L,
                isFavorite = existing?.isFavorite ?: false,
                svgWidth = existing?.svgWidth,
                svgHeight = existing?.svgHeight,
                viewBox = existing?.viewBox,
                mimeType = item.mimeType,
                elementCount = existing?.elementCount ?: 0,
                addedAt = existing?.addedAt ?: now
            )
        }
        svgDao.upsertFiles(toUpsert)
    }

    suspend fun toggleFavorite(uriString: String): Boolean = withContext(Dispatchers.IO) {
        val current = svgDao.getFileByUri(uriString)?.isFavorite ?: false
        val next = !current
        svgDao.setFavorite(uriString, next)
        next
    }

    suspend fun markOpened(uriString: String) = withContext(Dispatchers.IO) {
        svgDao.updateLastOpened(uriString, System.currentTimeMillis())
    }

    suspend fun updateSvgMetadata(
        uriString: String,
        width: Float?,
        height: Float?,
        viewBox: String?,
        elementCount: Int,
        sizeBytes: Long
    ) = withContext(Dispatchers.IO) {
        svgDao.updateMetadata(uriString, width, height, viewBox, elementCount, sizeBytes)
    }

    suspend fun removeFileFromLibrary(uriString: String) = withContext(Dispatchers.IO) {
        val existing = svgDao.getFileByUri(uriString)
        svgDao.deleteFile(uriString)
        SvgThumbnailCache.invalidate(uriString)
        val folderUri = existing?.folderUriString
        if (folderUri != null) {
            val remaining = svgDao.getFilesInFolderOnce(folderUri).size
            svgDao.updateFolderCount(folderUri, remaining)
        }
    }

    suspend fun unlinkFolder(folderUriString: String) = withContext(Dispatchers.IO) {
        svgDao.deleteUnpinnedFilesInFolder(folderUriString)
        svgDao.deleteFolder(folderUriString)
    }

    suspend fun getFileByUri(uriString: String): SvgUiFile? = withContext(Dispatchers.IO) {
        svgDao.getFileByUri(uriString)?.toUiModel()
    }

    private fun tryPersistReadPermission(uri: Uri) {
        if (uri.scheme != ContentResolver.SCHEME_CONTENT) return
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Transient content URIs (e.g. from ACTION_VIEW/ACTION_SEND) may not support persistable grants
        } catch (_: IllegalArgumentException) {
            // Ignore providers without persistable grants
        }
    }

    private data class BasicMeta(
        val displayName: String,
        val sizeBytes: Long,
        val lastModified: Long,
        val mimeType: String
    )

    private data class ScannedSvg(
        val uriString: String,
        val displayName: String,
        val sizeBytes: Long,
        val lastModified: Long,
        val mimeType: String
    )

    private fun queryBasicFileMeta(uri: Uri): BasicMeta {
        var name = ""
        var size = 0L
        var modified = 0L
        val resolvedMime = try {
            contentResolver.getType(uri)
        } catch (_: Throwable) {
            null
        } ?: "image/svg+xml"

        try {
            val projection = arrayOf(
                OpenableColumns.DISPLAY_NAME,
                OpenableColumns.SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                    if (modIdx >= 0 && !cursor.isNull(modIdx)) modified = cursor.getLong(modIdx)
                }
            }
        } catch (_: Throwable) {
            // Some third-party providers reject extra columns; retry with minimal projection
            try {
                contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                    }
                }
            } catch (_: Throwable) {
                // Keep fallback defaults
            }
        }

        if (size <= 0L && uri.scheme == ContentResolver.SCHEME_FILE) {
            try {
                uri.path?.let { path ->
                    val file = java.io.File(path)
                    if (file.exists()) {
                        size = file.length()
                        modified = file.lastModified()
                        if (name.isBlank()) name = file.name
                    }
                }
            } catch (_: Throwable) {
            }
        }

        return BasicMeta(
            displayName = name.ifBlank { fallbackFileName(uri) },
            sizeBytes = size,
            lastModified = modified,
            mimeType = resolvedMime
        )
    }

    private fun resolveFolderDisplayName(treeUri: Uri): String {
        try {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) {
                    val name = cursor.getString(0)
                    if (!name.isNullOrBlank()) return name
                }
            }
            val cleaned = docId.substringAfter(':').substringAfterLast('/')
            if (cleaned.isNotBlank()) return cleaned
        } catch (_: Throwable) {
        }
        return "SVG Folder"
    }

    private fun scanTreeForSvgs(
        treeUri: Uri,
        maxDepth: Int,
        maxFiles: Int
    ): List<ScannedSvg> {
        val results = mutableListOf<ScannedSvg>()
        val rootDocId = try {
            DocumentsContract.getTreeDocumentId(treeUri)
        } catch (_: Throwable) {
            return results
        }
        val queue = ArrayDeque<Pair<String, Int>>()
        queue.add(rootDocId to 0)

        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )

        while (queue.isNotEmpty() && results.size < maxFiles) {
            val (parentDocId, depth) = queue.removeFirst()
            val childrenUri = try {
                DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            } catch (_: Throwable) {
                continue
            }

            try {
                contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                    while (cursor.moveToNext() && results.size < maxFiles) {
                        val docId = if (idIdx >= 0 && !cursor.isNull(idIdx)) cursor.getString(idIdx) else continue
                        val displayName = if (nameIdx >= 0 && !cursor.isNull(nameIdx)) cursor.getString(nameIdx) else continue
                        val mime = if (mimeIdx >= 0 && !cursor.isNull(mimeIdx)) cursor.getString(mimeIdx) else ""
                        val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                        val mod = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L

                        // Skip hidden directories/files
                        if (displayName.startsWith(".")) continue

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            if (depth < maxDepth) {
                                queue.add(docId to (depth + 1))
                            }
                        } else if (isSvgCandidate(displayName, mime)) {
                            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                            results.add(
                                ScannedSvg(
                                    uriString = docUri.toString(),
                                    displayName = displayName,
                                    sizeBytes = size,
                                    lastModified = mod,
                                    mimeType = mime.ifBlank { "image/svg+xml" }
                                )
                            )
                        }
                    }
                }
            } catch (_: Throwable) {
                // Skip unreadable directory without failing the rest of the scan
            }
        }
        return results
    }

    private fun isSvgCandidate(displayName: String, mimeType: String): Boolean {
        return mimeType.equals("image/svg+xml", ignoreCase = true) ||
            displayName.endsWith(".svg", ignoreCase = true)
    }

    private fun extractFolderHint(uri: Uri): String? {
        val lastSeg = uri.lastPathSegment ?: return null
        val path = lastSeg.substringAfter(':')
        val parent = path.substringBeforeLast('/', missingDelimiterValue = "")
        return parent.substringAfterLast('/').takeIf { it.isNotBlank() }
    }

    private fun fallbackFileName(uri: Uri): String {
        val seg = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')
        return when {
            seg.isNullOrBlank() -> "vector.svg"
            seg.endsWith(".svg", ignoreCase = true) -> seg
            else -> "$seg.svg"
        }
    }

    private fun SvgFileEntity.toUiModel(): SvgUiFile = SvgUiFile(
        uriString = uriString,
        displayName = displayName,
        folderName = folderName,
        folderUriString = folderUriString,
        sizeBytes = sizeBytes,
        lastModified = lastModified,
        lastOpenedAt = lastOpenedAt,
        isFavorite = isFavorite,
        svgWidth = svgWidth,
        svgHeight = svgHeight,
        viewBox = viewBox,
        mimeType = mimeType,
        elementCount = elementCount
    )

    private fun SvgFolderEntity.toUiModel(): SvgUiFolder = SvgUiFolder(
        folderUriString = folderUriString,
        displayName = displayName,
        svgCount = svgCount,
        addedAt = addedAt
    )
}
