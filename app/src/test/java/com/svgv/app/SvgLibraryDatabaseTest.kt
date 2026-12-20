package com.svgv.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.svgv.app.data.db.SvgDatabase
import com.svgv.app.data.db.SvgFileEntity
import com.svgv.app.data.db.SvgFolderEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SvgLibraryDatabaseTest {

    private lateinit var db: SvgDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SvgDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `upsert favorite and unlink folder preserve pinned files`() = runTest {
        val dao = db.svgDao()
        val folderUri = "content://com.android.externalstorage.documents/tree/primary%3AIcons"
        dao.upsertFolder(SvgFolderEntity(folderUri, "Icons", 2))

        dao.upsertFiles(
            listOf(
                SvgFileEntity(
                    uriString = "content://test/logo.svg",
                    displayName = "logo.svg",
                    folderName = "Icons",
                    folderUriString = folderUri,
                    sizeBytes = 2048L,
                    lastModified = 1000L,
                    lastOpenedAt = 0L,
                    isFavorite = false,
                    svgWidth = 24f,
                    svgHeight = 24f,
                    viewBox = "0 0 24 24",
                    mimeType = "image/svg+xml",
                    elementCount = 3
                ),
                SvgFileEntity(
                    uriString = "content://test/badge.svg",
                    displayName = "badge.svg",
                    folderName = "Icons",
                    folderUriString = folderUri,
                    sizeBytes = 4096L,
                    lastModified = 2000L,
                    lastOpenedAt = 5000L,
                    isFavorite = true,
                    svgWidth = 48f,
                    svgHeight = 48f,
                    viewBox = "0 0 48 48",
                    mimeType = "image/svg+xml",
                    elementCount = 5
                )
            )
        )

        assertEquals(2, dao.observeAllFiles().first().size)
        assertEquals(1, dao.observeAllFolders().first().size)

        dao.deleteUnpinnedFilesInFolder(folderUri)
        dao.deleteFolder(folderUri)

        val remaining = dao.observeAllFiles().first()
        assertEquals(1, remaining.size)
        assertEquals("badge.svg", remaining.first().displayName)
        assertTrue(remaining.first().isFavorite)
        assertEquals(0, dao.observeAllFolders().first().size)

        dao.setFavorite("content://test/badge.svg", false)
        assertFalse(dao.getFileByUri("content://test/badge.svg")!!.isFavorite)
    }
}
