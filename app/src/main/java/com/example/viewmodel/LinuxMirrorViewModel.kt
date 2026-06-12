package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LinuxMirrorViewModel(private val repository: MirrorRepository) : ViewModel() {

    private val _selectedOs = MutableStateFlow("Kali")
    val selectedOs: StateFlow<String> = _selectedOs.asStateFlow()

    private val _mirrorsList = MutableStateFlow<List<MirrorItem>>(emptyList())
    val mirrorsList: StateFlow<List<MirrorItem>> = _mirrorsList.asStateFlow()

    private val _isBenchmarking = MutableStateFlow(false)
    val isBenchmarking: StateFlow<Boolean> = _isBenchmarking.asStateFlow()

    private val _aiAdvice = MutableStateFlow<String?>(null)
    val aiAdvice: StateFlow<String?> = _aiAdvice.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    val benchmarkHistory: StateFlow<List<MirrorBenchmark>> = repository.recentBenchmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteMirrors: StateFlow<List<FavoriteMirror>> = repository.favoriteMirrors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // For custom manual mirror queries
    private val _customMirrorStatus = MutableStateFlow<String?>(null)
    val customMirrorStatus: StateFlow<String?> = _customMirrorStatus.asStateFlow()

    init {
        // Load initial state for "Kali"
        selectOs("Kali")
    }

    fun selectOs(osType: String) {
        _selectedOs.value = osType
        _aiAdvice.value = null
        // Pull fresh list
        val defaults = repository.getDefaultMirrors(osType)
        _mirrorsList.value = defaults
    }

    /**
     * Executes parallel network latency benchmark using Dispatchers.IO.
     * Orders the results from lowest ping to highest, then logs the events into Room DB.
     */
    fun runBenchmark() {
        if (_isBenchmarking.value) return

        viewModelScope.launch {
            _isBenchmarking.value = true
            
            // Mark all status as checking
            val currentList = _mirrorsList.value.map { it.copy(isChecking = true) }
            _mirrorsList.value = currentList

            // Perform parallel HTTP connection checks
            val deferredList = currentList.map { mirror ->
                async {
                    val pingResult = repository.pingMirror(mirror.url)
                    // Save into historical benchmark DB
                    repository.saveBenchmark(
                        osType = _selectedOs.value,
                        url = mirror.url,
                        displayName = mirror.displayName,
                        pingMs = pingResult
                    )
                    mirror.copy(
                        lastPingMs = pingResult,
                        isChecking = false
                    )
                }
            }

            // Await all and sort
            val verifiedMirrors = deferredList.awaitAll()
            
            // Separate successful and failing mirrors, sort successful ones by ping speed ascending
            val successful = verifiedMirrors.filter { it.lastPingMs >= 0 }.sortedBy { it.lastPingMs }
            val failed = verifiedMirrors.filter { it.lastPingMs < 0 }
            
            _mirrorsList.value = successful + failed
            _isBenchmarking.value = false
        }
    }

    /**
     * Toggles whether a mirror is saved in user's favorites Room table
     */
    fun toggleFavorite(mirrorUrl: String, displayName: String) {
        viewModelScope.launch {
            val isFav = favoriteMirrors.value.any { it.url == mirrorUrl }
            if (isFav) {
                repository.removeFavorite(mirrorUrl, _selectedOs.value, displayName)
            } else {
                repository.addFavorite(mirrorUrl, _selectedOs.value, displayName)
            }
        }
    }

    fun isMirrorFavorite(url: String): Flow<Boolean> {
        return repository.isFavorite(url)
    }

    /**
     * Action to clear the database history logs
     */
    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    /**
     * Request highly sophisticated, anti-blocking terminal solutions for the selected OS.
     * Incorporates currently measured speeds as context for the model.
     */
    fun getAiRecommendations() {
        _isAiLoading.value = true
        _aiAdvice.value = null

        viewModelScope.launch {
            val os = _selectedOs.value
            val testedList = _mirrorsList.value
            val formattedStats = testedList.joinToString("\n") { mirror ->
                val pingStr = if (mirror.lastPingMs == -2L) "تست نشده" 
                              else if (mirror.lastPingMs == -1L) "خطای اتصال (بلاک/تحریم)" 
                              else "${mirror.lastPingMs}ms"
                "- `${mirror.url}` (${mirror.displayName}): $pingStr"
            }

            val advice = GeminiClient.getMirrorAdvice(os, formattedStats)
            _aiAdvice.value = advice
            _isAiLoading.value = false
        }
    }

    /**
     * Allows custom on-the-fly checking of user-entered mirror addresses
     */
    fun checkCustomMirror(url: String) {
        if (url.isBlank() || !url.startsWith("http")) {
            _customMirrorStatus.value = "⚠️ خطا: آدرس معتبر وارد کنید (شروع با http یا https)"
            return
        }

        viewModelScope.launch {
            _customMirrorStatus.value = "⚡ در حال ارتباط با آدرس..."
            val result = repository.pingMirror(url)
            if (result >= 0) {
                _customMirrorStatus.value = "✅ پینگ زنده موفق: $result میلی‌ثانیه"
                // Add to temporary list if not exists
                val list = _mirrorsList.value.toMutableList()
                if (list.none { it.url == url }) {
                    list.add(0, MirrorItem(url, "میرور دستی کاربر", "دلخواه", false, result, false))
                    _mirrorsList.value = list
                }
                // Save benchmark
                repository.saveBenchmark(_selectedOs.value, url, "میرور دستی کاربر", result)
            } else {
                _customMirrorStatus.value = "❌ خطا در اتصال یا فیلتر بودن آدرس"
            }
        }
    }

    fun resetCustomMirrorStatus() {
        _customMirrorStatus.value = null
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val database = MirrorDatabase.getDatabase(context)
                val repository = MirrorRepository(database.mirrorDao)
                return LinuxMirrorViewModel(repository) as T
            }
        }
    }
}
