package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mirror_benchmarks")
data class MirrorBenchmark(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val osType: String, // "Ubuntu", "Debian", "Kali"
    val url: String,
    val displayName: String,
    val pingMs: Long, // negative if failed/timeout
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_mirrors")
data class FavoriteMirror(
    @PrimaryKey val url: String,
    val osType: String,
    val displayName: String,
    val timestamp: Long = System.currentTimeMillis()
)
