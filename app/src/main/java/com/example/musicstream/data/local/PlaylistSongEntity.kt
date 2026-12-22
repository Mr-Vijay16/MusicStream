
package com.example.musicstream.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playlistId")]
)
data class PlaylistSongEntity(

    val playlistId: String,

    val songId: String,

    val title: String,

    val artist: String,

    val artworkUrl: String?,

    val duration: Long,

    val streamable: Boolean,

    val genre: String?,

    val permalink: String?,

    val position: Int = 0
)
