
package com.example.musicstream.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    // -----------------------------------------
    // Playlist Operations
    // -----------------------------------------

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun createPlaylist(playlist: PlaylistEntity)

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun getPlaylistById(playlistId: String): PlaylistEntity?

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)


    // -----------------------------------------
    // Playlist Song Operations
    // -----------------------------------------

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(song: PlaylistSongEntity)

    @Query("""
        SELECT * FROM playlist_songs
        WHERE playlistId = :playlistId
        ORDER BY position ASC
    """)
    fun getPlaylistSongs(
        playlistId: String
    ): Flow<List<PlaylistSongEntity>>

    @Query("""
        DELETE FROM playlist_songs
        WHERE playlistId = :playlistId
        AND songId = :songId
    """)
    suspend fun removeSongFromPlaylist(
        playlistId: String,
        songId: String
    )

    @Query("""
        DELETE FROM playlist_songs
        WHERE playlistId = :playlistId
    """)
    suspend fun clearPlaylist(playlistId: String)


    // -----------------------------------------
    // Playlist Song Ordering
    // -----------------------------------------

    @Query("""
        UPDATE playlist_songs
        SET position = :position
        WHERE playlistId = :playlistId
        AND songId = :songId
    """)
    suspend fun updateSongPosition(
        playlistId: String,
        songId: String,
        position: Int
    )

    @Query("""
    SELECT COALESCE(MAX(position), -1) + 1
    FROM playlist_songs
    WHERE playlistId = :playlistId
""")
    suspend fun getNextSongPosition(
        playlistId: String
    ): Int

    @Query("""
    SELECT * FROM playlist_songs
    WHERE playlistId = :playlistId
    ORDER BY position ASC
""")
    suspend fun getPlaylistSongsOnce(
        playlistId: String
    ): List<PlaylistSongEntity>
}
