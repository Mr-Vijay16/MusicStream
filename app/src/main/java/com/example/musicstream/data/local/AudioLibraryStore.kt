package com.example.musicstream.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.musicstream.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Stores audio files that the user owns or that a provider explicitly permits
 * downloading. Files are copied into app-private storage so they can be played
 * without a network connection.
 */
class AudioLibraryStore(context: Context) {

    private val appContext = context.applicationContext
    private val audioDirectory = File(appContext.filesDir, "offline_audio").apply {
        mkdirs()
    }
    private val preferences = appContext.getSharedPreferences(
        "offline_audio_library",
        Context.MODE_PRIVATE
    )

    suspend fun importAudio(uri: Uri): Song = withContext(Dispatchers.IO) {
        val resolver = appContext.contentResolver
        val displayName = resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)
            } else null
        } ?: "Imported audio"

        val mimeType = resolver.getType(uri).orEmpty()
        require(mimeType.startsWith("audio/") || hasAudioExtension(displayName)) {
            "Please select an audio file."
        }

        val extension = displayName.substringAfterLast('.', "")
            .takeIf { it.matches(Regex("[A-Za-z0-9]{2,5}")) }
            ?: mimeType.substringAfter('/', "mp3").substringBefore(';')

        val safeBaseName = displayName.substringBeforeLast('.')
            .replace(Regex("[^A-Za-z0-9 _-]"), "")
            .trim()
            .take(70)
            .ifBlank { "Imported audio" }

        val destination = File(
            audioDirectory,
            "${UUID.randomUUID()}_${safeBaseName}.$extension"
        )

        resolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Could not read the selected audio file.")

        val song = Song(
            id = "offline:${UUID.randomUUID()}",
            title = safeBaseName,
            artist = "Local audio",
            artworkUrl = null,
            duration = 0L,
            streamable = false,
            genre = "offline",
            permalink = destination.absolutePath
        )

        save(song)
        song
    }

    /**
     * Accepts a direct HTTPS audio file URL provided by an authorized provider.
     * Provider login/token exchange should happen in a provider-specific adapter
     * before calling this method.
     */
    suspend fun downloadAuthorizedAudio(
        directAudioUrl: String,
        title: String,
        artist: String,
        artworkUrl: String?
    ): Song = withContext(Dispatchers.IO) {
        val parsed = URL(directAudioUrl)
        require(parsed.protocol.equals("https", ignoreCase = true)) {
            "Only HTTPS download URLs are accepted."
        }

        val connection = (parsed.openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("Accept", "audio/*, application/octet-stream")
        }

        try {
            val status = connection.responseCode
            require(status in 200..299) {
                "Provider returned HTTP $status."
            }
            require(connection.url.protocol.equals("https", ignoreCase = true)) {
                "The provider redirected to a non-HTTPS URL."
            }

            val contentType = connection.contentType.orEmpty()
                .substringBefore(';')
                .lowercase()

            require(
                contentType.startsWith("audio/") ||
                        contentType == "application/octet-stream"
            ) {
                "The supplied URL did not return an audio file (content type: $contentType)."
            }

            val extension = when (contentType) {
                "audio/mpeg" -> "mp3"
                "audio/mp4", "audio/x-m4a" -> "m4a"
                "audio/aac" -> "aac"
                "audio/wav", "audio/x-wav" -> "wav"
                "audio/ogg" -> "ogg"
                "audio/flac" -> "flac"
                else -> "audio"
            }

            val safeTitle = title
                .replace(Regex("[^A-Za-z0-9 _-]"), "")
                .trim()
                .take(70)
                .ifBlank { "Downloaded audio" }

            val destination = File(
                audioDirectory,
                "${UUID.randomUUID()}_${safeTitle}.$extension"
            )

            connection.inputStream.use { input ->
                destination.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var totalBytes = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        totalBytes += count
                        require(totalBytes <= 250L * 1024L * 1024L) {
                            "Audio file exceeds the 250 MB limit."
                        }
                        output.write(buffer, 0, count)
                    }
                }
            }

            val song = Song(
                id = "offline:${UUID.randomUUID()}",
                title = title,
                artist = artist,
                artworkUrl = artworkUrl,
                duration = 0L,
                streamable = false,
                genre = "offline",
                permalink = destination.absolutePath
            )

            save(song)
            song
        } finally {
            connection.disconnect()
        }
    }

    suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        val array = try {
            JSONArray(preferences.getString(KEY_SONGS, "[]"))
        } catch (_: Exception) {
            JSONArray()
        }

        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val path = item.optString("path")
                if (path.isBlank() || !File(path).isFile) continue

                add(
                    Song(
                        id = item.optString("id"),
                        title = item.optString("title"),
                        artist = item.optString("artist", "Unknown artist"),
                        artworkUrl = item.optString("artwork").takeIf { it.isNotBlank() },
                        duration = item.optLong("duration", 0L),
                        streamable = false,
                        genre = "offline",
                        permalink = path
                    )
                )
            }
        }
    }

    suspend fun deleteSong(song: Song) = withContext(Dispatchers.IO) {
        require(song.id.startsWith("offline:")) {
            "Only offline files can be deleted here."
        }

        song.permalink?.let { path ->
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }

        val remaining = loadSongs()
            .filterNot { it.id == song.id }
        persist(remaining)
    }

    private fun save(song: Song) {
        val current = readStoredSongs()
            .filterNot { it.id == song.id }
            .toMutableList()
        current.add(0, song)
        persist(current)
    }

    private fun readStoredSongs(): List<Song> {
        val array = try {
            JSONArray(preferences.getString(KEY_SONGS, "[]"))
        } catch (_: Exception) {
            JSONArray()
        }

        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val path = item.optString("path")
                if (path.isBlank() || !File(path).isFile) continue
                add(
                    Song(
                        id = item.optString("id"),
                        title = item.optString("title"),
                        artist = item.optString("artist"),
                        artworkUrl = item.optString("artwork").takeIf { it.isNotBlank() },
                        duration = item.optLong("duration", 0L),
                        streamable = false,
                        genre = "offline",
                        permalink = path
                    )
                )
            }
        }
    }

    private fun persist(songs: List<Song>) {
        val array = JSONArray()
        songs.forEach { song ->
            array.put(
                JSONObject().apply {
                    put("id", song.id)
                    put("title", song.title)
                    put("artist", song.artist)
                    put("artwork", song.artworkUrl ?: "")
                    put("duration", song.duration)
                    put("path", song.permalink ?: "")
                }
            )
        }
        preferences.edit().putString(KEY_SONGS, array.toString()).apply()
    }

    private fun hasAudioExtension(name: String): Boolean {
        val extension = name.substringAfterLast('.', "").lowercase()
        return extension in setOf(
            "mp3", "m4a", "aac", "wav", "ogg", "opus", "flac", "3gp"
        )
    }

    private companion object {
        const val KEY_SONGS = "saved_audio_songs"
    }
}
