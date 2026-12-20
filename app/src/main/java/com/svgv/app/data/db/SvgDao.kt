package com.svgv.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SvgDao {

    @Query("SELECT * FROM svg_files ORDER BY lastOpenedAt DESC, addedAt DESC")
    fun observeAllFiles(): Flow<List<SvgFileEntity>>

    @Query("SELECT * FROM svg_folders ORDER BY displayName COLLATE NOCASE ASC")
    fun observeAllFolders(): Flow<List<SvgFolderEntity>>

    @Query("SELECT * FROM svg_files WHERE uriString = :uriString LIMIT 1")
    suspend fun getFileByUri(uriString: String): SvgFileEntity?

    @Query("SELECT * FROM svg_folders WHERE folderUriString = :folderUriString LIMIT 1")
    suspend fun getFolderByUri(folderUriString: String): SvgFolderEntity?

    @Query("SELECT * FROM svg_folders")
    suspend fun getAllFoldersOnce(): List<SvgFolderEntity>

    @Query("SELECT * FROM svg_files WHERE folderUriString = :folderUriString")
    suspend fun getFilesInFolderOnce(folderUriString: String): List<SvgFileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFile(file: SvgFileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFiles(files: List<SvgFileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: SvgFolderEntity)

    @Query("UPDATE svg_files SET isFavorite = :isFavorite WHERE uriString = :uriString")
    suspend fun setFavorite(uriString: String, isFavorite: Boolean)

    @Query("UPDATE svg_files SET lastOpenedAt = :timestamp WHERE uriString = :uriString")
    suspend fun updateLastOpened(uriString: String, timestamp: Long)

    @Query(
        "UPDATE svg_files SET svgWidth = :width, svgHeight = :height, viewBox = :viewBox, " +
            "elementCount = :elementCount, sizeBytes = CASE WHEN :sizeBytes > 0 THEN :sizeBytes ELSE sizeBytes END " +
            "WHERE uriString = :uriString"
    )
    suspend fun updateMetadata(
        uriString: String,
        width: Float?,
        height: Float?,
        viewBox: String?,
        elementCount: Int,
        sizeBytes: Long
    )

    @Query("DELETE FROM svg_files WHERE uriString = :uriString")
    suspend fun deleteFile(uriString: String)

    @Query("DELETE FROM svg_folders WHERE folderUriString = :folderUriString")
    suspend fun deleteFolder(folderUriString: String)

    @Query("DELETE FROM svg_files WHERE folderUriString = :folderUriString AND isFavorite = 0 AND lastOpenedAt = 0")
    suspend fun deleteUnpinnedFilesInFolder(folderUriString: String)

    @Query("UPDATE svg_folders SET svgCount = :count WHERE folderUriString = :folderUriString")
    suspend fun updateFolderCount(folderUriString: String, count: Int)
}
