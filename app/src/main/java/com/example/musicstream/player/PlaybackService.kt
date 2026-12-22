
package com.example.musicstream.player

import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.musicstream.MainActivity
import org.json.JSONArray
import org.json.JSONObject

class PlaybackService : MediaSessionService() {

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    private lateinit var preferences: SharedPreferences

    private val handler = Handler(Looper.getMainLooper())

    // Save playback state periodically.
    private val savePlaybackRunnable = object : Runnable {
        override fun run() {
            savePlaybackState()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()

        preferences = getSharedPreferences(
            "music_playback",
            MODE_PRIVATE
        )

        player = ExoPlayer.Builder(this).build().apply {

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            setAudioAttributes(audioAttributes, true)
            setHandleAudioBecomingNoisy(true)
        }

        // Restore the saved queue without automatically playing.
        restorePlaybackState()

        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(
            this,
            player!!
        )
            .setSessionActivity(sessionActivity)
            .build()

        handler.post(savePlaybackRunnable)
    }

    // --------------------------------------------------
    // RESTORE PLAYBACK STATE
    // --------------------------------------------------

    private fun restorePlaybackState() {

        val queueJson = preferences.getString(
            "queue_json",
            null
        )

        val savedPosition = preferences.getLong(
            "position",
            0L
        )

        val savedIndex = preferences.getInt(
            "media_index",
            0
        )

        try {

            if (!queueJson.isNullOrBlank()) {

                val jsonArray = JSONArray(queueJson)
                val mediaItems = mutableListOf<MediaItem>()

                for (i in 0 until jsonArray.length()) {

                    val item = jsonArray.getJSONObject(i)

                    val id = item.optString("id")
                    val uri = item.optString("uri")
                    val title = item.optString("title")
                    val artist = item.optString("artist")
                    val artwork = item.optString("artwork")

                    if (id.isBlank() || uri.isBlank()) {
                        continue
                    }

                    val metadataBuilder = MediaMetadata.Builder()
                        .setTitle(title)
                        .setArtist(artist)

                    if (artwork.isNotBlank()) {
                        metadataBuilder.setArtworkUri(
                            Uri.parse(artwork)
                        )
                    }

                    val mediaItem = MediaItem.Builder()
                        .setMediaId(id)
                        .setUri(Uri.parse(uri))
                        .setMediaMetadata(metadataBuilder.build())
                        .build()

                    mediaItems.add(mediaItem)
                }

                if (mediaItems.isNotEmpty()) {

                    val safeIndex = savedIndex.coerceIn(
                        0,
                        mediaItems.lastIndex
                    )

                    player?.setMediaItems(
                        mediaItems,
                        safeIndex,
                        savedPosition.coerceAtLeast(0L)
                    )

                    player?.prepare()

                    // Always restore in paused state.
                    player?.pause()

                    preferences.edit()
                        .putBoolean("was_playing", false)
                        .apply()

                    return
                }
            }

            // Legacy single-song restoration.
            val trackId = preferences.getString(
                "track_id",
                null
            )

            val streamUrl = preferences.getString(
                "stream_url",
                null
            )

            if (!trackId.isNullOrBlank() &&
                !streamUrl.isNullOrBlank()
            ) {

                val title = preferences.getString(
                    "title",
                    ""
                ) ?: ""

                val artist = preferences.getString(
                    "artist",
                    ""
                ) ?: ""

                val artwork = preferences.getString(
                    "artwork_url",
                    null
                )

                val metadataBuilder = MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)

                if (!artwork.isNullOrBlank()) {
                    metadataBuilder.setArtworkUri(
                        Uri.parse(artwork)
                    )
                }

                val mediaItem = MediaItem.Builder()
                    .setMediaId(trackId)
                    .setUri(Uri.parse(streamUrl))
                    .setMediaMetadata(metadataBuilder.build())
                    .build()

                player?.setMediaItem(
                    mediaItem,
                    savedPosition
                )

                player?.prepare()
                player?.pause()

                preferences.edit()
                    .putBoolean("was_playing", false)
                    .apply()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --------------------------------------------------
    // SAVE PLAYBACK STATE
    // --------------------------------------------------

    private fun savePlaybackState() {

        val currentPlayer = player ?: return
        val currentItem = currentPlayer.currentMediaItem ?: return

        try {

            val queueArray = JSONArray()

            for (i in 0 until currentPlayer.mediaItemCount) {

                val item = currentPlayer.getMediaItemAt(i)

                val uri = item.localConfiguration?.uri?.toString()
                    ?: continue

                val metadata = item.mediaMetadata

                val jsonObject = JSONObject().apply {

                    put("id", item.mediaId)
                    put("uri", uri)
                    put("title", metadata.title?.toString() ?: "")
                    put("artist", metadata.artist?.toString() ?: "")
                    put(
                        "artwork",
                        metadata.artworkUri?.toString() ?: ""
                    )
                }

                queueArray.put(jsonObject)
            }

            val currentMetadata = currentItem.mediaMetadata

            preferences.edit().apply {

                // Complete queue.
                putString(
                    "queue_json",
                    queueArray.toString()
                )

                // Current song index.
                putInt(
                    "media_index",
                    currentPlayer.currentMediaItemIndex
                )

                // Current playback position.
                putLong(
                    "position",
                    currentPlayer.currentPosition.coerceAtLeast(0L)
                )

                // Current song information.
                putString(
                    "track_id",
                    currentItem.mediaId
                )

                putString(
                    "stream_url",
                    currentItem.localConfiguration?.uri?.toString() ?: ""
                )

                putString(
                    "title",
                    currentMetadata.title?.toString() ?: ""
                )

                putString(
                    "artist",
                    currentMetadata.artist?.toString() ?: ""
                )

                putString(
                    "artwork_url",
                    currentMetadata.artworkUri?.toString() ?: ""
                )

                putBoolean(
                    "was_playing",
                    currentPlayer.isPlaying
                )

                apply()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --------------------------------------------------
    // MEDIA SESSION
    // --------------------------------------------------

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        return mediaSession
    }

    // --------------------------------------------------
    // SERVICE START
    // --------------------------------------------------

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        super.onStartCommand(intent, flags, startId)

        // Do not automatically restart playback service.
        return START_NOT_STICKY
    }

    // --------------------------------------------------
    // APP SWIPED FROM RECENTS
    // --------------------------------------------------

    override fun onTaskRemoved(rootIntent: Intent?) {

        // Save everything before stopping playback.
        savePlaybackState()

        // The saved song must reopen in paused state.
        preferences.edit()
            .putBoolean("was_playing", false)
            .apply()

        // Stop playback without clearing the saved queue.
        player?.pause()

        // Stop periodic saving.
        handler.removeCallbacks(savePlaybackRunnable)

        // Stop the service. onDestroy() will release ExoPlayer.
        stopSelf()

        super.onTaskRemoved(rootIntent)
    }

    // --------------------------------------------------
    // SERVICE DESTROYED
    // --------------------------------------------------

    override fun onDestroy() {

        // Save the final position before releasing the player.
        savePlaybackState()

        handler.removeCallbacks(savePlaybackRunnable)

        mediaSession?.release()
        mediaSession = null

        player?.release()
        player = null

        super.onDestroy()
    }
}
