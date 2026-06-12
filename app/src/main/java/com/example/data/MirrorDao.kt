package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MirrorDao {
    // Benchmark History
    @Query("SELECT * FROM mirror_benchmarks ORDER BY timestamp DESC LIMIT 50")
    fun getRecentBenchmarks(): Flow<List<MirrorBenchmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBenchmark(benchmark: MirrorBenchmark)

    @Query("DELETE FROM mirror_benchmarks")
    suspend fun clearBenchmarkHistory()

    // Favorite Mirrors
    @Query("SELECT * FROM favorite_mirrors ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteMirror>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteMirror)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteMirror)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_mirrors WHERE url = :url)")
    fun isFavoriteFlow(url: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_mirrors WHERE url = :url)")
    suspend fun isFavorite(url: String): Boolean
}
