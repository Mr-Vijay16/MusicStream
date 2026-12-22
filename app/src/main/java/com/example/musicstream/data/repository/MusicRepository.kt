package com.example.musicstream.data.repository

import com.example.musicstream.data.model.Song
import com.example.musicstream.data.youtube.YouTubeMusicClient

class MusicRepository {

    // =====================================================
    // INITIAL SEARCH
    // =====================================================

    suspend fun searchSongs(
        query: String
    ): List<Song> {

        return YouTubeMusicClient.searchSongs(
            query
        )
    }


    // =====================================================
    // LOAD MORE SONGS
    // =====================================================

    suspend fun loadMoreSongs(): List<Song> {

        return YouTubeMusicClient.loadMoreSongs()
    }


    // =====================================================
    // GET STREAM URL
    // =====================================================

    suspend fun getStreamUrl(
        trackId: String
    ): String {

        return "https://music.youtube.com/watch?v=$trackId"
    }
}