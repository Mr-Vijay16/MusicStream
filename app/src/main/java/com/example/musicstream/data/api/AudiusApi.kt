package com.example.musicstream.data.api

import com.example.musicstream.data.model.AudiusTrackSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface AudiusApi {

    @GET("tracks/search")
    suspend fun searchTracks(
        @Query("query") query: String,
        @Query("limit") limit: Int = 50,
        @Query("sort_method") sortMethod: String = "relevant"
    ): AudiusTrackSearchResponse
}