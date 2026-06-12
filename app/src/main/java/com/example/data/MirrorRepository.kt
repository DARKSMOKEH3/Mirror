package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class MirrorItem(
    val url: String,
    val displayName: String,
    val location: String, // "Iran" or "Global"
    val isOfficial: Boolean,
    val lastPingMs: Long = -2L, // -2: unchecked, -1: failure, >=0: latency
    val isChecking: Boolean = false
)

class MirrorRepository(private val mirrorDao: MirrorDao) {

    val recentBenchmarks: Flow<List<MirrorBenchmark>> = mirrorDao.getRecentBenchmarks()
    val favoriteMirrors: Flow<List<FavoriteMirror>> = mirrorDao.getAllFavorites()

    // Base mirror databases
    val kaliMirrors = listOf(
        MirrorItem("https://mirror.shatel.ir/kali/", "Shatel ICT Group", "Iran", false),
        MirrorItem("http://mirror.yazd.ac.ir/kali/", "Yazd University", "Iran", false),
         MirrorItem("http://mirror.iut.ac.ir/kali/", "Isfahan University of Technology", "Iran", false),
        MirrorItem("http://mirror.iranserver.com/kali/", "IranServer CDN", "Iran", false),
        MirrorItem("https://http.kali.org/kali/", "Kali Official Source Pool", "Global", true),
        MirrorItem("http://ftp.halifax.rwth-aachen.de/kali/", "RWTH Aachen University", "Global", false),
        MirrorItem("https://mirrors.ocf.berkeley.edu/kali/", "UC Berkeley OCF", "Global", false),
        MirrorItem("https://mirror.accum.se/mirror/kali/", "Academic Computer Club Uppsala", "Global", false)
    )

    val debianMirrors = listOf(
        MirrorItem("https://mirror.shatel.ir/debian/", "Shatel ICT Group", "Iran", false),
        MirrorItem("http://mirror.yazd.ac.ir/debian/", "Yazd University", "Iran", false),
        MirrorItem("http://mirror.iranserver.com/debian/", "IranServer CDN", "Iran", false),
        MirrorItem("http://debian.parspack.com/debian/", "ParsPack Cloud", "Iran", false),
        MirrorItem("https://deb.debian.org/debian/", "Debian Official Redirector", "Global", true),
        MirrorItem("http://ftp.de.debian.org/debian/", "Europe Main Server", "Global", false),
        MirrorItem("http://ftp.us.debian.org/debian/", "US Main Server", "Global", false),
        MirrorItem("http://mirror.netcologne.de/debian/", "NetCologne GmbH", "Global", false)
    )

    val ubuntuMirrors = listOf(
        MirrorItem("https://mirror.shatel.ir/ubuntu/", "Shatel ICT Group", "Iran", false),
        MirrorItem("http://mirror.pishgaman.ir/ubuntu/", "Pishgaman Coop", "Iran", false),
        MirrorItem("http://mirror.iranserver.com/ubuntu/", "IranServer CDN", "Iran", false),
        MirrorItem("http://mirror.yazd.ac.ir/ubuntu/", "Yazd University", "Iran", false),
        MirrorItem("http://mirror.iut.ac.ir/ubuntu/", "Isfahan University of Technology", "Iran", false),
        MirrorItem("https://archive.ubuntu.com/ubuntu/", "Ubuntu Official Main Pool", "Global", true),
        MirrorItem("http://de.archive.ubuntu.com/ubuntu/", "Europe Main (Germany)", "Global", false),
        MirrorItem("http://us.archive.ubuntu.com/ubuntu/", "US Main (America)", "Global", false)
    )

    fun getDefaultMirrors(osType: String): List<MirrorItem> {
        return when (osType.lowercase()) {
            "kali" -> kaliMirrors
            "debian" -> debianMirrors
            "ubuntu" -> ubuntuMirrors
            else -> emptyList()
        }
    }

    /**
     * Measure HTTP TCP/Handshake Latency using OkHttp HEAD request.
     * This bypasses proxy/ICMP firewalls by testing the actual port 80/443 connection response.
     */
    suspend fun pingMirror(url: String): Long = withContext(Dispatchers.IO) {
        val client = OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .writeTimeout(4, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()

        val request = Request.Builder()
            .url(url)
            .head() // Extremely lightweight HEAD operation
            .header("User-Agent", "Terminal-Agent/Pro")
            .build()

        val start = System.nanoTime()
        try {
            client.newCall(request).execute().use { response ->
                val duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)
                // If we get any HTTP code, it means we can connect directly!
                if (response.isSuccessful || response.code in 200..499) {
                    duration
                } else {
                    -1L
                }
            }
        } catch (e: Exception) {
            -1L
        }
    }

    // Database Actions
    suspend fun saveBenchmark(osType: String, url: String, displayName: String, pingMs: Long) {
        val bench = MirrorBenchmark(
            osType = osType,
            url = url,
            displayName = displayName,
            pingMs = pingMs
        )
        mirrorDao.insertBenchmark(bench)
    }

    suspend fun addFavorite(url: String, osType: String, displayName: String) {
        val fav = FavoriteMirror(url = url, osType = osType, displayName = displayName)
        mirrorDao.insertFavorite(fav)
    }

    suspend fun removeFavorite(url: String, osType: String, displayName: String) {
        val fav = FavoriteMirror(url = url, osType = osType, displayName = displayName)
        mirrorDao.removeFavorite(fav)
    }

    suspend fun clearHistory() {
        mirrorDao.clearBenchmarkHistory()
    }

    fun isFavorite(url: String): Flow<Boolean> = mirrorDao.isFavoriteFlow(url)
}
