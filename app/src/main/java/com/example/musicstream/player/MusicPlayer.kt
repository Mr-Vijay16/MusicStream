package com.example.musicstream.player

import android.content.ComponentName
import android.content.Context
import android.util.Log

import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken

import android.net.Uri
import java.io.File

import androidx.media3.common.MediaMetadata



import com.example.musicstream.data.youtube.YouTubeMusicPlayer
import com.example.musicstream.data.model.Song

import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.delay


class MusicPlayer(
    context: Context
) {

    private val appContext =
        context.applicationContext


    // --------------------------------------------------
    // Coroutine scope
    // --------------------------------------------------

    private val scope =
        CoroutineScope(
            SupervisorJob() +
                    Dispatchers.Main
        )


    private var playJob: Job? =
        null

    // Keep recently resolved signed stream URLs in memory so replaying or
    // revisiting a track does not repeat the network resolver request.
    private data class CachedStreamUrl(val url: String, val cachedAtMs: Long)
    private val streamUrlCache = ConcurrentHashMap<String, CachedStreamUrl>()
    private val streamUrlCacheTtlMs = 20 * 60 * 1000L
    private val resolverSemaphore = Semaphore(permits = 6)

    private suspend fun resolveStreamUrl(trackId: String): String {
        val now = System.currentTimeMillis()
        val cached = streamUrlCache[trackId]
        if (cached != null && now - cached.cachedAtMs < streamUrlCacheTtlMs) {
            return cached.url
        }

        val url = withContext(Dispatchers.IO) {
            YouTubeMusicPlayer.getAudioUrl(trackId)
        }
        if (url.isBlank()) error("Empty audio stream URL for $trackId")
        streamUrlCache[trackId] = CachedStreamUrl(url, System.currentTimeMillis())
        return url
    }


    // --------------------------------------------------
    // MediaController
    // --------------------------------------------------

    private var controller:
            MediaController? =
        null


    private var controllerFuture:
            ListenableFuture<MediaController>? =
        null


    // --------------------------------------------------
    // Listeners waiting for controller
    // --------------------------------------------------

    private val listeners =
        mutableListOf<Player.Listener>()


    // --------------------------------------------------
    // Constructor
    // --------------------------------------------------

    init {

        connectToPlaybackService()
    }


    // --------------------------------------------------
    // Connect to PlaybackService
    // --------------------------------------------------

    private fun connectToPlaybackService() {

        val sessionToken =
            SessionToken(
                appContext,
                ComponentName(
                    appContext,
                    PlaybackService::class.java
                )
            )


        controllerFuture =
            MediaController.Builder(
                appContext,
                sessionToken
            )
                .buildAsync()


        controllerFuture?.addListener(

            {

                try {

                    controller =
                        controllerFuture?.get()


                    Log.d(
                        "MusicPlayer",
                        "MediaController connected"
                    )


                    // Add previously registered
                    // listeners to the controller.

                    listeners.forEach {

                        controller?.addListener(
                            it
                        )
                    }


                } catch (
                    e: Exception
                ) {

                    Log.e(
                        "MusicPlayer",
                        "Unable to connect to PlaybackService",
                        e
                    )
                }

            },

            MoreExecutors.directExecutor()
        )
    }


    // --------------------------------------------------
    // Play YouTube Music
    // --------------------------------------------------

    fun play(
        trackId: String,
        title: String,
        artist: String,
        artworkUrl: String?
    ) {

        playJob?.cancel()


        playJob =
            scope.launch {

                try {

                    Log.d(
                        "MusicPlayer",
                        "Playing YouTube ID: $trackId"
                    )


                    // ----------------------------------
                    // Resolve YouTube audio URL
                    // ----------------------------------

                    val streamUrl =
                        resolveStreamUrl(trackId)


                    Log.d(
                        "MusicPlayer",
                        "Audio URL resolved"
                    )


                    // ----------------------------------
                    // Wait for MediaController
                    // ----------------------------------

                    val mediaController =
                        waitForController()


                    if (
                        mediaController == null
                    ) {

                        Log.e(
                            "MusicPlayer",
                            "MediaController is not connected"
                        )

                        return@launch
                    }


                    // ----------------------------------
                    // Create MediaItem
                    // ----------------------------------

                    val mediaItem =
                        MediaItem.Builder()
                            .setMediaId(trackId)
                            .setUri(streamUrl)
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle(title)
                                    .setArtist(artist)
                                    .apply {

                                        if (
                                            !artworkUrl.isNullOrBlank()
                                        ) {

                                            setArtworkUri(
                                                Uri.parse(
                                                    artworkUrl
                                                )
                                            )
                                        }
                                    }
                                    .build()
                            )
                            .build()


                    // ----------------------------------
                    // Send song to Service
                    // ----------------------------------

                    mediaController.setMediaItem(
                        mediaItem
                    )


                    mediaController.prepare()


                    mediaController.play()


                    Log.d(
                        "MusicPlayer",
                        "Playback started through MediaSession"
                    )


                } catch (
                    e: Exception
                ) {

                    Log.e(
                        "MusicPlayer",
                        "Unable to play song",
                        e
                    )
                }
            }
    }



    // --------------------------------------------------
    // Play a complete queue through the MediaSession.
    // This makes Android notification / headset Next and
    // Previous controls available because ExoPlayer knows
    // about upcoming MediaItems.
    // --------------------------------------------------

    fun playQueue(
        songs: List<Song>,
        startIndex: Int
    ) {
        playJob?.cancel()
        if (songs.isEmpty() || startIndex !in songs.indices) return

        // Resolve URLs concurrently rather than serially. The old implementation
        // waited for song 1, then song 2, then song 3, making queue startup and
        // song changes take many seconds for larger playlists.
        playJob = scope.launch {
            val startedAt = System.currentTimeMillis()
            try {
                val mediaController = waitForController() ?: return@launch

                val resolvedItems = coroutineScope {
                    songs.mapIndexed { index, song ->
                        async(Dispatchers.IO) {
                            try {
                                val uri = if (song.id.startsWith("offline:")) {
                                    val path = song.permalink
                                    if (path.isNullOrBlank() || !File(path).isFile) null
                                    else Uri.fromFile(File(path))
                                } else {
                                    val streamUrl = resolverSemaphore.withPermit {
                                        resolveStreamUrl(song.id)
                                    }
                                    Uri.parse(streamUrl)
                                }

                                val item = uri?.let {
                                    MediaItem.Builder()
                                        .setMediaId(song.id)
                                        .setUri(it)
                                        .setMediaMetadata(
                                            MediaMetadata.Builder()
                                                .setTitle(song.title)
                                                .setArtist(song.artist)
                                                .apply {
                                                    if (!song.artworkUrl.isNullOrBlank()) {
                                                        setArtworkUri(Uri.parse(song.artworkUrl))
                                                    }
                                                }
                                                .build()
                                        )
                                        .build()
                                }
                                index to item
                            } catch (error: Exception) {
                                Log.w("MusicPlayer", "Unable to resolve queue item ${song.id}", error)
                                index to null
                            }
                        }
                    }.awaitAll()
                }

                val mediaItems = resolvedItems.mapNotNull { it.second }
                val resolvedStartIndex = resolvedItems
                    .takeWhile { it.first != startIndex }
                    .count { it.second != null }

                if (mediaItems.isEmpty() || resolvedItems.none { it.first == startIndex && it.second != null }) {
                    Log.e("MusicPlayer", "Unable to resolve selected song or queue")
                    return@launch
                }

                mediaController.setMediaItems(mediaItems, resolvedStartIndex, C.TIME_UNSET)
                mediaController.prepare()
                mediaController.play()

                Log.d(
                    "MusicPlayer",
                    "Queue ready: ${mediaItems.size}/${songs.size} tracks in ${System.currentTimeMillis() - startedAt}ms"
                )
            } catch (error: Exception) {
                Log.e("MusicPlayer", "Unable to start playback queue", error)
            }
        }
    }



    private suspend fun createMediaItem(song: Song): MediaItem? {
        return try {
            val uri = if (song.id.startsWith("offline:")) {
                val path = song.permalink
                if (path.isNullOrBlank() || !File(path).isFile) {
                    null
                } else {
                    Uri.fromFile(File(path))
                }
            } else {
                Uri.parse(resolveStreamUrl(song.id))
            }

            uri?.let {
                MediaItem.Builder()
                    .setMediaId(song.id)
                    .setUri(it)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(song.title)
                            .setArtist(song.artist)
                            .apply {
                                if (!song.artworkUrl.isNullOrBlank()) {
                                    setArtworkUri(Uri.parse(song.artworkUrl))
                                }
                            }
                            .build()
                    )
                    .build()
            }
        } catch (error: Exception) {
            Log.e("MusicPlayer", "Unable to prepare ${song.title}", error)
            null
        }
    }

    /**
     * Append a song to the end of the actual ExoPlayer queue.
     */
    fun addToQueue(song: Song) {
        scope.launch {
            val mediaController = waitForController() ?: return@launch
            val mediaItem = createMediaItem(song) ?: return@launch

            mediaController.addMediaItem(mediaItem)

            Log.d("MusicPlayer", "Added to queue: ${song.title}")
        }
    }

    /**
     * Insert a song immediately after the currently playing song.
     */
    fun playNext(song: Song) {
        scope.launch {
            val mediaController = waitForController() ?: return@launch
            val mediaItem = createMediaItem(song) ?: return@launch

            val insertIndex = if (mediaController.currentMediaItemIndex >= 0) {
                mediaController.currentMediaItemIndex + 1
            } else {
                0
            }

            mediaController.addMediaItem(insertIndex, mediaItem)

            Log.d("MusicPlayer", "Added to Play Next: ${song.title}")
        }
    }


    // Keep ExoPlayer's repeat behavior in sync with the repeat control in the UI.
    // This also applies to notification, headset, lock-screen and background playback.
    fun setRepeatMode(mode: Int) {
        controller?.repeatMode = mode
    }

    // Jump directly to an item in the queue already loaded in ExoPlayer.
    // This avoids re-fetching YouTube stream URLs on every Next/Previous tap.
    fun seekToQueueIndex(index: Int) {
        val mediaController = controller
        if (mediaController == null) {
            Log.w("MusicPlayer", "Cannot seek queue: MediaController is not connected")
            return
        }
        if (index !in 0 until mediaController.mediaItemCount) {
            Log.w("MusicPlayer", "Queue index out of range: $index / ${mediaController.mediaItemCount}")
            return
        }
        playJob?.cancel()
        mediaController.seekTo(index, 0L)
        mediaController.play()
    }

    // --------------------------------------------------
    // Play an audio file stored in app-private storage
    // --------------------------------------------------

    fun playLocal(
        localPath: String,
        mediaId: String,
        title: String,
        artist: String,
        artworkUrl: String?
    ) {
        playJob?.cancel()

        playJob = scope.launch {
            try {
                val file = File(localPath)
                if (!file.isFile) {
                    Log.e("MusicPlayer", "Offline file does not exist: $localPath")
                    return@launch
                }

                val mediaController = waitForController() ?: return@launch

                val mediaItem = MediaItem.Builder()
                    .setMediaId(mediaId)
                    .setUri(Uri.fromFile(file))
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(title)
                            .setArtist(artist)
                            .apply {
                                if (!artworkUrl.isNullOrBlank()) {
                                    setArtworkUri(Uri.parse(artworkUrl))
                                }
                            }
                            .build()
                    )
                    .build()

                mediaController.setMediaItem(mediaItem)
                mediaController.prepare()
                mediaController.play()
            } catch (error: Exception) {
                Log.e("MusicPlayer", "Unable to play offline audio", error)
            }
        }
    }

    // --------------------------------------------------
    // Wait for controller
    // --------------------------------------------------

    private suspend fun waitForController():
            MediaController? {

        repeat(100) {

            controller?.let {

                return it
            }


            kotlinx.coroutines.delay(
                50
            )
        }


        return null
    }


    // --------------------------------------------------
    // Pause
    // --------------------------------------------------

    fun pause() {

        controller?.pause()
    }


    // --------------------------------------------------
    // Resume
    // --------------------------------------------------

    fun resume() {

        controller?.play()
    }


    // --------------------------------------------------
    // Stop
    // --------------------------------------------------

    fun stop() {
        controller?.stop()
        controller?.setVolume(1f)
    }

    /** Gradually reduce playback volume, then stop the active MediaSession player. */
    fun fadeOutAndStop(durationMs: Long = 10_000L) {
        playJob?.cancel()
        scope.launch {
            val activeController = waitForController() ?: return@launch
            val startVolume = 1f
            val steps = 20
            val stepDelay = (durationMs / steps).coerceAtLeast(1L)
            repeat(steps) { step ->
                if (activeController !== controller) return@launch
                val remainingFraction = 1f - ((step + 1).toFloat() / steps)
                activeController.setVolume(startVolume * remainingFraction)
                delay(stepDelay)
            }
            activeController.stop()
            activeController.setVolume(1f)
        }
    }


    // --------------------------------------------------
    // Seek
    // --------------------------------------------------

    fun seekTo(
        positionMs: Long
    ) {

        controller?.seekTo(
            positionMs
        )
    }


    fun seekToSeconds(
        positionSeconds: Long
    ) {

        controller?.seekTo(
            positionSeconds * 1000L
        )
    }


    // --------------------------------------------------
    // Current position
    // --------------------------------------------------

    fun getCurrentPosition(): Long {

        return controller?.currentPosition
            ?: 0L
    }


    fun getCurrentPositionSeconds(): Long {

        return getCurrentPosition() /
                1000L
    }


    // --------------------------------------------------
    // Duration
    // --------------------------------------------------

    fun getDuration(): Long {

        return controller
            ?.duration
            ?.coerceAtLeast(0L)
            ?: 0L
    }


    fun getDurationSeconds(): Long {

        return getDuration() /
                1000L
    }


    // --------------------------------------------------
    // Playing state
    // --------------------------------------------------

    fun isPlaying(): Boolean {

        return controller?.isPlaying
            ?: false
    }


    // --------------------------------------------------
    // Current MediaItem
    // --------------------------------------------------

    fun getCurrentTrackId(): String? {

        return controller
            ?.currentMediaItem
            ?.mediaId
    }


    // --------------------------------------------------
    // Player listener
    // --------------------------------------------------

    fun addListener(
        listener: Player.Listener
    ) {

        listeners.add(
            listener
        )


        controller?.addListener(
            listener
        )
    }


    fun removeListener(
        listener: Player.Listener
    ) {

        listeners.remove(
            listener
        )


        controller?.removeListener(
            listener
        )
    }


    // --------------------------------------------------
    // Release controller
    // --------------------------------------------------

    fun release() {

        playJob?.cancel()

        controller?.release()

        controller = null

        controllerFuture = null

        scope.cancel()
    }
}


