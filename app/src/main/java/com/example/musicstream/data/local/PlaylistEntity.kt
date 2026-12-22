
package com.example.musicstream.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "playlists")
data class PlaylistEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String,

    val createdAt: Long = System.currentTimeMillis()
)
