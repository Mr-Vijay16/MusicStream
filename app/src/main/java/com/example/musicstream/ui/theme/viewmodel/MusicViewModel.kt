package com.example.musicstream.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicstream.data.local.HomeCache
import com.example.musicstream.data.model.Song
import com.example.musicstream.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException


class MusicViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = MusicRepository()

    private val homeCache =
        HomeCache(application.applicationContext)

    // =====================================================
    // SEARCH RESULTS
    // =====================================================

    private val _songs =
        MutableStateFlow<List<Song>>(emptyList())

    val songs: StateFlow<List<Song>> =
        _songs.asStateFlow()

    // =====================================================
    // HOME DATA
    // =====================================================

    private val _homeSongs =
        MutableStateFlow<List<Song>>(emptyList())

    val homeSongs: StateFlow<List<Song>> =
        _homeSongs.asStateFlow()

    private val _teluguMassSongs =
        MutableStateFlow<List<Song>>(emptyList())

    val teluguMassSongs: StateFlow<List<Song>> =
        _teluguMassSongs.asStateFlow()

    private val _tamilMassSongs =
        MutableStateFlow<List<Song>>(emptyList())

    val tamilMassSongs: StateFlow<List<Song>> =
        _tamilMassSongs.asStateFlow()

    // =====================================================
    // RECENTLY PLAYED
    // =====================================================

    private val _recentlyPlayed =
        MutableStateFlow<List<Song>>(emptyList())

    val recentlyPlayed: StateFlow<List<Song>> =
        _recentlyPlayed.asStateFlow()

    // =====================================================
    // LOADING / ERROR
    // =====================================================

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()

    // =====================================================
    // PAGINATION
    // =====================================================

    private var currentQuery = ""
    private var isLoadingMore = false
    private var hasMoreSongs = true

    private var searchJob: Job? = null

    init {
        loadHomeCache()
    }

    // =====================================================
    // RESTORE HOME CACHE
    // =====================================================

    private fun loadHomeCache() {
        viewModelScope.launch {
            try {
                val cachedHomeSongs =
                    homeCache.loadSongs()

                val cachedRecentlyPlayed =
                    homeCache.loadRecentlyPlayed()

                val cachedTelugu =
                    homeCache.loadTeluguMassSongs()

                val cachedTamil =
                    homeCache.loadTamilMassSongs()

                if (cachedHomeSongs.isNotEmpty()) {
                    _homeSongs.value = cachedHomeSongs
                }

                if (cachedRecentlyPlayed.isNotEmpty()) {
                    _recentlyPlayed.value = cachedRecentlyPlayed
                }

                if (cachedTelugu.isNotEmpty()) {
                    _teluguMassSongs.value = cachedTelugu
                }

                if (cachedTamil.isNotEmpty()) {
                    _tamilMassSongs.value = cachedTamil
                }

                // First installation: create the home sections.
                // Cached data is used on later launches, so the
                // Home screen does not need to be rebuilt every time.
                if (cachedHomeSongs.isEmpty()) {
                    loadDefaultHomeSongs()
                } else if (
                    cachedTelugu.isEmpty() ||
                    cachedTamil.isEmpty()
                ) {
                    loadMissingHomeSections(
                        cachedTelugu.isNotEmpty(),
                        cachedTamil.isNotEmpty()
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadDefaultHomeSongs() {
        viewModelScope.launch {
            try {
                val telugu = repository.searchSongs(
                    "Telugu mass songs"
                )

                val tamil = repository.searchSongs(
                    "Tamil mass songs"
                )

                val combined =
                    (telugu + tamil)
                        .distinctBy { it.id }
                        .take(50)

                if (telugu.isNotEmpty()) {
                    _teluguMassSongs.value = telugu.take(20)
                    homeCache.saveTeluguMassSongs(
                        _teluguMassSongs.value
                    )
                }

                if (tamil.isNotEmpty()) {
                    _tamilMassSongs.value = tamil.take(20)
                    homeCache.saveTamilMassSongs(
                        _tamilMassSongs.value
                    )
                }

                if (combined.isNotEmpty()) {
                    _homeSongs.value = combined
                    homeCache.saveSongs(combined)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadMissingHomeSections(
        hasTelugu: Boolean,
        hasTamil: Boolean
    ) {
        viewModelScope.launch {
            try {
                if (!hasTelugu) {
                    val telugu = repository.searchSongs(
                        "Telugu mass songs"
                    )
                    if (telugu.isNotEmpty()) {
                        _teluguMassSongs.value = telugu.take(20)
                        homeCache.saveTeluguMassSongs(
                            _teluguMassSongs.value
                        )
                    }
                }

                if (!hasTamil) {
                    val tamil = repository.searchSongs(
                        "Tamil mass songs"
                    )
                    if (tamil.isNotEmpty()) {
                        _tamilMassSongs.value = tamil.take(20)
                        homeCache.saveTamilMassSongs(
                            _tamilMassSongs.value
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // =====================================================
    // SEARCH
    // =====================================================

    fun searchSongs(
        query: String,
        immediate: Boolean = false
    ) {
        val cleanQuery = query.trim()

        // Cancel the previous search request
        searchJob?.cancel()

        if (cleanQuery.isBlank()) {
            currentQuery = ""
            _songs.value = emptyList()
            _error.value = null
            _isLoading.value = false
            hasMoreSongs = true
            isLoadingMore = false
            return
        }

        // Avoid unnecessary API calls for one character
        if (cleanQuery.length < 2) {
            currentQuery = cleanQuery
            _songs.value = emptyList()
            _error.value = null
            _isLoading.value = false
            return
        }

        currentQuery = cleanQuery
        hasMoreSongs = true
        isLoadingMore = false

        searchJob = viewModelScope.launch {

            try {
                // Wait until the user stops typing
                if (!immediate) {
                    delay(400)
                }

                _isLoading.value = true
                _error.value = null

                val results = repository.searchSongs(cleanQuery)

                // Prevent outdated search results
                if (currentQuery == cleanQuery) {
                    _songs.value = results

                    if (results.isEmpty()) {
                        _error.value =
                            "No songs found for \"$cleanQuery\""
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                e.printStackTrace()

                if (currentQuery == cleanQuery) {
                    _songs.value = emptyList()
                    _error.value =
                        e.message ?: "Search failed. Please try again."
                }

            } finally {
                if (currentQuery == cleanQuery) {
                    _isLoading.value = false
                }
            }
        }
    }

    // =====================================================
    // LOAD MORE
    // =====================================================

    fun loadMoreSongs() {
        if (
            currentQuery.isBlank() ||
            isLoadingMore ||
            _isLoading.value ||
            !hasMoreSongs
        ) {
            return
        }

        isLoadingMore = true

        viewModelScope.launch {
            try {
                val results = repository.loadMoreSongs()

                if (results.isEmpty()) {
                    hasMoreSongs = false
                } else {
                    val existingIds =
                        _songs.value.map { it.id }.toHashSet()

                    val newSongs = results.filter {
                        it.id !in existingIds
                    }

                    if (newSongs.isNotEmpty()) {
                        _songs.value =
                            _songs.value + newSongs
                    } else {
                        hasMoreSongs = false
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoadingMore = false
            }
        }
    }

    // =====================================================
    // RECENTLY PLAYED
    // =====================================================

    fun addRecentlyPlayed(song: Song) {
        val updatedList = buildList {
            add(song)
            addAll(
                _recentlyPlayed.value.filter {
                    it.id != song.id
                }
            )
        }.take(20)

        _recentlyPlayed.value = updatedList

        viewModelScope.launch {
            homeCache.saveRecentlyPlayed(updatedList)
        }
    }
}
