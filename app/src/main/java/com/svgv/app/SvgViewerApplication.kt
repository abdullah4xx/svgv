package com.svgv.app

import android.app.Application
import com.svgv.app.data.db.SvgDatabase
import com.svgv.app.data.repository.SvgLibraryRepository

class SvgViewerApplication : Application() {
    val database: SvgDatabase by lazy { SvgDatabase.getInstance(this) }
    val repository: SvgLibraryRepository by lazy {
        SvgLibraryRepository(this, database.svgDao())
    }
}
