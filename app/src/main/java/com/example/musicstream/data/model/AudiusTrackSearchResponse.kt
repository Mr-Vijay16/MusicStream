package com.example.musicstream.data.model

import com.google.gson.annotations.SerializedName

data class AudiusTrackSearchResponse(
    val data: List<AudiusTrack>
)

data class AudiusTrack(
    val id: String,
    val title: String,
    val duration: Long?,
    val genre: String?,
    val permalink: String?,

    @SerializedName("is_streamable")
    val isStreamable: Boolean?,

    val artwork: AudiusArtwork?,
    val user: AudiusUser?
)

data class AudiusArtwork(
    @SerializedName("150x150")
    val small: String?,

    @SerializedName("480x480")
    val medium: String?,

    @SerializedName("1000x1000")
    val large: String?
)

data class AudiusUser(
    val id: String?,
    val name: String?
)