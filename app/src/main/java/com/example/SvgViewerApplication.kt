package com.example

import android.app.Application
import com.example.data.db.SvgDatabase
import com.example.data.repository.SvgLibraryRepository

class SvgViewerApplication : Application() {
    val database: SvgDatabase by lazy { SvgDatabase.getInstance(this) }
    val repository: SvgLibraryRepository by lazy {
        SvgLibraryRepository(this, database.svgDao())
    }
}
