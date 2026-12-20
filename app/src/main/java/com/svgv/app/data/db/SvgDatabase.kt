package com.svgv.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SvgFileEntity::class, SvgFolderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SvgDatabase : RoomDatabase() {
    abstract fun svgDao(): SvgDao

    companion object {
        @Volatile
        private var instance: SvgDatabase? = null

        fun getInstance(context: Context): SvgDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SvgDatabase::class.java,
                    "svg_viewer.db"
                ).build().also { instance = it }
            }
        }
    }
}
