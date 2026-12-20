package com.svgv.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "svg_folders")
data class SvgFolderEntity(
    @PrimaryKey val folderUriString: String,
    val displayName: String,
    val svgCount: Int,
    val addedAt: Long = System.currentTimeMillis()
)
