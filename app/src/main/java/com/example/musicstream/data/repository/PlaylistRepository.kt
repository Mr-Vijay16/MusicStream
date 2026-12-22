
package com.example.musicstream.data.repository

import com.example.musicstream.data.local.PlaylistDao
import com.example.musicstream.data.local.PlaylistEntity
import com.example.musicstream.data.local.PlaylistSongEntity
import com.example.musicstream.data.model.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistRepository(
    private val playlistDao: PlaylistDao
) {

    // -----------------------------------------
    // Playlist Operations
    // -----------------------------------------

    fun getAllPlaylists(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }

    suspend fun createPlaylist(name: String): String {
        require(name.isNotBlank()) {
            "Playlist name cannot be empty."
        }

        val playlist = PlaylistEntity(name = name.trim())
        playlistDao.createPlaylist(playlist)

        return playlist.id
    }

    suspend fun renamePlaylist(
        playlistId: String,
        newName: String
    ) {
        require(newName.isNotBlank()) {
            "Playlist name cannot be empty."
        }

        val playlist = playlistDao.getPlaylistById(playlistId)
            ?: return

        playlistDao.updatePlaylist(
            playlist.copy(name = newName.trim())
        )
    }

    suspend fun deletePlaylist(playlistId: String) {
        playlistDao.deletePlaylist(playlistId)
    }

    // -----------------------------------------
    // Add Songs To Playlist
    // -----------------------------------------

    suspend fun addSongToPlaylist(
        playlistId: String,
        song: Song
    ) {
        val position = playlistDao.getNextSongPosition(playlistId)

        val playlistSong = PlaylistSongEntity(
            playlistId = playlistId,
            songId = song.id,
            title = song.title,
            artist = song.artist,
            artworkUrl = song.artworkUrl,
            duration = song.duration,
            streamable = song.streamable,
            genre = song.genre,
            permalink = song.permalink,
            position = position
        )

        playlistDao.addSongToPlaylist(playlistSong)
    }

    // -----------------------------------------
    // Retrieve Playlist Songs
    // -----------------------------------------

    fun getPlaylistSongs(
        playlistId: String
    ): Flow<List<Song>> {

        return playlistDao.getPlaylistSongs(playlistId)
            .map { playlistSongs ->
                playlistSongs.map { item ->
                    Song(
                        id = item.songId,
                        title = item.title,
                        artist = item.artist,
                        artworkUrl = item.artworkUrl,
                        duration = item.duration,
                        streamable = item.streamable,
                        genre = item.genre,
                        permalink = item.permalink
                    )
                }
            }
    }

    // -----------------------------------------
    // Remove Songs From Playlist
    // -----------------------------------------

    suspend fun removeSongFromPlaylist(
        playlistId: String,
        songId: String
    ) {
        playlistDao.removeSongFromPlaylist(
            playlistId,
            songId
        )
    }

    suspend fun clearPlaylist(playlistId: String) {
        playlistDao.clearPlaylist(playlistId)
    }

    // -----------------------------------------
    // Update Song Position
    // -----------------------------------------

    suspend fun updateSongPosition(
        playlistId: String,
        songId: String,
        position: Int
    ) {
        playlistDao.updateSongPosition(
            playlistId,
            songId,
            position
        )
    }

    suspend fun reorderPlaylistSongs(
        playlistId: String,
        songId: String,
        newIndex: Int
    ) {
        val songs = playlistDao.getPlaylistSongsOnce(playlistId)
            .toMutableList()

        val oldIndex = songs.indexOfFirst {
            it.songId == songId
        }

        if (
            oldIndex == -1 ||
            newIndex !in songs.indices ||
            oldIndex == newIndex
        ) {
            return
        }

        val movedSong = songs.removeAt(oldIndex)
        songs.add(newIndex, movedSong)

        songs.forEachIndexed { index, song ->
            playlistDao.updateSongPosition(
                playlistId = playlistId,
                songId = song.songId,
                position = index
            )
        }
    }
}
