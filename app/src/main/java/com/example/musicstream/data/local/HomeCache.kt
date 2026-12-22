package com.example.musicstream.data.local

import android.content.Context
import com.example.musicstream.data.model.Song
import org.json.JSONArray
import org.json.JSONObject

class HomeCache(context: Context) {

    private val preferences =
        context.getSharedPreferences(
            "musicstream_home_cache",
            Context.MODE_PRIVATE
        )

    companion object {
        private const val KEY_HOME_SONGS = "home_songs"
        private const val KEY_RECENTLY_PLAYED = "recently_played"
        private const val KEY_TELUGU_MASS = "telugu_mass_songs"
        private const val KEY_TAMIL_MASS = "tamil_mass_songs"
    }

    fun saveSongs(songs: List<Song>) {
        saveList(KEY_HOME_SONGS, songs)
    }

    fun loadSongs(): List<Song> {
        return loadList(KEY_HOME_SONGS)
    }

    fun saveRecentlyPlayed(songs: List<Song>) {
        saveList(KEY_RECENTLY_PLAYED, songs.take(20))
    }

    fun loadRecentlyPlayed(): List<Song> {
        return loadList(KEY_RECENTLY_PLAYED).take(20)
    }

    fun saveTeluguMassSongs(songs: List<Song>) {
        saveList(KEY_TELUGU_MASS, songs.take(20))
    }

    fun loadTeluguMassSongs(): List<Song> {
        return loadList(KEY_TELUGU_MASS).take(20)
    }

    fun saveTamilMassSongs(songs: List<Song>) {
        saveList(KEY_TAMIL_MASS, songs.take(20))
    }

    fun loadTamilMassSongs(): List<Song> {
        return loadList(KEY_TAMIL_MASS).take(20)
    }

    private fun saveList(
        key: String,
        songs: List<Song>
    ) {
        val array = JSONArray()

        songs.forEach { song ->
            array.put(
                JSONObject().apply {
                    put("id", song.id)
                    put("title", song.title)
                    put("artist", song.artist)
                    put("artworkUrl", song.artworkUrl ?: JSONObject.NULL)
                    put("duration", song.duration)
                    put("streamable", song.streamable)
                    put("genre", song.genre ?: JSONObject.NULL)
                    put("permalink", song.permalink ?: JSONObject.NULL)
                }
            )
        }

        preferences.edit()
            .putString(key, array.toString())
            .apply()
    }

    private fun loadList(key: String): List<Song> {
        val raw = preferences.getString(key, null)
            ?: return emptyList()

        return try {
            val array = JSONArray(raw)
            val songs = mutableListOf<Song>()

            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index)
                    ?: continue

                val id = item.optString("id", "")
                val title = item.optString("title", "")
                val artist = item.optString("artist", "Unknown Artist")

                if (id.isBlank() || title.isBlank()) {
                    continue
                }

                songs += Song(
                    id = id,
                    title = title,
                    artist = artist,
                    artworkUrl = item.optStringOrNull("artworkUrl"),
                    duration = item.optLong("duration", 0L),
                    streamable = item.optBoolean("streamable", true),
                    genre = item.optStringOrNull("genre"),
                    permalink = item.optStringOrNull("permalink")
                )
            }

            songs.distinctBy { it.id }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun JSONObject.optStringOrNull(
        key: String
    ): String? {
        if (!has(key) || isNull(key)) {
            return null
        }

        return optString(key, "")
            .takeIf { it.isNotBlank() }
    }
}
