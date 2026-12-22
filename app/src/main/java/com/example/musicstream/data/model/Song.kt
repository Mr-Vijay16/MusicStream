package com.example.musicstream.data.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val duration: Long,
    val streamable: Boolean,
    val genre: String?,
    val permalink: String?
)