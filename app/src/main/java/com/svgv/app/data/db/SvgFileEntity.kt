package com.svgv.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "svg_files")
data class SvgFileEntity(
    @PrimaryKey val uriString: String,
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
    val elementCount: Int,
    val addedAt: Long = System.currentTimeMillis()
)
