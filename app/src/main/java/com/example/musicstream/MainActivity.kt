package com.example.musicstream


import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.example.musicstream.data.local.AudioLibraryStore
import com.example.musicstream.data.local.MusicDatabase
import com.example.musicstream.data.model.Song
import com.example.musicstream.data.repository.PlaylistRepository
import com.example.musicstream.player.MusicPlayer
import com.example.musicstream.ui.theme.MusicStreamTheme
import com.example.musicstream.ui.viewmodel.MusicViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material.icons.filled.Edit


import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.graphicsLayer

// =========================================================
// MAIN ACTIVITY
// =========================================================


// =================================================
// REPEAT MODE
// =================================================

enum class RepeatMode {

    OFF,

    ONE,

    ALL
}
class MainActivity : ComponentActivity() {





    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )

        // Match Android system bars to the app's midnight background.
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 25)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 25)
        @Suppress("DEPRECATION")
        run { window.decorView.systemUiVisibility = 0 }

        setContent {

            MusicStreamTheme {

                MusicStreamApp()
            }
        }
    }
}


data class MusicPlaylist(
    val id: String,
    val name: String,
    val songs: List<Song> = emptyList()
)

// =========================================================
// APP
// =========================================================

// =========================================================
// MAIN APP
// =========================================================

// =========================================================
// MAIN APP
// =========================================================

@Composable
fun MusicStreamApp(
    viewModel: MusicViewModel = viewModel()
) {

    // =====================================================
    // CONTEXT
    // =====================================================

    val context =
        LocalContext.current

    // =====================================================
    // OFFLINE AUDIO LIBRARY
    // =====================================================

    val audioLibraryStore = remember {
        AudioLibraryStore(context)
    }

    val downloadedSongs = remember {
        mutableStateListOf<Song>()
    }

    val offlineScope = rememberCoroutineScope()

    // Load previously imported/downloaded audio on app startup.
    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) {
            audioLibraryStore.loadSongs()
        }
        downloadedSongs.clear()
        downloadedSongs.addAll(saved)
    }

    // Android system picker: no broad storage permission is required.
    val importAudioLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                offlineScope.launch {
                    try {
                        val imported = withContext(Dispatchers.IO) {
                            audioLibraryStore.importAudio(uri)
                        }
                        downloadedSongs.removeAll { it.id == imported.id }
                        downloadedSongs.add(0, imported)
                        Toast.makeText(
                            context,
                            "Added to Downloaded Songs",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (error: Exception) {
                        Toast.makeText(
                            context,
                            "Import failed: ${error.message ?: "Unknown error"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }





    // =====================================================
    // CURRENT SONG
    // =====================================================

    var currentSong by remember {

        mutableStateOf<Song?>(null)
    }


    // =====================================================
    // CURRENT SONG INDEX
    // =====================================================

    var currentSongIndex by remember {

        mutableIntStateOf(-1)
    }

    // Queue used by Previous / Next.
    var playbackQueue by remember {
        mutableStateOf<List<Song>>(emptyList())
    }


    // =====================================================
    // PLAYING STATE
    // =====================================================

    var isPlaying by remember {

        mutableStateOf(false)
    }


    // =====================================================
    // FULL PLAYER
    // =====================================================

    var showFullPlayer by remember {

        mutableStateOf(false)
    }


    // =====================================================
    // PLAYBACK POSITION
    // =====================================================

    var currentPosition by remember {

        mutableFloatStateOf(0f)
    }


    var duration by remember {

        mutableFloatStateOf(0f)
    }

    var showSleepTimer by remember {
        mutableStateOf(false)
    }



    // Store an absolute deadline so the timer is independent of song changes
    // and UI recompositions. Replacing this value starts/replaces the timer.
    var sleepTimerEndTimeMillis by remember {
        mutableStateOf<Long?>(null)
    }

    var sleepTimerRemainingSeconds by remember {
        mutableStateOf<Long?>(null)
    }

    var sleepTimerEndOfSong by remember {
        mutableStateOf(false)
    }

    val sleepTimerPreferences = remember {
        context.getSharedPreferences("sleep_timer_preferences", android.content.Context.MODE_PRIVATE)
    }
    var sleepTimerEndAction by remember {
        mutableStateOf(sleepTimerPreferences.getString("end_action", "STOP") ?: "STOP")
    }
    var lastSleepTimerMinutes by remember {
        mutableIntStateOf(sleepTimerPreferences.getInt("last_duration_minutes", 15))
    }
    var savedSleepTimerPresets by remember {
        mutableStateOf(
            sleepTimerPreferences.getString("saved_presets", "")
                ?.split(",")?.mapNotNull { it.toIntOrNull() }
                ?.filter { it > 0 }?.distinct()?.sorted().orEmpty()
        )
    }

    fun saveSleepTimerPreset(minutes: Int) {
        if (minutes <= 0) return
        savedSleepTimerPresets = (savedSleepTimerPresets + minutes).distinct().sorted()
        sleepTimerPreferences.edit()
            .putString("saved_presets", savedSleepTimerPresets.joinToString(","))
            .apply()
    }

    fun removeSleepTimerPreset(minutes: Int) {
        savedSleepTimerPresets = savedSleepTimerPresets.filterNot { it == minutes }
        sleepTimerPreferences.edit()
            .putString("saved_presets", savedSleepTimerPresets.joinToString(","))
            .apply()
    }

    // =====================================================
    // MUSIC PLAYER
    // =====================================================

    val musicPlayer =
        remember {

            MusicPlayer(
                context
            )
        }

    // This effect is keyed only to the timer deadline, never to the current
    // song or playback state. Song changes therefore cannot cancel the timer.
    LaunchedEffect(sleepTimerEndTimeMillis, sleepTimerEndAction) {
        val deadline = sleepTimerEndTimeMillis
            ?: run {
                sleepTimerRemainingSeconds = null
                return@LaunchedEffect
            }

        while (true) {
            val remainingMillis = deadline - System.currentTimeMillis()

            if (remainingMillis <= 0L) {
                // Apply the selected end behaviour to the currently active player.
                when (sleepTimerEndAction) {
                    "FADE" -> musicPlayer.fadeOutAndStop()
                    "END_SONG" -> sleepTimerEndOfSong = true
                    else -> musicPlayer.stop()
                }
                sleepTimerRemainingSeconds = null
                sleepTimerEndTimeMillis = null
                break
            }

            sleepTimerRemainingSeconds =
                (remainingMillis + 999L) / 1000L

            delay(minOf(1000L, remainingMillis))
        }
    }


    // =====================================================
    // NOW PLAYING UI STATE
    // =====================================================

    val likedSongs = remember { mutableStateListOf<Song>() }

// Room Database
    val playlistRepository = remember {
        PlaylistRepository(
            MusicDatabase.getDatabase(context).playlistDao()
        )
    }

    val playlistScope = rememberCoroutineScope()

    var playlists by remember {
        mutableStateOf<List<MusicPlaylist>>(emptyList())
    }

// Observe playlists and their songs from Room.
    LaunchedEffect(playlistRepository) {
        playlistRepository.getAllPlaylists().collectLatest { entities ->

            if (entities.isEmpty()) {
                playlists = emptyList()
            } else {
                val songFlows = entities.map { entity ->
                    playlistRepository.getPlaylistSongs(entity.id)
                }

                combine(songFlows) { songLists ->
                    entities.mapIndexed { index, entity ->
                        MusicPlaylist(
                            id = entity.id,
                            name = entity.name,
                            songs = songLists[index]
                        )
                    }
                }.collect { updatedPlaylists ->
                    playlists = updatedPlaylists
                }
            }
        }
    }
    var isFavorite by remember {
        mutableStateOf(false)
    }


    var shuffleEnabled by remember {

        mutableStateOf(false)
    }


    var repeatMode by remember {

        mutableStateOf(
            RepeatMode.OFF
        )
    }

    // Use ExoPlayer's native repeat mode so repeat works consistently in the
    // app, notification and background playback.
    LaunchedEffect(repeatMode) {
        val playerRepeatMode = when (repeatMode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        }
        musicPlayer.setRepeatMode(playerRepeatMode)
    }


    var showMoreMenu by remember {

        mutableStateOf(false)
    }


    // =====================================================
    // NAVIGATION
    // =====================================================

    var selectedTab by remember {

        mutableIntStateOf(0)
    }


    // =====================================================
    // SEARCH
    // =====================================================

    var searchText by remember {

        mutableStateOf("")
    }

    // Keep the last five searches globally so the history remains visible
    // after switching tabs and reopening the app.
    val recentSearches = remember { mutableStateListOf<String>() }
    LaunchedEffect(Unit) {
        val preferences = context.getSharedPreferences(
            "music_stream_preferences",
            android.content.Context.MODE_PRIVATE
        )
        val savedSearches = preferences.getString("recent_searches", "")
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            .orEmpty()
        recentSearches.clear()
        recentSearches.addAll(savedSearches.take(5))
    }

    fun rememberRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isNotEmpty()) {
            recentSearches.removeAll { it.equals(cleaned, ignoreCase = true) }
            recentSearches.add(0, cleaned)
            while (recentSearches.size > 5) recentSearches.removeAt(recentSearches.lastIndex)
            context.getSharedPreferences(
                "music_stream_preferences",
                android.content.Context.MODE_PRIVATE
            ).edit().putString("recent_searches", recentSearches.joinToString("\n")).apply()
        }
    }
    // =====================================================
// SEARCH LIST SCROLL STATE
// =====================================================

    val searchListState =
        rememberSaveable(
            saver =
                LazyListState.Saver
        ) {
            LazyListState()
        }


    // =====================================================
    // RECENTLY PLAYED
    // =====================================================



    // =====================================================
    // VIEWMODEL STATE
    // =====================================================

    val songs by
    viewModel.songs.collectAsState()


    val isLoading by
    viewModel.isLoading.collectAsState()


    val error by
    viewModel.error.collectAsState()

    val recentlyPlayed by
    viewModel.recentlyPlayed.collectAsState()


    val homeSongs by
    viewModel.homeSongs.collectAsState()

    val teluguMassSongs by
    viewModel.teluguMassSongs.collectAsState()

    val tamilMassSongs by
    viewModel.tamilMassSongs.collectAsState()


    // Home recommendation mixes are a stable snapshot. They are regenerated
    // only when the Home Shuffle button is pressed, not on tab changes or
    // recently-played updates.
    var homeMixesSnapshot by remember {
        mutableStateOf<List<Triple<String, String, List<Song>>>?>(null)
    }
    fun createHomeMixesSnapshot(seed: Long): List<Triple<String, String, List<Song>>> {
        val allHomeSongs = (homeSongs + songs + teluguMassSongs + tamilMassSongs + recentlyPlayed)
            .distinctBy { it.id }
        val random = kotlin.random.Random(seed)
        fun shuffled(source: List<Song>, limit: Int = 12): List<Song> =
            source.distinctBy { it.id }.shuffled(random).take(limit)
        val recentArtist = recentlyPlayed.firstOrNull()?.artist
            ?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() }
        val artistInspired = if (recentArtist != null) {
            allHomeSongs.filter { it.artist.contains(recentArtist, ignoreCase = true) } + recentlyPlayed
        } else {
            recentlyPlayed + allHomeSongs
        }
        val teluguTitles = listOf("Telugu Hits Mix", "Telugu Trending Now", "Telugu Power Mix", "Telugu Fan Favourites")
        val tamilTitles = listOf("Tamil Hits Mix", "Tamil Trending Now", "Tamil Power Mix", "Tamil Fan Favourites")
        val dailySongs = shuffled(recentlyPlayed.take(5) + allHomeSongs)
        return listOf(
            Triple("Made for you", "A fresh mix picked from your music", dailySongs),
            Triple(if (recentArtist != null) "Because you played $recentArtist" else "Your listening mix",
                "More music picked around your listening", shuffled(artistInspired)),
            Triple(teluguTitles[random.nextInt(teluguTitles.size)], "A fresh Telugu mix for you", shuffled(teluguMassSongs)),
            Triple(tamilTitles[random.nextInt(tamilTitles.size)], "A fresh Tamil mix for you", shuffled(tamilMassSongs)),
            Triple("Fresh finds", "A shuffled selection from your music", shuffled(allHomeSongs))
        ).filter { it.third.isNotEmpty() }
    }
    LaunchedEffect(songs, homeSongs, teluguMassSongs, tamilMassSongs, recentlyPlayed) {
        // Populate the initial snapshot once catalogue data arrives. Later
        // listening-history updates must not reorder the Home recommendations.
        if (homeMixesSnapshot == null &&
            (songs.isNotEmpty() || homeSongs.isNotEmpty() ||
                    teluguMassSongs.isNotEmpty() || tamilMassSongs.isNotEmpty())
        ) {
            homeMixesSnapshot = createHomeMixesSnapshot(System.currentTimeMillis())
        }
    }





    // =================================================
// PLAYER LISTENER
// =================================================




    // =====================================================
    // REGISTER PLAYER LISTENER
    // =====================================================

    // =================================================
// PLAYER LISTENER LIFECYCLE
// =================================================



    // =====================================================
    // UPDATE PLAYBACK POSITION
    // =====================================================

    LaunchedEffect(
        currentSong
    ) {

        while (
            currentSong != null
        ) {

            currentPosition =

                musicPlayer
                    .getCurrentPositionSeconds()
                    .toFloat()


            duration =

                musicPlayer
                    .getDurationSeconds()
                    .toFloat()


            delay(500)
        }
    }





    // =====================================================
    // PLAY SONG
    // =====================================================

    fun playSong(
        song: Song,
        index: Int,
        queue: List<Song> = songs,
        reuseExistingQueue: Boolean = false
    ) {

        playbackQueue = queue

        currentSong =
            song


        currentSongIndex =
            index


        isPlaying =
            true


        currentPosition =
            0f


        duration =
            0f


        // ---------------------------------------------
        // RESET FAVORITE FOR NEW SONG
        // ---------------------------------------------

        isFavorite =
            likedSongs.any { it.id == song.id }


        // ---------------------------------------------
        // RECENTLY PLAYED
        // ---------------------------------------------

        viewModel.addRecentlyPlayed(song)


        // ---------------------------------------------
        // PLAY
        // ---------------------------------------------

        // Resolve the queue only when starting a new playlist.
        // For Next/Previous, jump directly inside the already-loaded
        // ExoPlayer queue instead of resolving every YouTube URL again.
        if (reuseExistingQueue) {
            musicPlayer.seekToQueueIndex(index)
        } else {
            musicPlayer.playQueue(
                songs = queue,
                startIndex = index
            )
        }
    }


    fun addSongToQueue(song: Song) {
        if (playbackQueue.any { it.id == song.id }) {
            Toast.makeText(
                context,
                "Song is already in the queue",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        playbackQueue = playbackQueue + song
        musicPlayer.addToQueue(song)

        Toast.makeText(
            context,
            "Added to queue",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun addSongToPlayNext(song: Song) {
        if (currentSong?.id == song.id ||
            playbackQueue.any { it.id == song.id }
        ) {
            Toast.makeText(
                context,
                "Song is already in the queue",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val insertAt = if (currentSongIndex >= 0) {
            (currentSongIndex + 1).coerceAtMost(playbackQueue.size)
        } else {
            0
        }

        val updatedQueue = playbackQueue.toMutableList()
        updatedQueue.add(insertAt, song)
        playbackQueue = updatedQueue

        musicPlayer.playNext(song)

        Toast.makeText(
            context,
            "Added to Play Next",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun toggleLikedSong(song: Song) {
        val index = likedSongs.indexOfFirst { it.id == song.id }

        if (index >= 0) {
            likedSongs.removeAt(index)
            Toast.makeText(context, "Removed from Liked Songs", Toast.LENGTH_SHORT).show()
        } else {
            likedSongs.add(0, song)
            Toast.makeText(context, "Added to Liked Songs", Toast.LENGTH_SHORT).show()
        }

        if (currentSong?.id == song.id) {
            isFavorite = likedSongs.any { it.id == song.id }
        }
    }



    // =====================================================
    // PREVIOUS SONG
    // =====================================================

    fun playPrevious() {

        if (
            playbackQueue.isEmpty()
        ) {

            return
        }


        // ---------------------------------------------
        // REPEAT ONE
        // ---------------------------------------------

        if (
            repeatMode ==
            RepeatMode.ONE
        ) {

            currentSong?.let { song ->
                playSong(
                    song,
                    currentSongIndex,
                    playbackQueue,
                    reuseExistingQueue = true
                )
            }

            return
        }


        // ---------------------------------------------
        // SHUFFLE
        // ---------------------------------------------

        if (
            shuffleEnabled &&
            playbackQueue.size > 1
        ) {

            val availableIndexes =
                playbackQueue.indices.filter {

                    it !=
                            currentSongIndex
                }


            if (
                availableIndexes.isNotEmpty()
            ) {

                val randomIndex =
                    availableIndexes.random()


                playSong(

                    playbackQueue[randomIndex],

                    randomIndex,

                    playbackQueue,
                    reuseExistingQueue = true
                )
            }

            return
        }


        // ---------------------------------------------
        // NORMAL PREVIOUS
        // ---------------------------------------------

        if (
            currentSongIndex > 0
        ) {

            val previousIndex =
                currentSongIndex - 1


            playSong(

                playbackQueue[previousIndex],

                previousIndex,

                playbackQueue,
                reuseExistingQueue = true
            )

        } else if (
            repeatMode ==
            RepeatMode.ALL
        ) {

            val lastIndex =
                playbackQueue.lastIndex


            playSong(

                playbackQueue[lastIndex],

                lastIndex,

                playbackQueue,
                reuseExistingQueue = true
            )
        }
    }


    // =====================================================
    // NEXT SONG
    // =====================================================

    fun playNext() {

        if (
            playbackQueue.isEmpty()
        ) {

            return
        }

        // ---------------------------------------------
        // REPEAT ONE
        // ---------------------------------------------

        if (
            repeatMode ==
            RepeatMode.ONE
        ) {

            currentSong?.let { song ->
                playSong(
                    song,
                    currentSongIndex,
                    playbackQueue,
                    reuseExistingQueue = true
                )
            }

            return
        }


        // ---------------------------------------------
        // SHUFFLE
        // ---------------------------------------------

        if (
            shuffleEnabled &&
            playbackQueue.size > 1
        ) {

            val availableIndexes =
                playbackQueue.indices.filter {

                    it !=
                            currentSongIndex
                }


            if (
                availableIndexes.isNotEmpty()
            ) {

                val randomIndex =
                    availableIndexes.random()


                playSong(

                    playbackQueue[randomIndex],

                    randomIndex,

                    playbackQueue,
                    reuseExistingQueue = true
                )
            }

            return
        }


        // ---------------------------------------------
        // NORMAL NEXT
        // ---------------------------------------------

        if (
            currentSongIndex <
            playbackQueue.lastIndex
        ) {

            val nextIndex =
                currentSongIndex + 1


            playSong(

                playbackQueue[nextIndex],

                nextIndex,

                playbackQueue,
                reuseExistingQueue = true
            )

        } else if (
            repeatMode ==
            RepeatMode.ALL
        ) {

            playSong(

                playbackQueue.first(),

                0,

                playbackQueue,
                reuseExistingQueue = true
            )
        } else {
            // If a short playlist ends, continue from the main catalogue
            // so the in-app Next control never becomes a dead end.
            val catalogue = songs
            val catalogueIndex = catalogue.indexOfFirst {
                it.id == currentSong?.id
            }
            if (catalogueIndex >= 0 && catalogueIndex < catalogue.lastIndex) {
                val nextIndex = catalogueIndex + 1
                playSong(catalogue[nextIndex], nextIndex, catalogue)
            }
        }
    }


    // =====================================================
    // RESTORE CURRENT SONG FROM PLAYBACK SERVICE
    // =====================================================

    LaunchedEffect(
        homeSongs,
        recentlyPlayed,
        songs
    ) {

        if (currentSong != null) {
            return@LaunchedEffect
        }

        repeat(100) {

            val trackId =
                musicPlayer.getCurrentTrackId()

            if (!trackId.isNullOrBlank()) {

                val sources = listOf(
                    homeSongs,
                    recentlyPlayed,
                    songs,
                    teluguMassSongs,
                    tamilMassSongs
                )

                val source =
                    sources.firstOrNull { list ->
                        list.any { it.id == trackId }
                    }

                val restoredSong =
                    source?.firstOrNull { it.id == trackId }

                if (restoredSong != null) {

                    currentSong = restoredSong
                    playbackQueue = source
                    currentSongIndex =
                        source.indexOfFirst { it.id == trackId }

                    currentPosition =
                        musicPlayer
                            .getCurrentPositionSeconds()
                            .toFloat()

                    duration =
                        musicPlayer
                            .getDurationSeconds()
                            .toFloat()

                    isPlaying =
                        musicPlayer.isPlaying()

                    return@LaunchedEffect
                }
            }

            delay(100)
        }
    }


    // =====================================================
    // PLAYER LISTENER
    // =====================================================

    // =====================================================
// PLAYER LISTENER
// =====================================================

    val playerListener =
        remember(
            repeatMode,
            shuffleEnabled,
            currentSong,
            currentSongIndex,
            playbackQueue,
            songs,
            recentlyPlayed,
            likedSongs,
            sleepTimerEndOfSong,
            sleepTimerEndAction
        ) {

            object : Player.Listener {

                // ---------------------------------------------
                // MEDIA ITEM TRANSITIONS
                // Keeps the app UI in sync when Next/Previous
                // is pressed from Android's notification,
                // headset, lock screen, or car controls.
                // ---------------------------------------------

                override fun onMediaItemTransition(
                    mediaItem: androidx.media3.common.MediaItem?,
                    reason: Int
                ) {
                    if (sleepTimerEndOfSong) {
                        sleepTimerEndOfSong = false
                        musicPlayer.stop()
                        isPlaying = false
                        return
                    }
                    val mediaId = mediaItem?.mediaId ?: return
                    val song = (playbackQueue + songs + recentlyPlayed)
                        .firstOrNull { it.id == mediaId }
                        ?: return

                    currentSong = song
                    currentSongIndex = playbackQueue.indexOfFirst { it.id == mediaId }
                    isFavorite = likedSongs.any { it.id == mediaId }
                    currentPosition = 0f
                    duration = 0f
                    isPlaying = musicPlayer.isPlaying()
                    viewModel.addRecentlyPlayed(song)
                }

                // ---------------------------------------------
                // PLAY / PAUSE STATE
                // ---------------------------------------------

                override fun onIsPlayingChanged(
                    playing: Boolean
                ) {

                    isPlaying =
                        playing
                }


                // ---------------------------------------------
                // PLAYBACK STATE
                // ---------------------------------------------

                override fun onPlaybackStateChanged(
                    playbackState: Int
                ) {

                    if (
                        playbackState ==
                        Player.STATE_ENDED
                    ) {

                        if (
                            sleepTimerEndOfSong
                        ) {

                            sleepTimerEndOfSong =
                                false

                            isPlaying =
                                false

                        } else if (repeatMode == RepeatMode.OFF) {
                            // Repeat ONE and ALL are handled by ExoPlayer itself.
                            // Only manually advance when repeat is disabled.
                            playNext()
                        }
                    }
                }
            }
        }


// =====================================================
// REGISTER PLAYER LISTENER
// =====================================================

    DisposableEffect(
        musicPlayer,
        playerListener
    ) {

        musicPlayer.addListener(
            playerListener
        )

        onDispose {

            musicPlayer.removeListener(
                playerListener
            )
        }
    }





    // =====================================================
    // BACK HANDLER
    // =====================================================

    BackHandler(

        enabled =
            showFullPlayer

    ) {

        showFullPlayer =
            false
    }


    // =====================================================
    // MAIN SCREEN
    // =====================================================

    Scaffold(

        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF080D19)),
        containerColor = Color(0xFF080D19),


        // =================================================
        // BOTTOM BAR
        // =================================================

        bottomBar = {

            Column {


                // =========================================
                // MINI PLAYER
                // =========================================

                currentSong?.let { song ->

                    MiniPlayer(

                        song = song,

                        isPlaying = isPlaying,

                        onOpen = {
                            showFullPlayer = true
                        },

                        onPreviousClick = {
                            playPrevious()
                        },

                        onPlayPauseClick = {

                            if (isPlaying) {
                                musicPlayer.pause()
                            } else {
                                musicPlayer.resume()
                            }
                        },

                        onNextClick = {
                            playNext()
                        }
                    )
                }


                // =========================================
                // BOTTOM NAVIGATION
                // =========================================


// =========================================
// BOTTOM NAVIGATION
// =========================================

                NavigationBar(
                    containerColor = Color(0xFF0A1120),
                    contentColor = Color(0xFFEAF2FF),
                    tonalElevation = 0.dp
                ) {

                    // -------------------------------------
                    // HOME
                    // -------------------------------------

                    NavigationBarItem(

                        selected =
                            selectedTab == 0,

                        onClick = {

                            selectedTab = 0
                        },

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Home,

                                contentDescription =
                                    "Home"
                            )
                        },

                        label = {

                            Text("Home")
                        },

                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFB9D8FF),
                            selectedTextColor = Color(0xFFF2F7FF),
                            indicatorColor = Color(0xFF203653),
                            unselectedIconColor = Color(0xFF91A4BE),
                            unselectedTextColor = Color(0xFF91A4BE)
                        )
                    )


                    // -------------------------------------
                    // SEARCH
                    // -------------------------------------

                    NavigationBarItem(

                        selected =
                            selectedTab == 1,

                        onClick = {

                            selectedTab = 1
                        },

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Search,

                                contentDescription =
                                    "Search"
                            )
                        },

                        label = {

                            Text("Search")
                        },

                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFB9D8FF),
                            selectedTextColor = Color(0xFFF2F7FF),
                            indicatorColor = Color(0xFF203653),
                            unselectedIconColor = Color(0xFF91A4BE),
                            unselectedTextColor = Color(0xFF91A4BE)
                        )
                    )


                    // -------------------------------------
                    // LIBRARY
                    // -------------------------------------

                    NavigationBarItem(

                        selected =
                            selectedTab == 2,

                        onClick = {

                            selectedTab = 2
                        },

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.LibraryMusic,

                                contentDescription =
                                    "Library"
                            )
                        },

                        label = {

                            Text("Library")
                        },

                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFB9D8FF),
                            selectedTextColor = Color(0xFFF2F7FF),
                            indicatorColor = Color(0xFF203653),
                            unselectedIconColor = Color(0xFF91A4BE),
                            unselectedTextColor = Color(0xFF91A4BE)
                        )
                    )
                }

            }
        }
    ) { innerPadding ->


        // =================================================
        // HOME TAB
        // =================================================

        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(durationMillis = 280),
            label = "tab_transition"
        ) { tab ->
            when (tab) {
                0 -> {

                    HomeScreen(

                        songs =
                            homeSongs,

                        teluguMassSongs =
                            teluguMassSongs,

                        tamilMassSongs =
                            tamilMassSongs,

                        recentlyPlayed =
                            recentlyPlayed,

                        currentSong =
                            currentSong,

                        isPlaying =
                            isPlaying,

                        homeMixes = homeMixesSnapshot.orEmpty(),
                        onShuffleHomeMixes = {
                            homeMixesSnapshot = createHomeMixesSnapshot(System.currentTimeMillis())
                        },

                        // -----------------------------------------
                        // SEARCH BUTTON
                        // -----------------------------------------

                        onSearchClick = {

                            selectedTab =
                                1
                        },


                        // -----------------------------------------
                        // SONG CLICK
                        // -----------------------------------------

                        onSongClick = {

                                song ->

                            val queue =
                                when {
                                    teluguMassSongs.any { it.id == song.id } ->
                                        teluguMassSongs

                                    tamilMassSongs.any { it.id == song.id } ->
                                        tamilMassSongs

                                    else ->
                                        homeSongs
                                }

                            val index =
                                queue.indexOfFirst {
                                    it.id == song.id
                                }

                            if (index >= 0) {
                                playSong(
                                    song,
                                    index,
                                    queue
                                )
                            }
                        },


                        innerPadding = innerPadding,

// SONG OPTIONS CALLBACKS
                        playlists = playlists,

                        onPlayNext = { song ->
                            addSongToPlayNext(song)
                        },

                        onAddToQueue = { song ->
                            addSongToQueue(song)
                        },

                        onAddToPlaylist = { song, playlistId ->
                            playlistScope.launch {
                                playlistRepository.addSongToPlaylist(
                                    playlistId,
                                    song
                                )

                                Toast.makeText(
                                    context,
                                    "Song added to playlist",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },

                        onToggleLike = { song ->
                            toggleLikedSong(song)
                        }

                    )



                }
                1 -> {

                    // =============================================
                    // SEARCH TAB
                    // =============================================

                    SearchScreen(

                        searchText =
                            searchText,

                        onSearchTextChange = { newText ->
                            searchText = newText

                            // Automatically search while typing
                            viewModel.searchSongs(newText)
                        },

                        songs =
                            songs,

                        recentlyPlayed =
                            recentlyPlayed,

                        recentSearches = recentSearches,
                        onRecentSearch = { query -> rememberRecentSearch(query) },

                        isLoading =
                            isLoading,

                        error =
                            error,

                        currentSong =
                            currentSong,

                        isPlaying =
                            isPlaying,


                        // -----------------------------------------
                        // SEARCH
                        // -----------------------------------------

                        onSearch = { query ->
                            viewModel.searchSongs(
                                query = query,
                                immediate = true
                            )
                        },


                        // -----------------------------------------
                        // SONG CLICK
                        // -----------------------------------------

                        onSongClick = {

                                song ->

                            val index =
                                songs.indexOfFirst {

                                    it.id ==
                                            song.id
                                }


                            if (
                                index >= 0
                            ) {

                                playSong(

                                    song,

                                    index,

                                    songs
                                )
                            }
                        },


                        onLoadMore = {
                            viewModel.loadMoreSongs()
                        },

                        listState =
                            searchListState,

                        innerPadding = innerPadding,

                        playlists = playlists,
                        onPlayNext = { addSongToPlayNext(it) },
                        onAddToQueue = { addSongToQueue(it) },

                        onAddToPlaylist = { song, playlistId ->
                            playlistScope.launch {
                                playlistRepository.addSongToPlaylist(playlistId, song)

                                Toast.makeText(
                                    context,
                                    "Song added to playlist",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },

                        onToggleLike = { toggleLikedSong(it) }

                    )
                }
                else -> {

                    LibraryScreen(

                        likedSongs = likedSongs,
                        playlists = playlists,
                        recentlyPlayed = recentlyPlayed,
                        downloadedSongs = downloadedSongs,

                        onDownloadedSongClick = { song ->

                            val index = downloadedSongs.indexOfFirst {
                                it.id == song.id
                            }

                            if (index >= 0) {
                                playSong(
                                    song,
                                    index,
                                    downloadedSongs.toList()
                                )
                            }
                        },

                        onImportAudio = {
                            importAudioLauncher.launch(arrayOf("audio/*"))
                        },

                        onDeleteDownloadedSong = { song ->

                            offlineScope.launch {

                                try {
                                    withContext(Dispatchers.IO) {
                                        audioLibraryStore.deleteSong(song)
                                    }

                                    downloadedSongs.removeAll {
                                        it.id == song.id
                                    }

                                    Toast.makeText(
                                        context,
                                        "Downloaded file deleted",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } catch (error: Exception) {

                                    Toast.makeText(
                                        context,
                                        "Could not delete file",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },

                        currentSong = currentSong,
                        isPlaying = isPlaying,

                        onPlaylistSongClick = { song, queue ->

                            val index = queue.indexOfFirst {
                                it.id == song.id
                            }

                            if (index >= 0) {
                                playSong(song, index, queue)
                            }
                        },

                        onSongClick = { song ->

                            val queue = when {

                                likedSongs.any { it.id == song.id } ->
                                    likedSongs.toList()

                                recentlyPlayed.any { it.id == song.id } ->
                                    recentlyPlayed

                                else ->
                                    songs
                            }

                            val index = queue.indexOfFirst {
                                it.id == song.id
                            }

                            if (index >= 0) {
                                playSong(song, index, queue)
                            }
                        },

                        // =============================================
                        // CREATE PLAYLIST
                        // =============================================

                        onCreatePlaylist = { name ->

                            val cleanName = name.trim()

                            if (
                                cleanName.isNotEmpty() &&
                                playlists.none {
                                    it.name.equals(cleanName, ignoreCase = true)
                                }
                            ) {

                                playlistScope.launch {

                                    playlistRepository.createPlaylist(cleanName)
                                }
                            }
                        },

                        // =============================================
                        // ADD SONG TO PLAYLIST
                        // =============================================

                        onAddSongToPlaylist = { song, playlistId ->

                            playlistScope.launch {

                                playlistRepository.addSongToPlaylist(
                                    playlistId = playlistId,
                                    song = song
                                )
                            }
                        },

                        // =============================================
                        // DELETE PLAYLIST
                        // =============================================

                        onDeletePlaylist = { playlistId ->
                            playlistScope.launch {
                                playlistRepository.deletePlaylist(playlistId)
                            }
                        },

// ADD THIS IMMEDIATELY AFTER onDeletePlaylist
                        onRenamePlaylist = { playlistId, newName ->
                            playlistScope.launch {
                                try {
                                    playlistRepository.renamePlaylist(
                                        playlistId,
                                        newName
                                    )

                                    Toast.makeText(
                                        context,
                                        "Playlist renamed successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } catch (error: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Rename failed: ${error.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },


                        // =============================================
                        // REMOVE SONG FROM PLAYLIST
                        // =============================================

                        onRemoveSongFromPlaylist = { playlistId, songId ->

                            playlistScope.launch {

                                playlistRepository.removeSongFromPlaylist(
                                    playlistId = playlistId,
                                    songId = songId
                                )
                            }
                        },

                        // =============================================
                        // MOVE SONG BETWEEN PLAYLISTS
                        // =============================================

                        onMoveSongToPlaylist = { sourceId, song, destinationId ->

                            if (sourceId != destinationId) {

                                playlistScope.launch {

                                    playlistRepository.addSongToPlaylist(
                                        playlistId = destinationId,
                                        song = song
                                    )

                                    playlistRepository.removeSongFromPlaylist(
                                        playlistId = sourceId,
                                        songId = song.id
                                    )
                                }
                            }
                        },

                        // =============================================
                        // REORDER PLAYLIST SONGS
                        // =============================================

                        onReorderPlaylistSong = { playlistId, songId, newIndex ->
                            playlistScope.launch {
                                try {
                                    playlistRepository.reorderPlaylistSongs(
                                        playlistId = playlistId,
                                        songId = songId,
                                        newIndex = newIndex
                                    )
                                } catch (error: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Unable to reorder songs: ${error.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },


                        innerPadding = innerPadding,

                        onPlayNext = { addSongToPlayNext(it) },
                        onAddToQueue = { addSongToQueue(it) },
                        onToggleLike = { toggleLikedSong(it) },

                        onCreatePlaylistWithSong = { song ->
                            // Open the existing playlist creation flow
                            // We will connect this in the next step.
                        }
                    )
                }
            }
        }
    }

    // =====================================================
    // FULL NOW PLAYING
    // =====================================================

    AnimatedVisibility(
        visible = showFullPlayer && currentSong != null,
        enter = fadeIn(animationSpec = tween(260)) +
                slideInVertically(animationSpec = tween(260)) { height -> height / 5 },
        exit = fadeOut(animationSpec = tween(200)) +
                slideOutVertically(animationSpec = tween(200)) { height -> height / 5 }
    ) {
        if (currentSong != null) FullNowPlayingScreen(

            song =
                currentSong!!,

            isPlaying =
                isPlaying,

            currentPosition =
                currentPosition,

            duration =
                duration,

            isFavorite =
                isFavorite,

            shuffleEnabled =
                shuffleEnabled,

            repeatMode =
                repeatMode,


            // -----------------------------------------
            // BACK
            // -----------------------------------------

            onBack = {

                showFullPlayer =
                    false
            },


            // -----------------------------------------
            // PLAY / PAUSE
            // -----------------------------------------

            onPlayPause = {

                if (
                    isPlaying
                ) {

                    musicPlayer.pause()

                } else {

                    musicPlayer.resume()
                }
            },


            // -----------------------------------------
            // PREVIOUS
            // -----------------------------------------

            onPrevious = {

                playPrevious()
            },


            // -----------------------------------------
            // NEXT
            // -----------------------------------------

            onNext = {

                playNext()
            },


            // -----------------------------------------
            // SEEK
            // -----------------------------------------

            onSeek = { newPosition ->

                musicPlayer.seekTo(
                    (newPosition * 1000f).toLong()
                )
            },


            // -----------------------------------------
            // FAVORITE
            // -----------------------------------------

            onFavorite = {
                currentSong?.let { song ->
                    val index = likedSongs.indexOfFirst { it.id == song.id }
                    if (index >= 0) {
                        likedSongs.removeAt(index)
                        isFavorite = false
                    } else {
                        likedSongs.add(0, song)
                        isFavorite = true
                    }
                }
            },


            // -----------------------------------------
            // SHUFFLE
            // -----------------------------------------

            onShuffle = {

                shuffleEnabled =
                    !shuffleEnabled
            },



            // -----------------------------------------
            // REPEAT
            // -----------------------------------------

            onRepeat = {

                repeatMode =

                    when (
                        repeatMode
                    ) {

                        RepeatMode.OFF ->
                            RepeatMode.ONE

                        RepeatMode.ONE ->
                            RepeatMode.ALL

                        RepeatMode.ALL ->
                            RepeatMode.OFF
                    }

                val playerRepeatMode = when (repeatMode) {
                    RepeatMode.OFF -> Player.REPEAT_MODE_OFF
                    RepeatMode.ONE -> Player.REPEAT_MODE_ONE
                    RepeatMode.ALL -> Player.REPEAT_MODE_ALL
                }
                musicPlayer.setRepeatMode(playerRepeatMode)
            },


            // -----------------------------------------
            // MORE MENU
            // -----------------------------------------

            showMoreMenu =
                showMoreMenu,

            onMoreMenuChange = {

                showMoreMenu =
                    it
            },

            showSleepTimer =
                showSleepTimer,

            onSleepTimerChange = {
                showSleepTimer = it
            },

            onSetSleepTimer = { minutes ->
                // A new selection replaces the previous timer. Null means Off.
                sleepTimerEndTimeMillis = minutes?.let {
                    val safeMinutes = it.coerceAtLeast(0)
                    if (safeMinutes > 0) {
                        lastSleepTimerMinutes = safeMinutes
                        sleepTimerPreferences.edit()
                            .putInt("last_duration_minutes", safeMinutes).apply()
                    }
                    System.currentTimeMillis() + safeMinutes * 60_000L
                }

                // Selecting a minute timer or Off cancels End of Song mode.
                sleepTimerEndOfSong = false
            },
            onSetEndOfSong = {
                // End of Song mode cancels any minute-based timer.
                sleepTimerEndTimeMillis = null
                sleepTimerRemainingSeconds = null
                sleepTimerEndOfSong = true
            },

            sleepTimerRemainingSeconds =
                sleepTimerRemainingSeconds,
            sleepTimerEndAction = sleepTimerEndAction,
            onSleepTimerEndActionChange = { action ->
                sleepTimerEndAction = action
                sleepTimerPreferences.edit().putString("end_action", action).apply()
            },
            savedSleepTimerPresets = savedSleepTimerPresets,
            onSaveSleepTimerPreset = { saveSleepTimerPreset(it) },
            onRemoveSleepTimerPreset = { removeSleepTimerPreset(it) },
            lastSleepTimerMinutes = lastSleepTimerMinutes,

            playlists = playlists,

            upcomingSongs = if (currentSongIndex < playbackQueue.lastIndex) {
                playbackQueue.drop((currentSongIndex + 1).coerceAtLeast(0))
            } else {
                val catalogueIndex = songs.indexOfFirst { it.id == currentSong?.id }
                if (catalogueIndex >= 0) songs.drop(catalogueIndex + 1) else emptyList()
            },

            onPlayUpcomingSong = { selectedSong ->
                val activeQueue = if (playbackQueue.indexOfFirst { it.id == selectedSong.id } >= 0) {
                    playbackQueue
                } else {
                    songs
                }
                val selectedIndex = activeQueue.indexOfFirst { it.id == selectedSong.id }
                if (selectedIndex >= 0) {
                    playSong(selectedSong, selectedIndex, activeQueue)
                }
            },

            isOffline = currentSong?.id?.startsWith("offline:") == true,

            onImportAudio = {
                importAudioLauncher.launch(arrayOf("audio/*"))
            },

            onDownloadAuthorizedAudio = { directAudioUrl ->
                val playingSong = currentSong
                if (playingSong != null) {
                    offlineScope.launch {
                        try {
                            val saved = withContext(Dispatchers.IO) {
                                audioLibraryStore.downloadAuthorizedAudio(
                                    directAudioUrl = directAudioUrl,
                                    title = playingSong.title,
                                    artist = playingSong.artist,
                                    artworkUrl = playingSong.artworkUrl
                                )
                            }
                            downloadedSongs.removeAll { it.id == saved.id }
                            downloadedSongs.add(0, saved)
                            Toast.makeText(
                                context,
                                "Downloaded for offline playback",
                                Toast.LENGTH_SHORT
                            ).show()
                        } catch (error: Exception) {
                            Toast.makeText(
                                context,
                                "Download failed: ${error.message ?: "Check the URL"}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            },

            onAddSongToPlaylist = { song, playlistId ->
                playlistScope.launch {
                    try {
                        playlistRepository.addSongToPlaylist(playlistId, song)

                        Toast.makeText(
                            context,
                            "Song added to playlist",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (error: Exception) {
                        Toast.makeText(
                            context,
                            "Failed to add song: ${error.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },

            onCreatePlaylistWithSong = { requestedName, playingSong ->
                val cleanName = requestedName.trim()

                if (cleanName.isNotEmpty()) {
                    playlistScope.launch {
                        try {
                            // Check whether a playlist with this name already exists
                            val existingPlaylist = playlists.firstOrNull {
                                it.name.equals(cleanName, ignoreCase = true)
                            }

                            if (existingPlaylist != null) {

                                playlistRepository.addSongToPlaylist(
                                    existingPlaylist.id,
                                    playingSong
                                )

                                Toast.makeText(
                                    context,
                                    "Song added to ${existingPlaylist.name}",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } else {

                                // Create playlist in Room and get its ID
                                val newPlaylistId =
                                    playlistRepository.createPlaylist(cleanName)

                                // Add currently playing song
                                playlistRepository.addSongToPlaylist(
                                    newPlaylistId,
                                    playingSong
                                )

                                Toast.makeText(
                                    context,
                                    "Playlist created and song added",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        } catch (error: Exception) {
                            Toast.makeText(
                                context,
                                "Failed: ${error.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            },
        )


    }
}





@Composable
fun SongOptionsMenu(
    song: Song,
    isLiked: Boolean,
    playlists: List<MusicPlaylist>,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song, String) -> Unit,
    onCreatePlaylist: (Song) -> Unit,
    onToggleLike: (Song) -> Unit
) {
    val context = LocalContext.current

    var expanded by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    var showPlaylistMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                Icons.Default.MoreVert,
                contentDescription = "Song options",
                tint = Color(0xFFB8C7DA)
            )
        }

        // Main options menu
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color(0xFF111D30)
        ) {
            DropdownMenuItem(
                text = { Text("Play Next", color = Color.White) },
                onClick = {
                    expanded = false
                    onPlayNext(song)
                }
            )

            DropdownMenuItem(
                text = { Text("Add to Queue", color = Color.White) },
                onClick = {
                    expanded = false
                    onAddToQueue(song)
                }
            )

            DropdownMenuItem(
                text = { Text("Add to Playlist", color = Color.White) },
                onClick = {
                    expanded = false
                    showPlaylistMenu = true
                }
            )

            DropdownMenuItem(
                text = {
                    Text(
                        if (isLiked) "Unlike" else "Like",
                        color = Color.White
                    )
                },
                onClick = {
                    expanded = false
                    onToggleLike(song)
                }
            )

            DropdownMenuItem(
                text = { Text("Share", color = Color.White) },
                onClick = {
                    expanded = false

                    val shareText = buildString {
                        append(song.title)
                        append(" - ")
                        append(song.artist)

                        if (!song.permalink.isNullOrBlank() &&
                            !song.id.startsWith("offline:")
                        ) {
                            append("\n")
                            append(song.permalink)
                        }
                    }

                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_SEND
                    ).apply {
                        type = "text/plain"
                        putExtra(
                            android.content.Intent.EXTRA_TEXT,
                            shareText
                        )
                    }

                    context.startActivity(
                        android.content.Intent.createChooser(
                            intent,
                            "Share song"
                        )
                    )
                }
            )

            // Song Details is inside the main menu
            DropdownMenuItem(
                text = { Text("Song Details", color = Color.White) },
                onClick = {
                    expanded = false
                    showDetails = true
                }
            )
        }

        // Playlist submenu
        DropdownMenu(
            expanded = showPlaylistMenu,
            onDismissRequest = { showPlaylistMenu = false },
            containerColor = Color(0xFF111D30)
        ) {
            if (playlists.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text("Create a playlist", color = Color.White)
                    },
                    onClick = {
                        showPlaylistMenu = false
                        onCreatePlaylist(song)
                    }
                )
            } else {
                playlists.forEach { playlist ->
                    DropdownMenuItem(
                        text = {
                            Text(playlist.name, color = Color.White)
                        },
                        onClick = {
                            showPlaylistMenu = false
                            onAddToPlaylist(song, playlist.id)
                        }
                    )
                }

                DropdownMenuItem(
                    text = {
                        Text(
                            "Create new playlist",
                            color = Color(0xFF9CCBFF)
                        )
                    },
                    onClick = {
                        showPlaylistMenu = false
                        onCreatePlaylist(song)
                    }
                )
            }
        }
    }

    // Song details dialog
    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            containerColor = Color(0xFF111D30),
            title = {
                Text(song.title, color = Color.White)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Artist: ${song.artist}",
                        color = Color(0xFFB8C7DA)
                    )

                    Text(
                        "Duration: ${formatDuration(song.duration)}",
                        color = Color(0xFFB8C7DA)
                    )

                    Text(
                        "Genre: ${song.genre ?: "Unknown"}",
                        color = Color(0xFFB8C7DA)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDetails = false }
                ) {
                    Text("Close")
                }
            }
        )
    }
}


// =========================================================
// HOME SCREEN
// =========================================================

@Composable
fun HomeScreen(
    songs: List<Song>,
    teluguMassSongs: List<Song>,
    tamilMassSongs: List<Song>,
    recentlyPlayed: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    homeMixes: List<Triple<String, String, List<Song>>>,
    onShuffleHomeMixes: () -> Unit,
    onSearchClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    innerPadding: androidx.compose.foundation.layout.PaddingValues,

    playlists: List<MusicPlaylist> = emptyList(),
    onPlayNext: (Song) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onAddToPlaylist: (Song, String) -> Unit = { _, _ -> },
    onToggleLike: (Song) -> Unit = {},
    onCreatePlaylist: (Song) -> Unit = {}
) {
    // Refresh the greeting periodically so it follows the device's local time.
    var currentHour by remember {
        mutableIntStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY))
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        }
    }

    val greeting = when (currentHour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }
    val greetingEmoji = when (currentHour) {
        in 5..11 -> "☀️"
        in 12..16 -> "👋"
        in 17..20 -> "🌆"
        else -> "🌙"
    }

    // A layered midnight gradient with soft ambient colour glows gives the
    // Home screen depth without competing with album artwork.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080D19),
                        Color(0xFF101A2B),
                        Color(0xFF0B1220),
                        Color(0xFF080D18)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = 175.dp, y = 70.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x553D8BFF), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(42.dp)
        )
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-115).dp, y = 510.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x4437D6C0), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(48.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 22.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        text = "$greeting $greetingEmoji",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Find the soundtrack for your moment.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSearchClick() },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xCC1D2A40)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 19.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search songs",
                            tint = Color(0xFF9EDCFF),
                            modifier = Modifier.size(27.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Search your music",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF2F7FF)
                            )
                            Text(
                                text = "Songs, artists and albums",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB7C8DD)
                            )
                        }
                    }
                }
            }

            if (homeMixes.isNotEmpty()) {
                items(
                    items = homeMixes,
                    key = { "home_mix_${it.first}" }
                ) { mix ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (mix.first == "Made for you") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    HomeSectionHeading(title = mix.first, subtitle = mix.second)
                                }
                                Text(
                                    text = "Shuffle  ↻",
                                    color = Color(0xFF9EDCFF),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { onShuffleHomeMixes() }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            HomeSectionHeading(title = mix.first, subtitle = mix.second)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(
                                items = mix.third,
                                key = { song -> "${mix.first}_${song.id}" }
                            ) { song ->
                                QuickPickCard(song = song, onClick = { onSongClick(song) })
                            }
                        }
                    }
                }
            } else {
                item { EmptyHomeCard(onSearchClick = onSearchClick) }
            }

            if (recentlyPlayed.isNotEmpty()) {
                item {
                    HomeSectionHeading(
                        title = "Pick up where you left off",
                        subtitle = "Recently played"
                    )
                }
                items(items = recentlyPlayed.take(8), key = { "recent_${it.id}" }) { song ->
                    SongListItem(
                        song = song,
                        isCurrentSong = currentSong?.id == song.id,
                        isPlaying = isPlaying,
                        onClick = { onSongClick(song) },

                        isLiked = false,
                        playlists = playlists,
                        onPlayNext = onPlayNext,
                        onAddToQueue = onAddToQueue,
                        onAddToPlaylist = onAddToPlaylist,
                        onToggleLike = onToggleLike
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xCC17263A))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "A little more music?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF2F7FF)
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "Explore something new. Search for a song, artist or mood.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB7C8DD)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "EXPLORE MUSIC  →",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF83DCCF),
                            modifier = Modifier.clickable { onSearchClick() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// =========================================================
// QUICK PICK CARD
// =========================================================

@Composable
fun QuickPickCard(

    song: Song,

    onClick: () -> Unit

) {

    Card(

        modifier =
            Modifier
                .width(155.dp)
                .clickable {
                    onClick()
                },

        shape =
            RoundedCornerShape(
                18.dp
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xCC1A2638)
        )
    ) {

        Column(

            modifier =
                Modifier.padding(
                    10.dp
                )
        ) {

            AsyncImage(

                model =
                    rememberHighQualityArtworkRequest(song.artworkUrl),

                contentDescription =
                    song.title,

                modifier =
                    Modifier
                        .fillMaxWidth(0.90f)
                        .aspectRatio(1f)
                        .clip(
                            RoundedCornerShape(
                                22.dp
                            )
                        ),

                contentScale =
                    ContentScale.Crop
            )


            Spacer(
                modifier =
                    Modifier.height(
                        9.dp
                    )
            )


            Text(

                text =
                    song.title,

                fontWeight =
                    FontWeight.SemiBold,

                maxLines =
                    1,

                overflow =
                    TextOverflow.Ellipsis,
                color = Color(0xFFF2F6FC)
            )


            Spacer(
                modifier =
                    Modifier.height(
                        3.dp
                    )
            )


            Text(

                text =
                    song.artist,

                style =
                    MaterialTheme
                        .typography
                        .bodySmall,

                color = Color(0xFFB8C7D9),

                maxLines =
                    1,

                overflow =
                    TextOverflow.Ellipsis
            )
        }
    }
}


// =========================================================
// EMPTY HOME
// =========================================================

@Composable
fun EmptyHomeCard(

    onSearchClick: () -> Unit

) {

    Card(

        modifier =
            Modifier
                .fillMaxWidth()
                .clickable {
                    onSearchClick()
                },

        shape =
            RoundedCornerShape(
                20.dp
            )
    ) {

        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        24.dp
                    ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Icon(

                imageVector =
                    Icons.Default.Search,

                contentDescription =
                    "Search",

                modifier =
                    Modifier.size(
                        42.dp
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(
                        12.dp
                    )
            )


            Text(

                text =
                    "Start discovering",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium,

                fontWeight =
                    FontWeight.Bold,
                color = Color(0xFFF2F7FF)
            )


            Spacer(
                modifier =
                    Modifier.height(
                        5.dp
                    )
            )


            Text(

                text =
                    "Search for songs to build your Quick Picks.",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }
    }
}


// =========================================================
// SEARCH SCREEN
// =========================================================


@Composable
fun SearchScreen(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    songs: List<Song>,
    recentlyPlayed: List<Song>,
    recentSearches: List<String>,
    onRecentSearch: (String) -> Unit,
    isLoading: Boolean,
    error: String?,
    currentSong: Song?,
    isPlaying: Boolean,
    onSearch: (String) -> Unit,
    onSongClick: (Song) -> Unit,
    listState: LazyListState,
    onLoadMore: () -> Unit,
    innerPadding: androidx.compose.foundation.layout.PaddingValues,

    playlists: List<MusicPlaylist> = emptyList(),
    onPlayNext: (Song) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onAddToPlaylist: (Song, String) -> Unit = { _, _ -> },
    onToggleLike: (Song) -> Unit = {},
    onCreatePlaylist: (Song) -> Unit = {}
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    fun submitSearch(query: String = searchText) {
        val cleaned = query.trim()
        if (cleaned.isNotEmpty()) {
            onRecentSearch(cleaned)
            if (query != searchText) onSearchTextChange(query)
            onSearch(cleaned)
            keyboardController?.hide()
        }
    }

    // Load another page only while actual search results are being shown.
    LaunchedEffect(listState, songs.size, searchText, isLoading) {
        if (searchText.isNotBlank() && songs.isNotEmpty() && !isLoading) {
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            }.distinctUntilChanged().collect { lastVisibleItemIndex ->
                if (lastVisibleItemIndex != null && lastVisibleItemIndex >= songs.size - 5) {
                    onLoadMore()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080D19),
                        Color(0xFF101A2B),
                        Color(0xFF0B1220),
                        Color(0xFF080D18)
                    )
                )
            )
            .padding(innerPadding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp)
        ) {
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF2F7FF)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Find songs and artists you love",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFB7C8DD)
            )
            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                placeholder = {
                    Text(
                        "Search songs, artists...",
                        color = Color(0xFF9EADC2)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFFD7E6FA)
                    )
                },
                trailingIcon = {
                    if (searchText.isNotBlank()) {
                        IconButton(onClick = { submitSearch() }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Submit search",
                                tint = Color(0xFFB9D8FF)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFFF2F7FF),
                    unfocusedTextColor = Color(0xFFF2F7FF),
                    cursorColor = Color(0xFFB9D8FF),
                    focusedBorderColor = Color(0xFF8CBFFF),
                    unfocusedBorderColor = Color(0xFF40536F),
                    focusedPlaceholderColor = Color(0xFF9EADC2),
                    unfocusedPlaceholderColor = Color(0xFF9EADC2),
                    focusedLeadingIconColor = Color(0xFFD7E6FA),
                    unfocusedLeadingIconColor = Color(0xFFD7E6FA)
                )
            )
        }

        when {
            isLoading -> SearchLoadingState()
            error != null -> SearchErrorState(message = error, onRetry = { submitSearch() })
            searchText.isNotBlank() && songs.isNotEmpty() -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Search Results",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF2F7FF),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(items = songs, key = { it.id }) { song ->
                            SongCard(
                                song = song,
                                isCurrentSong = currentSong?.id == song.id,
                                isPlaying = isPlaying,
                                onPlayClick = { onSongClick(song) },
                                onPauseClick = { },

                                // Three-dot menu callbacks
                                playlists = playlists,
                                onPlayNext = onPlayNext,
                                onAddToQueue = onAddToQueue,
                                onAddToPlaylist = onAddToPlaylist,
                                onCreatePlaylist = onCreatePlaylist,
                                onToggleLike = onToggleLike
                            )
                        }
                    }
                }
            }
            searchText.isNotBlank() && songs.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 44.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF8FA8C8), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No songs found", color = Color(0xFFF2F7FF), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Try another song or artist name.", color = Color(0xFFB7C8DD), style = MaterialTheme.typography.bodyMedium)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "Recently searched",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF2F7FF),
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp)
                        )
                        if (recentSearches.isEmpty()) {
                            Text(
                                "Your recent searches will appear here.",
                                color = Color(0xFF9EADC2),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )
                        } else {
                            recentSearches.take(5).forEach { query ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { submitSearch(query) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xCC17263A))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFB9D8FF))
                                        Spacer(Modifier.width(12.dp))
                                        Text(query, color = Color(0xFFEAF2FF), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 10.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Recently played",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF2F7FF)
                                )
                                Text("Your last 5 songs", color = Color(0xFFB7C8DD), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    if (recentlyPlayed.isEmpty()) {
                        item {
                            Text(
                                "Your recently played songs will appear here.",
                                color = Color(0xFF9EADC2),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                            )
                        }
                    } else {
                        items(items = recentlyPlayed.take(5), key = { "search_recent_${it.id}" }) { song ->
                            SongCard(
                                song = song,
                                isCurrentSong = currentSong?.id == song.id,
                                isPlaying = isPlaying,
                                onPlayClick = { onSongClick(song) },
                                onPauseClick = { },

                                // Three-dot menu callbacks
                                playlists = playlists,
                                onPlayNext = onPlayNext,
                                onAddToQueue = onAddToQueue,
                                onAddToPlaylist = onAddToPlaylist,
                                onCreatePlaylist = onCreatePlaylist,
                                onToggleLike = onToggleLike
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================
// SEARCH LOADING
// =========================================================

@Composable
fun SearchLoadingState() {

    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    top = 60.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        CircularProgressIndicator()


        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )


        Text(

            text =
                "Searching...",

            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )
    }
}


// =========================================================
// SEARCH EMPTY
// =========================================================

@Composable
fun SearchEmptyState() {

    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    top = 60.dp,
                    start = 30.dp,
                    end = 30.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Icon(

            imageVector =
                Icons.Default.Search,

            contentDescription =
                "Search",

            modifier =
                Modifier.size(
                    52.dp
                )
        )


        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )


        Text(

            text =
                "Find your music",

            style =
                MaterialTheme
                    .typography
                    .titleLarge,

            fontWeight =
                FontWeight.Bold,
            color = Color(0xFFF2F7FF)
        )


        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )


        Text(

            text =
                "Search for a song, artist, or album to get started.",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )
    }
}


// =========================================================
// SEARCH ERROR
// =========================================================

@Composable
fun SearchErrorState(

    message: String,

    onRetry: () -> Unit

) {

    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    top = 60.dp,
                    start = 30.dp,
                    end = 30.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(

            text =
                "Something went wrong",

            style =
                MaterialTheme
                    .typography
                    .titleLarge,

            fontWeight =
                FontWeight.Bold
        )


        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )


        Text(

            text =
                message,

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .error
        )


        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )


        Text(

            text =
                "Tap Search to try again.",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium
        )
    }
}


// Request the largest artwork variant exposed by common music image CDNs.
// Audius uses path sizes such as /150x150.jpg; YouTube Music commonly uses
// Google image suffixes such as =w120-h120-l90-rj. Unknown URL formats are
// deliberately left unchanged rather than guessing an unsupported endpoint.
private fun highQualityArtworkUrl(url: String?): String? {
    if (url.isNullOrBlank()) return null

    var upgraded = url

    val audiusSizePattern = Regex(
        """/\d{2,4}x\d{2,4}(?=[./?#]|$)""",
        RegexOption.IGNORE_CASE
    )
    upgraded = audiusSizePattern.replace(upgraded) { "/1000x1000" }

    val youtubeDimensionsPattern = Regex(
        """=w\d+-h\d+(?:-[A-Za-z0-9-]+)?""",
        RegexOption.IGNORE_CASE
    )
    upgraded = youtubeDimensionsPattern.replace(upgraded) { "=w1000-h1000" }

    val googleImageSizePattern = Regex(
        """=s\d+(?:-[A-Za-z0-9-]+)?""",
        RegexOption.IGNORE_CASE
    )
    upgraded = googleImageSizePattern.replace(upgraded) { "=s1000" }

    return upgraded
}

// Ask Coil for the original dimensions returned by the image server instead
// of decoding a smaller thumbnail and stretching it in the Now Playing view.
@Composable
private fun rememberHighQualityArtworkRequest(url: String?): ImageRequest? {
    val context = LocalContext.current
    val resolvedUrl = highQualityArtworkUrl(url)

    return remember(resolvedUrl) {
        resolvedUrl?.let { artworkUrl ->
            ImageRequest.Builder(context)
                .data(artworkUrl)
                .build()
        }
    }
}

// =========================================================
// SONG CARD
// =========================================================

@Composable
fun SongCard(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    playlists: List<MusicPlaylist> = emptyList(),
    onPlayNext: (Song) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onAddToPlaylist: (Song, String) -> Unit = { _, _ -> },
    onCreatePlaylist: (Song) -> Unit = {},
    onToggleLike: (Song) -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPlayClick)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = rememberHighQualityArtworkRequest(song.artworkUrl),
                contentDescription = song.title,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrentSong) Color(0xFF55D889) else Color(0xFFF2F7FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB7C8DD),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatDuration(song.duration),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF91A8C4)
            )
            SongOptionsMenu(
                song = song,
                isLiked = false,
                playlists = playlists,
                onPlayNext = onPlayNext,
                onAddToQueue = onAddToQueue,
                onAddToPlaylist = onAddToPlaylist,
                onCreatePlaylist = onCreatePlaylist,
                onToggleLike = onToggleLike
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = 68.dp)
                .height(0.7.dp)
                .background(Color(0xFF29364A))
        )
    }
}

@Composable
fun SongListItem(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    isLiked: Boolean = false,
    playlists: List<MusicPlaylist> = emptyList(),
    onPlayNext: (Song) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onAddToPlaylist: (Song, String) -> Unit = { _, _ -> },
    onCreatePlaylist: (Song) -> Unit = {},
    onToggleLike: (Song) -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = rememberHighQualityArtworkRequest(song.artworkUrl),
                contentDescription = song.title,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrentSong) Color(0xFF55D889) else Color(0xFFF2F7FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB7C8DD),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SongOptionsMenu(
                song = song,
                isLiked = isLiked,
                playlists = playlists,
                onPlayNext = onPlayNext,
                onAddToQueue = onAddToQueue,
                onAddToPlaylist = onAddToPlaylist,
                onCreatePlaylist = onCreatePlaylist,
                onToggleLike = onToggleLike
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = 66.dp)
                .height(0.7.dp)
                .background(Color(0xFF29364A))
        )
    }
}


// =========================================================
// MINI PLAYER
// =========================================================

// =====================================================
// MINI PLAYER
// =====================================================

// =====================================================
// MINI PLAYER
// =====================================================

@Composable
fun MiniPlayer(

    song: Song,

    isPlaying: Boolean,

    onOpen: () -> Unit,

    onPreviousClick: () -> Unit,

    onPlayPauseClick: () -> Unit,

    onNextClick: () -> Unit

) {

    Card(

        modifier =
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),

        shape =
            RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = 0.dp,
                bottomEnd = 0.dp
            ),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF101A2B)
        ),
        border = BorderStroke(1.dp, Color(0x334A78B8))
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpen()
                    }
                    .padding(
                        start = 12.dp,
                        end = 6.dp,
                        top = 8.dp,
                        bottom = 8.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            // =================================================
            // ARTWORK
            // =================================================

            AsyncImage(

                model =
                    rememberHighQualityArtworkRequest(song.artworkUrl),

                contentDescription =
                    song.title,

                modifier =
                    Modifier
                        .size(52.dp)
                        .clip(
                            RoundedCornerShape(
                                10.dp
                            )
                        ),

                contentScale =
                    ContentScale.Crop
            )


            Spacer(
                modifier =
                    Modifier.width(
                        10.dp
                    )
            )


            // =================================================
            // SONG INFORMATION
            // =================================================

            Column(

                modifier =
                    Modifier.weight(
                        1f
                    )
            ) {

                Text(

                    text =
                        song.title,

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall,

                    fontWeight =
                        FontWeight.Bold,

                    color = Color(0xFFF2F7FF),

                    maxLines =
                        1,

                    overflow =
                        TextOverflow.Ellipsis
                )


                Text(

                    text =
                        song.artist,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color = Color(0xFFB7C8DD),

                    maxLines =
                        1,

                    overflow =
                        TextOverflow.Ellipsis
                )
            }


            // =================================================
            // PREVIOUS
            // =================================================

            IconButton(

                onClick = {
                    onPreviousClick()
                }
            ) {

                Icon(

                    tint = Color(0xFFEAF2FF),

                    imageVector =
                        Icons.Default.SkipPrevious,

                    contentDescription =
                        "Previous"
                )
            }


            // =================================================
            // PLAY / PAUSE
            // =================================================

            IconButton(

                onClick = {
                    onPlayPauseClick()
                }
            ) {

                Icon(

                    tint = Color(0xFFEAF2FF),

                    imageVector =
                        if (isPlaying) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },

                    contentDescription =
                        if (isPlaying) {
                            "Pause"
                        } else {
                            "Play"
                        }
                )
            }


            // =================================================
            // NEXT
            // =================================================

            IconButton(

                onClick = {
                    onNextClick()
                }
            ) {

                Icon(

                    tint = Color(0xFFEAF2FF),

                    imageVector =
                        Icons.Default.SkipNext,

                    contentDescription =
                        "Next"
                )
            }
        }
    }
}

// =====================================================
// FULL NOW PLAYING SCREEN
// =====================================================

@Composable
fun FullNowPlayingScreen(

    song: Song,

    isPlaying: Boolean,

    currentPosition: Float,

    duration: Float,

    isFavorite: Boolean,

    onBack: () -> Unit,

    onPlayPause: () -> Unit,

    onPrevious: () -> Unit,

    onNext: () -> Unit,

    onSeek: (Float) -> Unit,

    onFavorite: () -> Unit,

    onMoreMenuChange: (Boolean) -> Unit = {},

    onRepeat: () -> Unit,

    onShuffle: () -> Unit,

    repeatMode: RepeatMode = RepeatMode.OFF,

    showMoreMenu: Boolean = false,

    shuffleEnabled: Boolean = false,

    isOffline: Boolean = false,

    showSleepTimer: Boolean = false,

    onSleepTimerChange: (Boolean) -> Unit = {},

    onSetSleepTimer: (Int?) -> Unit = {},

    onSetEndOfSong: () -> Unit = {},

    sleepTimerRemainingSeconds: Long? = null,
    sleepTimerEndAction: String = "STOP",
    onSleepTimerEndActionChange: (String) -> Unit = {},
    savedSleepTimerPresets: List<Int> = emptyList(),
    onSaveSleepTimerPreset: (Int) -> Unit = {},
    onRemoveSleepTimerPreset: (Int) -> Unit = {},
    lastSleepTimerMinutes: Int = 15,

    playlists: List<MusicPlaylist> = emptyList(),

    onAddSongToPlaylist: (Song, String) -> Unit = { _, _ -> },

    onCreatePlaylistWithSong: (String, Song) -> Unit = { _, _ -> },

    upcomingSongs: List<Song> = emptyList(),

    onPlayUpcomingSong: (Song) -> Unit = {},

    onImportAudio: () -> Unit = {},

    onDownloadAuthorizedAudio: (String) -> Unit = {},

    ) {

    // =================================================
    // SAFE DURATION
    // =================================================

    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showExpandedUpNext by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = showExpandedUpNext) {
        showExpandedUpNext = false
    }
    var newPlaylistName by rememberSaveable { mutableStateOf("") }
    var showProviderUrlDialog by remember { mutableStateOf(false) }
    var authorizedAudioUrl by remember { mutableStateOf("") }

    val safeDuration =
        duration.coerceAtLeast(1f)


    val progress =
        (
                currentPosition /
                        safeDuration
                )
            .coerceIn(
                0f,
                1f
            )


    // =================================================
    // MAIN SCREEN
    // =================================================

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF080D19),
                            Color(0xFF101A2B),
                            Color(0xFF0B1220),
                            Color(0xFF080D18)
                        )
                    )
                )
                .padding(horizontal = 24.dp)
        ) {

            // =========================================
            // TOP BLACK SPACE
            // =========================================

            Spacer(
                modifier = Modifier.height(45.dp)
            )

            // =========================================
// HEADER
// =========================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBack
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text =
                                if (isOffline)
                                    "Enjoying From"
                                else
                                    "Now Playing",

                            color = Color.White,

                            fontSize = 18.sp,

                            fontWeight = FontWeight.SemiBold
                        )

                        if (isOffline) {
                            Text(
                                text = "Offline",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp
                            )
                        }

                        // Compact live countdown directly below the Now Playing title.
                        // Tapping it reopens the timer controls.
                        if (sleepTimerRemainingSeconds != null) {
                            val remaining = sleepTimerRemainingSeconds.coerceAtLeast(0L)
                            Text(
                                text = "◷  Sleep timer  %02d:%02d".format(
                                    remaining / 60,
                                    remaining % 60
                                ),
                                color = Color(0xFFFFB4A8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF263449))
                                    .clickable { onSleepTimerChange(true) }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // =========================================
                // MORE MENU
                // =========================================

                Box {

                    IconButton(
                        onClick = {
                            onMoreMenuChange(!showMoreMenu)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = {
                            onMoreMenuChange(false)
                        },
                        containerColor = Color(0xFF111D30),
                        tonalElevation = 10.dp,
                        shape = RoundedCornerShape(18.dp)
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Add to playlist", color = Color(0xFFF2F7FF))
                            },
                            onClick = {
                                onMoreMenuChange(false)
                                showAddToPlaylistDialog = true
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Import audio from phone", color = Color(0xFFF2F7FF))
                            },
                            onClick = {
                                onMoreMenuChange(false)
                                onImportAudio()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Download from authorized provider", color = Color(0xFFF2F7FF))
                            },
                            onClick = {
                                onMoreMenuChange(false)
                                authorizedAudioUrl = ""
                                showProviderUrlDialog = true
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("Sleep Timer", color = Color(0xFFF2F7FF))
                            },
                            onClick = {
                                onMoreMenuChange(false)
                                onSleepTimerChange(true)
                            }
                        )
                    }
                }
            }

            if (showSleepTimer) {
                var customHours by rememberSaveable { mutableStateOf("0") }
                var customMinutes by rememberSaveable { mutableStateOf(lastSleepTimerMinutes.toString()) }
                val customTotalMinutes = (customHours.toIntOrNull() ?: 0) * 60 +
                        (customMinutes.toIntOrNull() ?: 0)

                AlertDialog(
                    onDismissRequest = { onSleepTimerChange(false) },
                    title = {
                        Column {
                            Text("Sleep Timer", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F7FC))
                            if (sleepTimerRemainingSeconds != null) {
                                val remaining = sleepTimerRemainingSeconds.coerceAtLeast(0L)
                                Text("Remaining: %02d:%02d".format(remaining / 60, remaining % 60),
                                    color = Color(0xFFFFB4A8), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Quick timer", color = Color(0xFFB9C7DA), fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf(5, 10, 15).forEach { mins ->
                                    TextButton(onClick = { onSetSleepTimer(mins); onSleepTimerChange(false) }) {
                                        Text("${mins}m")
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf(30, 45, 60).forEach { mins ->
                                    TextButton(onClick = { onSetSleepTimer(mins); onSleepTimerChange(false) }) {
                                        Text("${mins}m")
                                    }
                                }
                            }
                            if (savedSleepTimerPresets.isNotEmpty()) {
                                Text("Saved presets", color = Color(0xFFB9C7DA), fontWeight = FontWeight.SemiBold)
                                savedSleepTimerPresets.forEach { mins ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(modifier = Modifier.weight(1f), onClick = {
                                            onSetSleepTimer(mins); onSleepTimerChange(false)
                                        }) { Text(if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins} minutes") }
                                        IconButton(onClick = { onRemoveSleepTimerPreset(mins) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove preset",
                                                tint = Color(0xFFFFB4A8))
                                        }
                                    }
                                }
                            }
                            Text("Custom duration", color = Color(0xFFB9C7DA), fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(value = customHours, onValueChange = {
                                    customHours = it.filter(Char::isDigit).take(3)
                                }, label = { Text("Hours") }, modifier = Modifier.weight(1f),
                                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = customMinutes, onValueChange = {
                                    customMinutes = it.filter(Char::isDigit).take(2)
                                }, label = { Text("Minutes") }, modifier = Modifier.weight(1f),
                                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                TextButton(enabled = customTotalMinutes > 0 && customTotalMinutes <= 10080,
                                    onClick = { onSaveSleepTimerPreset(customTotalMinutes) }) {
                                    Text("Save preset")
                                }
                                TextButton(enabled = customTotalMinutes > 0 && customTotalMinutes <= 10080,
                                    onClick = { onSetSleepTimer(customTotalMinutes); onSleepTimerChange(false) }) {
                                    Text("Start custom")
                                }
                            }
                            Text("When timer ends", color = Color(0xFFB9C7DA), fontWeight = FontWeight.SemiBold)
                            listOf("STOP" to "Stop playback", "END_SONG" to "End of current song", "FADE" to "Fade out and stop").forEach { (value, label) ->
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable { onSleepTimerEndActionChange(value) }.padding(vertical = 3.dp)) {
                                    androidx.compose.material3.RadioButton(selected = sleepTimerEndAction == value,
                                        onClick = { onSleepTimerEndActionChange(value) })
                                    Text(label, color = Color(0xFFE6EDF7))
                                }
                            }
                            TextButton(onClick = { onSetSleepTimer(null); onSetEndOfSong(); onSleepTimerChange(false) }) {
                                Text("End of current song now")
                            }
                            TextButton(onClick = { onSetSleepTimer(null); onSleepTimerChange(false) }) {
                                Text("Turn timer off", color = Color(0xFFFFB4A8))
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { onSleepTimerChange(false) }) { Text("Close") } },
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color(0xFF172235),
                    titleContentColor = Color(0xFFF4F7FC),
                    textContentColor = Color(0xFFD5DEEF)
                )
            }

            // =========================================
            // GAP AFTER HEADER
            // =========================================

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            // =========================================
            // YOUR EXISTING ALBUM ART STARTS HERE
            // =========================================

            // =====================================================
            // SPACE BETWEEN HEADER AND THUMBNAIL
            // =====================================================

            Spacer(
                modifier =
                    Modifier.height(22.dp)
            )

            // =====================================================
            // YOUR EXISTING CONTENT STARTS HERE
            // =====================================================

            // =================================================
            // ALBUM ARTWORK
            // =================================================

            Box(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 4.dp
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                AsyncImage(

                    model =
                        rememberHighQualityArtworkRequest(song.artworkUrl),

                    contentDescription =
                        song.title,

                    contentScale =
                        ContentScale.Crop,

                    modifier =
                        Modifier
                            .fillMaxWidth(
                                0.88f
                            )
                            .aspectRatio(
                                1f
                            )
                            .clip(
                                RoundedCornerShape(
                                    24.dp
                                )
                            )
                )
            }


            // =================================================
            // SPACE AFTER ARTWORK
            // =================================================

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )


            // =================================================
            // SONG INFORMATION
            // =================================================

            Row(

                modifier =
                    Modifier
                        .fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {


                // -------------------------------------------------
                // TITLE + ARTIST
                // -------------------------------------------------

                Column(

                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    Text(

                        text =
                            song.title,

                        color =
                            Color.White,

                        fontSize =
                            22.sp,

                        fontWeight =
                            FontWeight.SemiBold,

                        maxLines =
                            2,

                        overflow =
                            TextOverflow.Ellipsis
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                5.dp
                            )
                    )

                    Text(

                        text =
                            song.artist,

                        color =
                            Color.White.copy(
                                alpha = 0.70f
                            ),

                        fontSize =
                            16.sp,

                        maxLines =
                            1,

                        overflow =
                            TextOverflow.Ellipsis
                    )
                }


                // -------------------------------------------------
                // FAVORITE
                // -------------------------------------------------

                IconButton(

                    onClick =
                        onFavorite,

                    modifier =
                        Modifier.size(
                            50.dp
                        )
                ) {

                    Icon(

                        imageVector =
                            if (isFavorite) {

                                Icons.Default.Favorite

                            } else {

                                Icons.Default.FavoriteBorder
                            },

                        contentDescription =
                            "Favorite",

                        tint =
                            if (isFavorite) {

                                Color(0xFF20D760)

                            } else {

                                Color.White
                            },

                        modifier =
                            Modifier.size(
                                30.dp
                            )
                    )
                }
            }


            // =================================================
            // PROGRESS BAR
            // =================================================

            Spacer(
                modifier =
                    Modifier.height(
                        14.dp
                    )
            )

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(

                    text =
                        formatDuration(
                            currentPosition
                                .toLong()
                        ),

                    color =
                        Color.White.copy(
                            alpha = 0.75f
                        ),

                    fontSize =
                        14.sp
                )

                Text(

                    text =
                        formatDuration(
                            duration
                                .toLong()
                        ),

                    color =
                        Color.White.copy(
                            alpha = 0.75f
                        ),

                    fontSize =
                        14.sp
                )
            }


            // =====================================================
// PROFESSIONAL MUSIC PROGRESS BAR
// =====================================================

            val safeDuration =
                duration.coerceAtLeast(
                    0.1f
                )

            val safePosition =
                currentPosition.coerceIn(
                    0f,
                    safeDuration
                )

            val progress =
                (
                        safePosition /
                                safeDuration
                        ).coerceIn(
                        0f,
                        1f
                    )

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
            ) {

                // =================================================
                // PROGRESS BAR
                // =================================================

                Canvas(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .pointerInput(safeDuration) {

                                detectTapGestures { offset ->

                                    val newPosition =
                                        (
                                                offset.x /
                                                        size.width
                                                )
                                            .coerceIn(
                                                0f,
                                                1f
                                            )

                                    onSeek(
                                        newPosition *
                                                safeDuration
                                    )
                                }
                            }
                ) {

                    val barHeight =
                        5.dp.toPx()

                    val centerY =
                        size.height / 2f

                    val startX =
                        0f

                    val endX =
                        size.width

                    // ---------------------------------------------
                    // INACTIVE TRACK
                    // ---------------------------------------------

                    drawRoundRect(
                        color =
                            Color.White.copy(
                                alpha = 0.25f
                            ),

                        topLeft =
                            Offset(
                                startX,
                                centerY -
                                        barHeight / 2f
                            ),

                        size =
                            Size(
                                endX - startX,
                                barHeight
                            ),

                        cornerRadius =
                            CornerRadius(
                                barHeight / 2f
                            )
                    )

                    // ---------------------------------------------
                    // ACTIVE TRACK
                    // ---------------------------------------------

                    if (progress > 0f) {

                        drawRoundRect(
                            color =
                                Color(
                                    0xFF1ED760
                                ),

                            topLeft =
                                Offset(
                                    startX,
                                    centerY -
                                            barHeight / 2f
                                ),

                            size =
                                Size(
                                    (endX - startX) *
                                            progress,

                                    barHeight
                                ),

                            cornerRadius =
                                CornerRadius(
                                    barHeight / 2f
                                )
                        )
                    }

                    // ---------------------------------------------
                    // THUMB
                    // ---------------------------------------------

                    drawCircle(
                        color =
                            Color(
                                0xFF1ED760
                            ),

                        radius =
                            6.dp.toPx(),

                        center =
                            Offset(
                                x =
                                    (endX - startX) *
                                            progress,

                                y =
                                    centerY
                            )
                    )
                }


                // =================================================
                // TIME LABELS
                // =================================================

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 2.dp
                            ),

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {




                }
            }

            // =================================================
            // PLAYER CONTROLS
            // =================================================

            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            Row(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(
                            78.dp
                        ),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                // =================================================
// REPEAT
// =================================================

                IconButton(

                    onClick =
                        onRepeat,

                    modifier =
                        Modifier.size(
                            52.dp
                        )
                ) {

                    Icon(

                        imageVector =
                            when (repeatMode) {
                                RepeatMode.ONE ->
                                    Icons.Default.RepeatOne

                                RepeatMode.OFF,
                                RepeatMode.ALL ->
                                    Icons.Default.Repeat
                            },

                        contentDescription =
                            when (repeatMode) {
                                RepeatMode.OFF -> "Repeat off"
                                RepeatMode.ONE -> "Repeat one"
                                RepeatMode.ALL -> "Repeat all"
                            },

                        tint =
                            if (repeatMode != RepeatMode.OFF) {
                                Color(0xFF20D760)
                            } else {
                                Color.White.copy(alpha = 0.65f)
                            },

                        modifier =
                            Modifier.size(
                                30.dp
                            )
                    )
                }



                // =================================================
                // PREVIOUS
                // =================================================

                IconButton(

                    onClick =
                        onPrevious,

                    modifier =
                        Modifier.size(
                            52.dp
                        )
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.SkipPrevious,

                        contentDescription =
                            "Previous",

                        tint =
                            Color.White,

                        modifier =
                            Modifier.size(
                                38.dp
                            )
                    )
                }


                // =================================================
                // PLAY / PAUSE
                // =================================================

                Box(

                    modifier =
                        Modifier
                            .size(
                                72.dp
                            )
                            .clip(
                                CircleShape
                            )
                            .background(
                                Color(
                                    0xFF20D760
                                )
                            )
                            .clickable {

                                onPlayPause()
                            },

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(

                        imageVector =
                            if (isPlaying) {

                                Icons.Default.Pause

                            } else {

                                Icons.Default.PlayArrow
                            },

                        contentDescription =
                            if (isPlaying) {

                                "Pause"

                            } else {

                                "Play"
                            },

                        tint =
                            Color.White,

                        modifier =
                            Modifier.size(
                                40.dp
                            )
                    )
                }


                // =================================================
                // NEXT
                // =================================================

                IconButton(

                    onClick =
                        onNext,

                    modifier =
                        Modifier.size(
                            52.dp
                        )
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.SkipNext,

                        contentDescription =
                            "Next",

                        tint =
                            Color.White,

                        modifier =
                            Modifier.size(
                                38.dp
                            )
                    )
                }


                // =================================================
                // SHUFFLE
                // =================================================

                IconButton(

                    onClick =
                        onShuffle,

                    modifier =
                        Modifier.size(
                            52.dp
                        )
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Shuffle,

                        contentDescription =
                            "Shuffle",

                        tint =
                            if (shuffleEnabled) {

                                Color(
                                    0xFF20D760
                                )

                            } else {

                                Color.White
                            },

                        modifier =
                            Modifier.size(
                                30.dp
                            )
                    )
                }
            }



            // =================================================
            // LYRICS
            // =================================================

            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            Row(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Lyrics action
                        }
                        .padding(
                            vertical = 10.dp
                        ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(

                    imageVector =
                        Icons.Default.ClosedCaption,

                    contentDescription =
                        "Lyrics",

                    tint =
                        Color.White,

                    modifier =
                        Modifier.size(
                            28.dp
                        )
                )

                Spacer(
                    modifier =
                        Modifier.width(
                            12.dp
                        )
                )

                Text(

                    text =
                        "Lyrics",

                    color =
                        Color.White,

                    fontSize =
                        18.sp,

                    fontWeight =
                        FontWeight.Medium
                )
            }


            // =================================================
            // UP NEXT
            // =================================================

            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            Box(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(
                                topStart = 28.dp,
                                topEnd = 28.dp
                            )
                        )
                        .background(
                            Color.White.copy(
                                alpha = 0.06f
                            )
                        )
                        .clickable { showExpandedUpNext = true }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, dragAmount ->
                                    if (dragAmount < -8f) {
                                        showExpandedUpNext = true
                                    }
                                }
                            )
                        }
                        .padding(
                            top = 14.dp,
                            bottom = 24.dp
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                Column(

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    // -----------------------------------------
                    // HANDLE
                    // -----------------------------------------

                    Box(

                        modifier =
                            Modifier
                                .width(
                                    70.dp
                                )
                                .height(
                                    5.dp
                                )
                                .clip(
                                    RoundedCornerShape(
                                        10.dp
                                    )
                                )
                                .background(
                                    Color.White.copy(
                                        alpha = 0.55f
                                    )
                                )
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    // -----------------------------------------
                    // UP NEXT TEXT
                    // -----------------------------------------

                    Text(

                        text =
                            "Up Next",

                        color =
                            Color.White,

                        fontSize =
                            21.sp,

                        fontWeight =
                            FontWeight.Medium
                    )
                }
            }


            // =================================================
            // BOTTOM SPACE
            // =================================================

            Spacer(
                modifier =
                    Modifier.height(
                        12.dp
                    )
            )
        }

        AnimatedVisibility(
            visible = showExpandedUpNext,
            enter = fadeIn(animationSpec = tween(240)) +
                    slideInVertically(animationSpec = tween(240)) { height -> height / 8 },
            exit = fadeOut(animationSpec = tween(180)) +
                    slideOutVertically(animationSpec = tween(180)) { height -> height / 8 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF080D19),
                                Color(0xFF101A2B),
                                Color(0xFF0B1220),
                                Color(0xFF080D18)
                            )
                        )
                    )
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 42.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showExpandedUpNext = false }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Close Up Next",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Up Next",
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${upcomingSongs.size} upcoming songs",
                            color = Color(0xFFB8C7DA),
                            fontSize = 14.sp
                        )
                    }
                }

                if (upcomingSongs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.QueueMusic,
                                contentDescription = null,
                                tint = Color(0xFF8FA9C9),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No upcoming songs",
                                color = Color(0xFFF2F7FF),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Play a playlist or album to build your queue.",
                                color = Color(0xFFB8C7DA),
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(upcomingSongs, key = { "up_next_${it.id}" }) { nextSong ->
                            SongListItem(
                                song = nextSong,
                                isCurrentSong = false,
                                isPlaying = false,
                                onClick = {
                                    showExpandedUpNext = false
                                    onPlayUpcomingSong(nextSong)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // =============================================
    // ADD CURRENT SONG TO A PLAYLIST
    // =============================================

    if (showAddToPlaylistDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddToPlaylistDialog = false
            },
            containerColor = Color(0xFF111D30),
            titleContentColor = Color(0xFFF2F7FF),
            textContentColor = Color(0xFFB9CBE2),
            title = {
                Text(
                    "Add to playlist",
                    color = Color(0xFFF2F7FF),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (playlists.isEmpty()) {
                        Text(
                            "You haven't created a playlist yet. Create one now and this song will be added automatically.",
                            color = Color(0xFFB9CBE2)
                        )
                    } else {
                        Text(
                            "Choose a playlist for ${song.title}",
                            color = Color(0xFFB9CBE2)
                        )
                        playlists.forEach { playlist ->
                            TextButton(
                                onClick = {
                                    onAddSongToPlaylist(song, playlist.id)
                                    showAddToPlaylistDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QueueMusic,
                                        contentDescription = null,
                                        tint = Color(0xFF9CCBFF)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            playlist.name,
                                            color = Color(0xFFF2F7FF),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "${playlist.songs.size} songs",
                                            color = Color(0xFF9FB2CC),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            showAddToPlaylistDialog = false
                            newPlaylistName = ""
                            showCreatePlaylistDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color(0xFF8FC5FF)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Create new playlist",
                                color = Color(0xFF9CCBFF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddToPlaylistDialog = false }) {
                    Text("Close", color = Color(0xFF9CCBFF))
                }
            }
        )
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreatePlaylistDialog = false
                newPlaylistName = ""
            },
            containerColor = Color(0xFF111D30),
            titleContentColor = Color(0xFFF2F7FF),
            textContentColor = Color(0xFFB9CBE2),
            title = {
                Text(
                    "Create playlist",
                    color = Color(0xFFF2F7FF),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "The currently playing song will be added to this playlist.",
                        color = Color(0xFFB9CBE2)
                    )
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Playlist name", color = Color(0xFFB9CBE2)) },
                        placeholder = { Text("e.g. My favourites", color = Color(0xFF8296B2)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8FC5FF),
                            unfocusedBorderColor = Color(0xFF536783),
                            cursorColor = Color(0xFF8FC5FF)
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newPlaylistName.isNotBlank(),
                    onClick = {
                        onCreatePlaylistWithSong(newPlaylistName.trim(), song)
                        newPlaylistName = ""
                        showCreatePlaylistDialog = false
                    }
                ) {
                    Text("Create & add song", color = Color(0xFF9CCBFF))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreatePlaylistDialog = false
                        newPlaylistName = ""
                    }
                ) {
                    Text("Cancel", color = Color(0xFFB9CBE2))
                }
            }
        )
    }

    // =============================================
    // AUTHORIZED PROVIDER DOWNLOAD
    // =============================================

    if (showProviderUrlDialog) {
        AlertDialog(
            onDismissRequest = {
                showProviderUrlDialog = false
            },
            title = {
                Text("Download for offline playback")
            },
            text = {
                Column {
                    Text(
                        "Paste a direct HTTPS audio download URL supplied by a provider " +
                                "that permits offline downloads. YouTube Music streaming URLs " +
                                "are not valid download links."
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = authorizedAudioUrl,
                        onValueChange = { authorizedAudioUrl = it },
                        label = { Text("Authorized audio URL") },
                        placeholder = { Text("https://provider.example/audio-file") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = authorizedAudioUrl.startsWith("https://"),
                    onClick = {
                        onDownloadAuthorizedAudio(authorizedAudioUrl.trim())
                        showProviderUrlDialog = false
                        authorizedAudioUrl = ""
                    }
                ) {
                    Text("Download")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showProviderUrlDialog = false
                        authorizedAudioUrl = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// =========================================================
// FORMAT DURATION
// =========================================================

// =====================================================
// FORMAT DURATION
// =====================================================

fun formatDuration(
    seconds: Long
): String {

    val totalSeconds =
        seconds.coerceAtLeast(0L)

    val minutes =
        totalSeconds / 60

    val remainingSeconds =
        totalSeconds % 60

    return String.format(
        "%d:%02d",
        minutes,
        remainingSeconds
    )
}



// =========================================================
// LIBRARY SCREEN - dark collection layout
// =========================================================


@Composable
fun LibraryScreen(
    likedSongs: List<Song>,
    playlists: List<MusicPlaylist>,
    recentlyPlayed: List<Song>,
    downloadedSongs: List<Song> = emptyList(),
    onDownloadedSongClick: (Song) -> Unit = {},
    onDeleteDownloadedSong: (Song) -> Unit = {},
    onImportAudio: () -> Unit = {},
    currentSong: Song?,
    isPlaying: Boolean,
    onSongClick: (Song) -> Unit,
    onPlaylistSongClick: (Song, List<Song>) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddSongToPlaylist: (Song, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onRemoveSongFromPlaylist: (String, String) -> Unit = { _, _ -> },
    onMoveSongToPlaylist: (String, Song, String) -> Unit = { _, _, _ -> },
    onReorderPlaylistSong: (String, String, Int) -> Unit = { _, _, _ -> },
    innerPadding: PaddingValues,

    onPlayNext: (Song) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onToggleLike: (Song) -> Unit = {},
    onCreatePlaylistWithSong: (Song) -> Unit = {}
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("") }
    var isGridView by rememberSaveable { mutableStateOf(true) }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }
    var expandedSection by rememberSaveable { mutableStateOf("") }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSongForPlaylist by remember { mutableStateOf<Song?>(null) }

    var showRenameDialog by remember { mutableStateOf(false) }
    var renamePlaylistId by remember { mutableStateOf<String?>(null) }
    var renamePlaylistName by remember { mutableStateOf("") }

    val query = searchQuery.trim().lowercase()

    val filteredLiked = likedSongs.filter {
        query.isBlank() ||
                it.title.lowercase().contains(query) ||
                it.artist.lowercase().contains(query)
    }

    val filteredDownloads = downloadedSongs.filter {
        query.isBlank() ||
                it.title.lowercase().contains(query) ||
                it.artist.lowercase().contains(query)
    }

    val filteredPlaylists = playlists.filter {
        query.isBlank() || it.name.lowercase().contains(query)
    }.let { list ->
        if (newestFirst) list else list.reversed()
    }

    BackHandler(
        enabled = expandedSection.isNotBlank() || selectedPlaylistId != null
    ) {
        if (selectedPlaylistId != null) {
            selectedPlaylistId = null
        } else {
            expandedSection = ""
        }
    }

    val selectedPlaylist = playlists.firstOrNull {
        it.id == selectedPlaylistId
    }

    if (selectedPlaylist != null) {

        LibraryUserPlaylistDetailScreen(
            playlist = selectedPlaylist,

            innerPadding = innerPadding,
            currentSong = currentSong,
            isPlaying = isPlaying,
            playlists = playlists,
            likedSongs = likedSongs,

            onBack = { selectedPlaylistId = null },
            onSongClick = { song ->
                onPlaylistSongClick(song, selectedPlaylist.songs)
            },
            onRemoveSong = { song ->
                onRemoveSongFromPlaylist(selectedPlaylist.id, song.id)
            },
            onMoveSong = { song, destinationId ->
                onMoveSongToPlaylist(
                    selectedPlaylist.id,
                    song,
                    destinationId
                )
            },
            onReorderSong = { song, newIndex ->
                onReorderPlaylistSong(
                    selectedPlaylist.id,
                    song.id,
                    newIndex
                )
            },
            onPlayNext = onPlayNext,
            onAddToQueue = onAddToQueue,
            onAddToPlaylist = onAddSongToPlaylist,
            onCreatePlaylist = onCreatePlaylistWithSong,
            onToggleLike = onToggleLike



        )

    } else if (
        expandedSection == "liked" ||
        expandedSection == "downloads"
    ) {

        LibraryAutoPlaylistDetailScreen(
            title = if (expandedSection == "liked")
                "Liked songs" else "Downloaded songs",

            songs = if (expandedSection == "liked")
                filteredLiked else filteredDownloads,

            innerPadding = innerPadding,
            currentSong = currentSong,
            isPlaying = isPlaying,
            isDownloads = expandedSection == "downloads",
            onBack = { expandedSection = "" },

            onSongClick = if (expandedSection == "liked")
                onSongClick else onDownloadedSongClick,

            onDeleteDownloadedSong = onDeleteDownloadedSong,
            onImportAudio = onImportAudio,
            playlists = playlists,
            onAddSongToPlaylist = onAddSongToPlaylist,
            onCreatePlaylist = { showCreateDialog = true },
            onPlayNext = onPlayNext,
            onAddToQueue = onAddToQueue,
            onToggleLike = onToggleLike,
            onCreatePlaylistWithSong = onCreatePlaylistWithSong
        )

    } else {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize(animationSpec = tween(260))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF080D19),
                            Color(0xFF101A2B),
                            Color(0xFF0B1220),
                            Color(0xFF080D18)
                        )
                    )
                )
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 28.dp
            ),

            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Search bar and settings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(32.dp),
                        placeholder = {
                            Text("Search", color = Color(0xFFB8BAC5))
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFFE3E4EC)
                            )
                        },
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF14151B),
                            unfocusedContainerColor = Color(0xFF14151B),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White
                        )
                    )

                    Box {
                        IconButton(
                            onClick = { showSettingsMenu = true }
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Library settings",
                                tint = Color(0xFFE5E5EF)
                            )
                        }

                        DropdownMenu(
                            expanded = showSettingsMenu,
                            onDismissRequest = {
                                showSettingsMenu = false
                            },
                            containerColor = Color(0xFF111D30),
                            tonalElevation = 10.dp,
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Import audio",
                                        color = Color(0xFFF2F7FF)
                                    )
                                },
                                onClick = {
                                    showSettingsMenu = false
                                    onImportAudio()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = null,
                                        tint = Color(0xFFB9D8FF)
                                    )
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Create playlist",
                                        color = Color(0xFFF2F7FF)
                                    )
                                },
                                onClick = {
                                    showSettingsMenu = false
                                    showCreateDialog = true
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.PlaylistAdd,
                                        contentDescription = null,
                                        tint = Color(0xFFB9D8FF)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Filters and grid/list toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Albums", "Artists", "Playlists").forEach { filter ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(13.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (selectedFilter == filter)
                                        Color(0xFFB8B8D8)
                                    else Color(0xFF454650),
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .background(
                                    if (selectedFilter == filter)
                                        Color(0xFF28283B)
                                    else Color.Transparent
                                )
                                .clickable {
                                    selectedFilter =
                                        if (selectedFilter == filter) ""
                                        else filter
                                }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 10.dp
                                )
                        ) {
                            Text(
                                filter,
                                color = Color(0xFFE4E4EC),
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    IconButton(
                        onClick = { isGridView = !isGridView }
                    ) {
                        Icon(
                            Icons.Default.Apps,
                            contentDescription = "Toggle grid or list",
                            tint = Color(0xFFE3E4EC),
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }
            }

            // Sort row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { newestFirst = !newestFirst },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Date added",
                        color = Color(0xFFC7C9FF),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        if (newestFirst) "↓" else "↑",
                        color = Color(0xFFC7C9FF),
                        fontSize = 22.sp
                    )
                }
            }

            // Liked songs and downloads cards
            if (
                selectedFilter.isBlank() ||
                selectedFilter == "Albums" ||
                selectedFilter == "Artists"
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        LibraryAutoPlaylistCard(
                            title = "Liked songs",
                            icon = Icons.Default.Favorite,
                            subtitle = "Auto playlist",
                            grid = isGridView,
                            modifier = Modifier.weight(1f),
                            onClick = { expandedSection = "liked" }
                        )

                        LibraryAutoPlaylistCard(
                            title = "Downloaded songs",
                            icon = Icons.Default.Download,
                            subtitle = "Auto playlist",
                            grid = isGridView,
                            modifier = Modifier.weight(1f),
                            onClick = { expandedSection = "downloads" }
                        )
                    }
                }
            }

            // Liked songs
            if (expandedSection == "liked") {
                item {
                    Text(
                        "Liked songs  •  ${filteredLiked.size}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (filteredLiked.isEmpty()) {
                    item {
                        Text(
                            "Songs you like will appear here.",
                            color = Color(0xFFB8BAC5)
                        )
                    }
                } else {
                    items(
                        filteredLiked,
                        key = { "library_liked_${it.id}" }
                    ) { song ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.weight(1f)) {
                                SongListItem(
                                    song = song,
                                    isCurrentSong = currentSong?.id == song.id,
                                    isPlaying = isPlaying,
                                    onClick = { onSongClick(song) }
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = {
                                        selectedSongForPlaylist = song
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.PlaylistAdd,
                                        contentDescription = "Add to playlist",
                                        tint = Color.White
                                    )
                                }

                                DropdownMenu(
                                    expanded = selectedSongForPlaylist?.id == song.id,
                                    onDismissRequest = {
                                        selectedSongForPlaylist = null
                                    },
                                    containerColor = Color(0xFF111D30),
                                    tonalElevation = 10.dp,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    if (playlists.isEmpty()) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Create a playlist first",
                                                    color = Color(0xFFF2F7FF)
                                                )
                                            },
                                            onClick = {
                                                selectedSongForPlaylist = null
                                                showCreateDialog = true
                                            }
                                        )
                                    } else {
                                        playlists.forEach { playlist ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        playlist.name,
                                                        color = Color(0xFFF2F7FF)
                                                    )
                                                },
                                                onClick = {
                                                    onAddSongToPlaylist(
                                                        song,
                                                        playlist.id
                                                    )
                                                    selectedSongForPlaylist = null
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Downloaded songs
            if (expandedSection == "downloads") {
                item {
                    Text(
                        "Downloaded songs  •  ${filteredDownloads.size}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (filteredDownloads.isEmpty()) {
                    item {
                        Text(
                            "Import audio from your phone to listen offline.",
                            color = Color(0xFFB8BAC5)
                        )
                    }
                } else {
                    items(
                        filteredDownloads,
                        key = { "library_download_${it.id}" }
                    ) { song ->
                        SongListItem(
                            song = song,
                            isCurrentSong = currentSong?.id == song.id,
                            isPlaying = isPlaying,
                            onClick = { onDownloadedSongClick(song) }
                        )
                    }
                }

                item {
                    TextButton(onClick = onImportAudio) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = null
                        )
                        Text(
                            "Import audio",
                            color = Color(0xFFF2F7FF)
                        )
                    }
                }
            }

            // User playlists
            if (
                selectedFilter == "Playlists" ||
                selectedFilter.isBlank()
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Playlists",
                            modifier = Modifier.weight(1f),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = { showCreateDialog = true }
                        ) {
                            Icon(
                                Icons.Default.PlaylistAdd,
                                contentDescription = null,
                                tint = Color(0xFF9CCBFF)
                            )
                            Text(
                                "Create",
                                color = Color(0xFF9CCBFF)
                            )
                        }
                    }
                }

                if (filteredPlaylists.isEmpty()) {
                    item {
                        Text(
                            "Your playlists will appear here.",
                            color = Color(0xFFB8BAC5)
                        )
                    }
                } else if (isGridView) {

                    // Grid view
                    items(
                        filteredPlaylists.chunked(2),
                        key = { row ->
                            "playlist_grid_${row.first().id}"
                        }
                    ) { playlistRow ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            playlistRow.forEach { playlist ->

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box {
                                        LibraryUserPlaylistCard(
                                            playlist = playlist,
                                            grid = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = {
                                                selectedPlaylistId = playlist.id
                                            }
                                        )

                                        Row(
                                            modifier = Modifier.align(
                                                Alignment.TopEnd
                                            )
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    renamePlaylistId = playlist.id
                                                    renamePlaylistName = playlist.name
                                                    showRenameDialog = true
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Rename playlist",
                                                    tint = Color.White
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    onDeletePlaylist(playlist.id)
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete playlist",
                                                    tint = Color(0xFFD4D9E5)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (playlistRow.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                } else {

                    // List view
                    items(
                        filteredPlaylists,
                        key = { "library_playlist_${it.id}" }
                    ) { playlist ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LibraryUserPlaylistCard(
                                playlist = playlist,
                                grid = false,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    selectedPlaylistId = playlist.id
                                }
                            )

                            IconButton(
                                onClick = {
                                    renamePlaylistId = playlist.id
                                    renamePlaylistName = playlist.name
                                    showRenameDialog = true
                                }
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Rename playlist",
                                    tint = Color.White
                                )
                            }

                            IconButton(
                                onClick = {
                                    onDeletePlaylist(playlist.id)
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete playlist",
                                    tint = Color(0xFFD4D9E5)
                                )
                            }
                        }
                    }
                }
            }

            // Recently played
            if (
                selectedFilter.isBlank() &&
                recentlyPlayed.isNotEmpty()
            ) {
                item {
                    Text(
                        "Recently played",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(
                    recentlyPlayed,
                    key = { "library_recent_${it.id}" }
                ) { song ->
                    SongListItem(
                        song = song,
                        isCurrentSong = currentSong?.id == song.id,
                        isPlaying = isPlaying,
                        onClick = { onSongClick(song) }
                    )
                }
            }
        }
    }

    // Rename playlist dialog
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = {
                showRenameDialog = false
                renamePlaylistId = null
                renamePlaylistName = ""
            },

            title = {
                Text(
                    "Rename playlist",
                    color = Color(0xFFF2F7FF)
                )
            },

            text = {
                OutlinedTextField(
                    value = renamePlaylistName,
                    onValueChange = {
                        renamePlaylistName = it
                    },
                    singleLine = true,
                    label = {
                        Text("Playlist name")
                    },
                    placeholder = {
                        Text("Enter new name")
                    }
                )
            },

            confirmButton = {
                TextButton(
                    enabled = renamePlaylistName.isNotBlank(),
                    onClick = {
                        renamePlaylistId?.let { id ->
                            onRenamePlaylist(
                                id,
                                renamePlaylistName.trim()
                            )
                        }

                        showRenameDialog = false
                        renamePlaylistId = null
                        renamePlaylistName = ""
                    }
                ) {
                    Text("Save")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showRenameDialog = false
                        renamePlaylistId = null
                        renamePlaylistName = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Create playlist dialog
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                playlistName = ""
            },

            title = {
                Text(
                    "Create playlist",
                    color = Color(0xFFF2F7FF)
                )
            },

            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = {
                        playlistName = it
                    },
                    singleLine = true,
                    label = {
                        Text("Playlist name")
                    },
                    placeholder = {
                        Text("Enter playlist name")
                    }
                )
            },

            confirmButton = {
                TextButton(
                    enabled = playlistName.isNotBlank(),
                    onClick = {
                        onCreatePlaylist(playlistName.trim())
                        playlistName = ""
                        showCreateDialog = false
                    }
                ) {
                    Text("Create")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        playlistName = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}



@Composable
fun PlaylistThumbnail(
    playlist: MusicPlaylist,
    modifier: Modifier = Modifier
) {
    val artworkUrl = playlist.songs.firstOrNull()?.artworkUrl

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B2940)),
        contentAlignment = Alignment.Center
    ) {
        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = playlist.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = "Playlist",
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(42.dp)
            )
        }
    }
}


@Composable
private fun LibraryUserPlaylistCard(
    playlist: MusicPlaylist,
    grid: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val artworkUrl = playlist.songs.firstOrNull()?.artworkUrl

    if (grid) {
        Column(
            modifier = modifier.clickable(onClick = onClick)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A2A42)),
                contentAlignment = Alignment.Center
            ) {
                if (!artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = artworkUrl,
                        contentDescription = "${playlist.name} artwork",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.LibraryMusic,
                        contentDescription = null,
                        tint = Color(0xFFC8CAD5),
                        modifier = Modifier.size(76.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                playlist.name,
                color = Color(0xFFF0F4FC),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                "${playlist.songs.size} songs",
                color = Color(0xFFB8C7DA),
                fontSize = 14.sp
            )
        }
    } else {
        Card(
            modifier = modifier.clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xCC17263A)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1A2A42)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = artworkUrl,
                            contentDescription = "${playlist.name} artwork",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = Color(0xFFC8CAD5),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        playlist.name,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        "${playlist.songs.size} songs",
                        color = Color(0xFFB8C7DA),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}



@Composable
private fun LibraryUserPlaylistDetailScreen(
    playlist: MusicPlaylist,
    innerPadding: PaddingValues,
    currentSong: Song?,
    isPlaying: Boolean,
    playlists: List<MusicPlaylist>,
    likedSongs: List<Song>,
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onRemoveSong: (Song) -> Unit,
    onMoveSong: (Song, String) -> Unit,
    onReorderSong: (Song, Int) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song, String) -> Unit,
    onCreatePlaylist: (Song) -> Unit,
    onToggleLike: (Song) -> Unit
) {
    val listState = rememberLazyListState()

    val context = LocalContext.current

    var selectedSongForDetails by remember {
        mutableStateOf<Song?>(null)
    }

    var draggedSongId by remember {
        mutableStateOf<String?>(null)
    }

    var draggedOffset by remember {
        mutableFloatStateOf(0f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080D19),
                        Color(0xFF101A2B),
                        Color(0xFF0B1220),
                        Color(0xFF080D18)
                    )
                )
            )
            .padding(innerPadding)
    ) {

        // Playlist header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back to Library",
                    tint = Color.White
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    playlist.name,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    "${playlist.songs.size} songs",
                    color = Color(0xFFB8C7DA),
                    fontSize = 13.sp
                )
            }
        }

        if (playlist.songs.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "This playlist is empty. Add songs from Now Playing, Search, or Library.",
                    color = Color(0xFFB8C7DA)
                )
            }

        } else {

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(
                    items = playlist.songs,
                    key = { "playlist_${playlist.id}_${it.id}" }
                ) { song ->

                    var menuExpanded by remember(song.id) {
                        mutableStateOf(false)
                    }

                    val isDragging = draggedSongId == song.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .graphicsLayer {
                                translationY = if (isDragging) draggedOffset else 0f
                                shadowElevation = if (isDragging) 12.dp.toPx() else 0f
                            }
                            .pointerInput(song.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggedSongId = song.id
                                        draggedOffset = 0f
                                    },
                                    onDragEnd = {
                                        draggedSongId = null
                                        draggedOffset = 0f
                                    },
                                    onDragCancel = {
                                        draggedSongId = null
                                        draggedOffset = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()

                                        if (draggedSongId != song.id) {
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        draggedOffset += dragAmount.y

                                        val visibleItems =
                                            listState.layoutInfo.visibleItemsInfo

                                        val draggedItem = visibleItems.firstOrNull {
                                            it.key == "playlist_${playlist.id}_${song.id}"
                                        }

                                        if (draggedItem != null) {

                                            val draggedCenter =
                                                draggedItem.offset +
                                                        draggedItem.size / 2 +
                                                        draggedOffset

                                            val targetItem = visibleItems.firstOrNull {
                                                draggedCenter >= it.offset &&
                                                        draggedCenter <= it.offset + it.size
                                            }

                                            if (
                                                targetItem != null &&
                                                targetItem.index != draggedItem.index
                                            ) {
                                                onReorderSong(
                                                    song,
                                                    targetItem.index
                                                )

                                                draggedOffset = 0f
                                            }
                                        }
                                    }
                                )
                            },
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDragging) Color(0xFF263B59) else Color.Transparent
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isDragging) 8.dp else 0.dp
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 4.dp,
                                    vertical = 7.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            AsyncImage(
                                model = rememberHighQualityArtworkRequest(
                                    song.artworkUrl
                                ),
                                contentDescription = song.title,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        onSongClick(song)
                                    },
                                contentScale = ContentScale.Crop
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onSongClick(song)
                                    }
                            ) {
                                Text(
                                    song.title,
                                    color = Color(0xFFF2F7FF),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    song.artist,
                                    color = Color(0xFFB7C8DD),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }



                            // Drag handle

                            Text(
                                text = "☰",
                                color = Color(0xFFB8C7DA),
                                fontSize = 25.sp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            // Song options
                            Box {
                                IconButton(
                                    onClick = {
                                        menuExpanded = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.MoreVert,
                                        contentDescription = "Song options",
                                        tint = Color(0xFFB8C7DA)
                                    )
                                }

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = {
                                        menuExpanded = false
                                    },
                                    containerColor = Color(0xFF111D30)
                                ) {

                                    val currentIndex =
                                        playlist.songs.indexOfFirst {
                                            it.id == song.id
                                        }

                                    val isLiked = likedSongs.any { it.id == song.id }

// Play Next
                                    DropdownMenuItem(
                                        text = { Text("Play Next", color = Color.White) },
                                        onClick = {
                                            menuExpanded = false
                                            onPlayNext(song)
                                        }
                                    )

// Add to Queue
                                    DropdownMenuItem(
                                        text = { Text("Add to Queue", color = Color.White) },
                                        onClick = {
                                            menuExpanded = false
                                            onAddToQueue(song)
                                        }
                                    )

// Add to Playlist heading
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Add to Playlist",
                                                color = Color(0xFF9CCBFF),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        onClick = {},
                                        enabled = false
                                    )

// Existing playlists
                                    playlists
                                        .filter { it.id != playlist.id }
                                        .forEach { destination ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(destination.name, color = Color.White)
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    onAddToPlaylist(song, destination.id)
                                                }
                                            )
                                        }

// Create new playlist
                                    DropdownMenuItem(
                                        text = {
                                            Text("＋ Create new playlist", color = Color.White)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onCreatePlaylist(song)
                                        }
                                    )

// Like / Unlike
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (isLiked) "Unlike" else "Like",
                                                color = Color.White
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onToggleLike(song)
                                        }
                                    )

// Share
                                    DropdownMenuItem(
                                        text = { Text("Share", color = Color.White) },
                                        onClick = {
                                            menuExpanded = false

                                            val shareText = buildString {
                                                append(song.title)
                                                append(" - ")
                                                append(song.artist)

                                                if (!song.permalink.isNullOrBlank() &&
                                                    !song.id.startsWith("offline:")
                                                ) {
                                                    append("\n")
                                                    append(song.permalink)
                                                }
                                            }

                                            val shareIntent = android.content.Intent(
                                                android.content.Intent.ACTION_SEND
                                            ).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    android.content.Intent.EXTRA_TEXT,
                                                    shareText
                                                )
                                            }

                                            context.startActivity(
                                                android.content.Intent.createChooser(
                                                    shareIntent,
                                                    "Share song"
                                                )
                                            )
                                        }
                                    )

// Song Details
                                    DropdownMenuItem(
                                        text = { Text("Song Details", color = Color.White) },
                                        onClick = {
                                            menuExpanded = false
                                            selectedSongForDetails = song
                                        }
                                    )





                                    val otherPlaylists =
                                        playlists.filter {
                                            it.id != playlist.id
                                        }

                                    if (otherPlaylists.isNotEmpty()) {

                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Move to another playlist",
                                                    color = Color(0xFF9CCBFF),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            onClick = {},
                                            enabled = false
                                        )

                                        otherPlaylists.forEach { destination ->

                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        destination.name,
                                                        color = Color(0xFFF2F7FF),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    onMoveSong(
                                                        song,
                                                        destination.id
                                                    )
                                                }
                                            )
                                        }
                                    }

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Remove from playlist",
                                                color = Color(0xFFFFA9A0)
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onRemoveSong(song)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    selectedSongForDetails?.let { song ->
        AlertDialog(
            onDismissRequest = {
                selectedSongForDetails = null
            },
            containerColor = Color(0xFF111D30),
            title = {
                Text(song.title, color = Color.White)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Artist: ${song.artist}",
                        color = Color(0xFFB8C7DA)
                    )

                    Text(
                        "Duration: ${formatDuration(song.duration)}",
                        color = Color(0xFFB8C7DA)
                    )

                    Text(
                        "Genre: ${song.genre ?: "Unknown"}",
                        color = Color(0xFFB8C7DA)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedSongForDetails = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}


@Composable
private fun LibraryAutoPlaylistDetailScreen(
    title: String,
    songs: List<Song>,
    innerPadding: PaddingValues,
    currentSong: Song?,
    isPlaying: Boolean,
    isDownloads: Boolean,
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onDeleteDownloadedSong: (Song) -> Unit,
    onImportAudio: () -> Unit,
    playlists: List<MusicPlaylist>,
    onAddSongToPlaylist: (Song, String) -> Unit,
    onCreatePlaylist: () -> Unit,

    onPlayNext: (Song) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onToggleLike: (Song) -> Unit = {},
    onCreatePlaylistWithSong: (Song) -> Unit = {}
) {
    var selectedSongForPlaylist by remember { mutableStateOf<Song?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080D19),
                        Color(0xFF101A2B),
                        Color(0xFF0B1220),
                        Color(0xFF080D18)
                    )
                )
            )
            .padding(innerPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("${songs.size} songs", color = Color(0xFFB8BAC5), fontSize = 13.sp)
            }
        }

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isDownloads) "Downloaded songs will appear here. Import audio from your phone to listen offline."
                    else "Songs you like will appear here.",
                    color = Color(0xFFB8BAC5)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(songs, key = { "${if (isDownloads) "download" else "liked"}_${it.id}" }) { song ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            SongListItem(
                                song = song,
                                isCurrentSong = currentSong?.id == song.id,
                                isPlaying = isPlaying,
                                onClick = { onSongClick(song) }
                            )
                        }
                        if (isDownloads) {
                            IconButton(onClick = { onDeleteDownloadedSong(song) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete download", tint = Color(0xFFFF7777))
                            }
                        } else {
                            Box {
                                IconButton(onClick = { selectedSongForPlaylist = song }) {
                                    Icon(Icons.Default.PlaylistAdd, contentDescription = "Add to playlist", tint = Color.White)
                                }
                                DropdownMenu(
                                    expanded = selectedSongForPlaylist?.id == song.id,
                                    onDismissRequest = { selectedSongForPlaylist = null },
                                    containerColor = Color(0xFF111D30),
                                    tonalElevation = 10.dp,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    if (playlists.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("Create a playlist first", color = Color(0xFFF2F7FF)) },
                                            onClick = { selectedSongForPlaylist = null; onCreatePlaylist() }
                                        )
                                    } else {
                                        playlists.forEach { playlist ->
                                            DropdownMenuItem(
                                                text = { Text(playlist.name, color = Color(0xFFF2F7FF)) },
                                                onClick = {
                                                    onAddSongToPlaylist(song, playlist.id)
                                                    selectedSongForPlaylist = null
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (isDownloads) {
                    item {
                        TextButton(onClick = onImportAudio) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Text("Import audio", color = Color(0xFFF2F7FF))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryAutoPlaylistCard(
    title: String,
    icon: ImageVector,
    subtitle: String,
    grid: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (grid) Modifier.aspectRatio(1f) else Modifier.height(112.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1A2A42)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFC8CAD5), modifier = Modifier.size(76.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = Color(0xFFF0F0F5), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(subtitle, color = Color(0xFFB8BAC5), fontSize = 14.sp)
    }
}
