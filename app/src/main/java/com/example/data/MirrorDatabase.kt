package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MirrorBenchmark::class, FavoriteMirror::class], version = 1, exportSchema = false)
abstract class MirrorDatabase : RoomDatabase() {
    abstract val mirrorDao: MirrorDao

    companion object {
        @Volatile
        private var INSTANCE: MirrorDatabase? = null

        fun getDatabase(context: Context): MirrorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MirrorDatabase::class.java,
                    "mirror_finder_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
